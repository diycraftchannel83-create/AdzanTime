package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.content.ProphetStoriesRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.engine.PrayerTimeCalculator
import com.example.domain.model.AdzanSoundOption
import com.example.domain.model.DailyWorshipReminder
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.PrayerType
import com.example.domain.model.UserPreferences
import com.example.ui.i18n.LocalizationHelper
import com.example.ui.i18n.ProphetStoriesLocalization
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object NotificationScheduler {

    const val EXTRA_TYPE = "extra_type"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_CHANNEL_ID = "extra_channel_id"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_SOUND_ID = "extra_sound_id"

    const val TYPE_ADZAN = "adzan"
    const val TYPE_WORSHIP = "worship"
    const val ACTION_STOP_ADZAN = "com.winsmediatama.adzantime.ACTION_STOP_ADZAN"

    private const val CHANNEL_SILENT = "nurul_adzan_silent"
    private const val CHANNEL_WORSHIP = "nurul_adzan_worship"

    fun channelIdForAdzanSound(sound: AdzanSoundOption): String =
        if (sound.remoteUrl != null) "nurul_adzan_${sound.id}_remote_v1"
        else "nurul_adzan_${sound.id}_v1"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val alarmAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        AdzanSoundOption.entries.forEach { sound ->
            val channelId = channelIdForAdzanSound(sound)
            val channel = NotificationChannel(
                channelId,
                "Pengingat ${sound.title}",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi waktu sholat dengan suara ${sound.title}"
                if (sound.remoteUrl == null) {
                    val soundUri = Uri.parse("android.resource://${context.packageName}/${sound.rawResId}")
                    setSound(soundUri, alarmAudioAttrs)
                } else {
                    // Remote MP3 playback is handled directly via AdzanAudioPlayer to avoid double audio
                    setSound(null, null)
                }
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            "Notifikasi Sholat (Tanpa Suara Adzan)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Pengingat waktu sholat standar"
            setSound(null, null)
            enableVibration(true)
        }
        manager.createNotificationChannel(silentChannel)

        val worshipUri = Uri.parse("android.resource://${context.packageName}/${R.raw.ibadah_chime}")
        val notifAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val worshipChannel = NotificationChannel(
            CHANNEL_WORSHIP,
            "Pengingat Ibadah Harian",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Pengingat Tahajud, Dhuha, Dzikir Pagi/Petang, dan Tilawah"
            setSound(worshipUri, notifAudioAttrs)
            enableVibration(true)
        }
        manager.createNotificationChannel(worshipChannel)
    }

    fun scheduleAll(
        context: Context,
        prefs: UserPreferences,
        worshipReminders: List<DailyWorshipReminder>
    ) {
        val localizedCtx = LocalizationHelper.createLocalizedContext(context, prefs.languageOption)
        val langTag = LocalizationHelper.effectiveLanguageTag(localizedCtx, prefs.languageOption)
        ensureChannels(localizedCtx)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val now = Calendar.getInstance()
        val todayPrayers = PrayerTimeCalculator.calculateForDate(
            latitude = prefs.savedLatitude,
            longitude = prefs.savedLongitude,
            calendar = now,
            method = prefs.calculationMethod,
            prayerModes = prefs.prayerModes
        )
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowPrayers = PrayerTimeCalculator.calculateForDate(
            latitude = prefs.savedLatitude,
            longitude = prefs.savedLongitude,
            calendar = tomorrow,
            method = prefs.calculationMethod,
            prayerModes = prefs.prayerModes
        )

        todayPrayers.forEachIndexed { index, entry ->
            val requestCode = 1000 + entry.type.ordinal
            val mode = prefs.prayerModes[entry.type] ?: PrayerNotificationMode.ADZAN
            if (mode == PrayerNotificationMode.SILENT) {
                cancelAlarm(context, alarmManager, requestCode)
                return@forEachIndexed
            }

            val triggerCal = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, entry.hour)
                set(Calendar.MINUTE, entry.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            var chosenTimeFormatted = entry.formattedTime
            if (triggerCal.timeInMillis <= System.currentTimeMillis() + 5_000L) {
                val tmrEntry = tomorrowPrayers[index]
                triggerCal.add(Calendar.DAY_OF_YEAR, 1)
                triggerCal.set(Calendar.HOUR_OF_DAY, tmrEntry.hour)
                triggerCal.set(Calendar.MINUTE, tmrEntry.minute)
                chosenTimeFormatted = tmrEntry.formattedTime
            }

            val story = ProphetStoriesLocalization.localize(
                ProphetStoriesRepository.getContextualForPrayer(entry.type),
                langTag
            )
            val prayerSound = prefs.soundForPrayer(entry.type)
            val channelId = if (mode == PrayerNotificationMode.ADZAN) {
                channelIdForAdzanSound(prayerSound)
            } else {
                CHANNEL_SILENT
            }

            val prayerName = localizedCtx.getString(entry.type.nameResId)
            val title = "$prayerName ($chosenTimeFormatted) · ${prefs.savedLocationName}"
            val body = "${prefs.savedLocationName} · ${story.prophetName}: ${story.surahReference}"

            scheduleExactOrInexact(
                context = context,
                alarmManager = alarmManager,
                requestCode = requestCode,
                triggerAtMillis = triggerCal.timeInMillis,
                type = TYPE_ADZAN,
                title = title,
                body = body,
                channelId = channelId,
                notifId = 2000 + entry.type.ordinal,
                soundId = if (mode == PrayerNotificationMode.ADZAN) prayerSound.id else null
            )
        }

        // Schedule Daily Worship Reminders
        worshipReminders.forEachIndexed { idx, reminder ->
            val requestCode = 3000 + idx
            if (!reminder.enabled) {
                cancelAlarm(context, alarmManager, requestCode)
                return@forEachIndexed
            }
            val triggerCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, reminder.hour)
                set(Calendar.MINUTE, reminder.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            val story = ProphetStoriesLocalization.localize(
                ProphetStoriesRepository.getById(reminder.relatedProphetId),
                langTag
            )
            val wTitle = LocalizationHelper.localizedWorshipTitle(localizedCtx, reminder)
            val wDesc = LocalizationHelper.localizedWorshipDescription(localizedCtx, reminder)
            scheduleExactOrInexact(
                context = context,
                alarmManager = alarmManager,
                requestCode = requestCode,
                triggerAtMillis = triggerCal.timeInMillis,
                type = TYPE_WORSHIP,
                title = "$wTitle (${reminder.formattedTime})",
                body = "$wDesc · ${story.prophetName} (${story.surahReference})",
                channelId = CHANNEL_WORSHIP,
                notifId = 4000 + idx,
                soundId = null
            )
        }
    }

    fun showImmediateTestNotification(
        context: Context,
        title: String,
        body: String,
        sound: AdzanSoundOption? = null
    ) {
        ensureChannels(context)
        val channelId = if (sound != null) channelIdForAdzanSound(sound) else CHANNEL_WORSHIP
        dispatchNotification(
            context = context,
            notifId = (System.currentTimeMillis() % 10000).toInt() + 5000,
            channelId = channelId,
            title = title,
            body = body,
            sound = sound
        )
        if (sound?.remoteUrl != null) {
            AdzanAudioPlayer.playAlarmSound(context.applicationContext, sound)
        }
    }

    fun dispatchNotification(
        context: Context,
        notifId: Int,
        channelId: String,
        title: String,
        body: String,
        sound: AdzanSoundOption? = null
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, StopAdzanReceiver::class.java).apply {
            action = ACTION_STOP_ADZAN
            putExtra(EXTRA_NOTIF_ID, notifId)
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            notifId + 10_000,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setDeleteIntent(stopPending)
            .setContentIntent(contentPending)

        if (sound?.remoteUrl != null) {
            builder.addAction(
                0,
                context.getString(R.string.quran_stop_audio),
                stopPending
            )
        }

        manager.notify(notifId, builder.build())
    }

    private fun scheduleExactOrInexact(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        type: String,
        title: String,
        body: String,
        channelId: String,
        notifId: Int,
        soundId: String?
    ) {
        val intent = Intent(context, AdzanAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL_ID, channelId)
            putExtra(EXTRA_NOTIF_ID, notifId)
            if (soundId != null) {
                putExtra(EXTRA_SOUND_ID, soundId)
            }
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, AdzanAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
        }
    }
}

class AdzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NotificationScheduler.EXTRA_TITLE) ?: "Waktu Ibadah"
        val body = intent.getStringExtra(NotificationScheduler.EXTRA_BODY) ?: "Mari tunaikan ibadah tepat waktu."
        val channelId = intent.getStringExtra(NotificationScheduler.EXTRA_CHANNEL_ID)
            ?: NotificationScheduler.channelIdForAdzanSound(AdzanSoundOption.MAKKAH)
        val notifId = intent.getIntExtra(NotificationScheduler.EXTRA_NOTIF_ID, 2001)
        val soundId = intent.getStringExtra(NotificationScheduler.EXTRA_SOUND_ID)
        val sound = soundId?.let { id -> AdzanSoundOption.entries.find { it.id == id } }

        NotificationScheduler.ensureChannels(context)
        NotificationScheduler.dispatchNotification(context, notifId, channelId, title, body, sound)
        if (sound?.remoteUrl != null) {
            AdzanAudioPlayer.playAlarmSound(context.applicationContext, sound)
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = UserPreferencesRepository(context.applicationContext)
                val prefs = repo.getPreferencesSnapshot()
                val reminders = repo.getWorshipRemindersSnapshot()
                NotificationScheduler.scheduleAll(context.applicationContext, prefs, reminders)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class StopAdzanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AdzanAudioPlayer.stopAlarmPlayback()
        val notifId = intent.getIntExtra(NotificationScheduler.EXTRA_NOTIF_ID, -1)
        if (notifId >= 0) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(notifId)
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = UserPreferencesRepository(context.applicationContext)
                val prefs = repo.getPreferencesSnapshot()
                val reminders = repo.getWorshipRemindersSnapshot()
                NotificationScheduler.scheduleAll(context.applicationContext, prefs, reminders)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
