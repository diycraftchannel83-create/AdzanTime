package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.util.Date

object AdMobConfig {
    const val APPLICATION_ID = "ca-app-pub-1254774552944426~7676108719"

    // Production Ad Unit IDs for Publisher ca-app-pub-1254774552944426.
    // Replace the unit suffixes with the dedicated App Open and Interstitial Unit IDs from your AdMob Console.
    const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-1254774552944426/7676108719"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-1254774552944426/7676108719"
}

class AppOpenAdManager {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    var isShowingAd = false
        private set
    private var loadTimeMs: Long = 0L
    private var hasShownInitialColdStartAd = false

    fun loadAd(context: Context, activityForColdStart: Activity? = null) {
        if (isLoadingAd || isAdAvailable()) return
        isLoadingAd = true

        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            context,
            AdMobConfig.APP_OPEN_AD_UNIT_ID,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    isLoadingAd = false
                    loadTimeMs = Date().time
                    Log.d(TAG, "App Open Ad loaded.")
                    if (!hasShownInitialColdStartAd && activityForColdStart != null && !activityForColdStart.isFinishing) {
                        hasShownInitialColdStartAd = true
                        showAdIfAvailable(activityForColdStart)
                    }
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingAd = false
                    Log.w(TAG, "App Open Ad failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    private fun wasLoadTimeLessThanNHoursAgo(numHours: Long = 4L): Boolean {
        val dateDifference = Date().time - loadTimeMs
        val numMilliSecondsPerHour = 3_600_000L
        return dateDifference < numMilliSecondsPerHour * numHours
    }

    private fun isAdAvailable(): Boolean {
        return appOpenAd != null && wasLoadTimeLessThanNHoursAgo()
    }

    fun showAdIfAvailable(
        activity: Activity,
        onShowAdComplete: () -> Unit = {}
    ) {
        if (isShowingAd) {
            onShowAdComplete()
            return
        }

        if (!isAdAvailable()) {
            onShowAdComplete()
            loadAd(activity.applicationContext)
            return
        }

        appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingAd = false
                onShowAdComplete()
                loadAd(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingAd = false
                onShowAdComplete()
                loadAd(activity.applicationContext)
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
                hasShownInitialColdStartAd = true
            }
        }
        isShowingAd = true
        appOpenAd?.show(activity)
    }

    companion object {
        private const val TAG = "AppOpenAdManager"
    }
}

class InterstitialAdManager {

    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var lastShownTimeMs: Long = 0L
    private var actionCounter: Int = 0

    fun loadAd(context: Context) {
        if (isLoading || interstitialAd != null) return
        isLoading = true

        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            AdMobConfig.INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoading = false
                    Log.d(TAG, "Interstitial Ad loaded.")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                    isLoading = false
                    Log.w(TAG, "Interstitial Ad failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    fun trackActionAndShowIfReady(
        activity: Activity?,
        onFinished: () -> Unit = {}
    ) {
        actionCounter++
        val now = System.currentTimeMillis()
        val cooldownPassed = now - lastShownTimeMs >= 60_000L
        val ad = interstitialAd

        if (activity == null || activity.isFinishing || ad == null || !cooldownPassed || actionCounter % 2 != 0) {
            if (ad == null && activity != null) {
                loadAd(activity.applicationContext)
            }
            onFinished()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lastShownTimeMs = System.currentTimeMillis()
                loadAd(activity.applicationContext)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                loadAd(activity.applicationContext)
                onFinished()
            }
        }
        ad.show(activity)
    }

    companion object {
        private const val TAG = "InterstitialAdManager"
    }
}
