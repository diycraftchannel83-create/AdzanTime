package com.example.ui.screens

import android.graphics.Bitmap
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDResources
import com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import java.net.HttpURLConnection
import java.net.URL

private sealed interface MosqueSlidesState {
    data object Loading : MosqueSlidesState
    data class Ready(val pages: List<Bitmap>) : MosqueSlidesState
    data class Failed(val message: String) : MosqueSlidesState
}

 
private fun extractMosquePhotos(resources: PDResources?, output: MutableList<Bitmap>) {
    if (resources == null) return
    for (name in resources.xObjectNames) {
        when (val xObject = resources.getXObject(name)) {
            is PDImageXObject -> {
                val image = xObject.image
                if (image.width >= 250 && image.height >= 250) {
                    val scale = minOf(1f, 1600f / maxOf(image.width, image.height))
                    if (scale < 1f) {
                        output.add(
                            Bitmap.createScaledBitmap(
                                image,
                                (image.width * scale).toInt().coerceAtLeast(1),
                                (image.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                        )
                    } else {
                        output.add(image)
                    }
                }
            }
            is PDFormXObject -> extractMosquePhotos(xObject.resources, output)
        }
    }
}

private const val MOSQUE_PDF_URL =
    "https://raw.githubusercontent.com/diycraftchannel83-create/AdzanTime/main/Foto%20Bangunan%20Mesjid.pdf"
private const val MOSQUE_QRIS_URL =
    "https://raw.githubusercontent.com/diycraftchannel83-create/AdzanTime/main/qris.jpeg"

@Composable
fun ShadaqahInfakScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val slidesState by produceState<MosqueSlidesState>(
        initialValue = MosqueSlidesState.Loading,
        key1 = context
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val pdfFile = File(context.cacheDir, "foto_bangunan_mesjid.pdf")
                if (!pdfFile.exists() || pdfFile.length() == 0L) {
                    val connection = URL(MOSQUE_PDF_URL).openConnection() as HttpURLConnection
                    connection.connectTimeout = 20_000
                    connection.readTimeout = 30_000
                    connection.instanceFollowRedirects = true
                    try {
                        connection.inputStream.use { input ->
                            FileOutputStream(pdfFile).use { output -> input.copyTo(output) }
                        }
                    } finally {
                        connection.disconnect()
                    }
                }

                PDFBoxResourceLoader.init(context)
                PDDocument.load(pdfFile).use { document ->
                    val photos = mutableListOf<Bitmap>()
                    document.pages.forEach { page ->
                        extractMosquePhotos(page.resources, photos)
                    }
                    if (photos.isEmpty()) {
                        error("Tidak ditemukan foto bangunan masjid di dalam PDF.")
                    }
                    MosqueSlidesState.Ready(photos)
                }
            }.getOrElse {
                MosqueSlidesState.Failed(
                    it.message ?: "Tidak dapat memuat foto masjid. Periksa koneksi internet."
                )
            }
        }
    }

    var currentSlide by remember { mutableIntStateOf(0) }
    var showQrisFullScreen by remember { mutableStateOf(false) }
    var showLegalDetails by remember { mutableStateOf(false) }
    var showEncouragementDetails by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(com.example.R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(com.example.R.string.donation_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(com.example.R.string.donation_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(com.example.R.string.donation_encouragement_title),
                    modifier = Modifier.fillMaxWidth().clickable { showEncouragementDetails = !showEncouragementDetails },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (showEncouragementDetails) {
                    Text(
                        stringResource(com.example.R.string.donation_encouragement_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Text(
            stringResource(com.example.R.string.donation_qris_title),
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Card(
            modifier = Modifier.fillMaxWidth(0.62f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = MOSQUE_QRIS_URL,
                    contentDescription = stringResource(com.example.R.string.donation_qris_title),
                    modifier = Modifier.fillMaxWidth(0.75f).aspectRatio(1f).clickable { showQrisFullScreen = true },
                    contentScale = ContentScale.Fit
                )
                Text(
                    stringResource(com.example.R.string.donation_qris_instructions),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    stringResource(com.example.R.string.donation_qris_warning),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (showQrisFullScreen) {
            Dialog(onDismissRequest = { showQrisFullScreen = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = {
                                coroutineScope.launch {
                                    runCatching {
                                        val qrisFile = kotlinx.coroutines.withContext(Dispatchers.IO) {
                                            val directory = File(context.cacheDir, "shared").apply { mkdirs() }
                                            val target = File(directory, "qris.jpeg")
                                            val connection = URL(MOSQUE_QRIS_URL).openConnection() as HttpURLConnection
                                            connection.connectTimeout = 20000
                                            connection.readTimeout = 30000
                                            try {
                                                connection.inputStream.use { input ->
                                                    FileOutputStream(target).use { output -> input.copyTo(output) }
                                                }
                                            } finally {
                                                connection.disconnect()
                                            }
                                            target
                                        }
                                        val imageUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", qrisFile)
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/jpeg"
                                            putExtra(Intent.EXTRA_STREAM, imageUri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, context.getString(com.example.R.string.donation_qris_share_title)))
                                    }
                                }
                            }) { Text(stringResource(com.example.R.string.donation_qris_share)) }
                            OutlinedButton(onClick = { showQrisFullScreen = false }) {
                                Text(stringResource(com.example.R.string.donation_qris_close))
                            }
                        }
                        AsyncImage(model = MOSQUE_QRIS_URL, contentDescription = stringResource(com.example.R.string.donation_qris_title), modifier = Modifier.fillMaxWidth().weight(1f), contentScale = ContentScale.Fit)
                        Text(stringResource(com.example.R.string.donation_qris_instructions), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    stringResource(com.example.R.string.donation_legal_title),
                    modifier = Modifier.fillMaxWidth().clickable { showLegalDetails = !showLegalDetails },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (showLegalDetails) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "1. Akta Notaris",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Dikeluarkan oleh: Yemi Djuniawati, SH")
                    Text("Tanggal: 15 Juli 1999")
                    Text("Nomor: 3")
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "2. Surat Keputusan Menteri Hukum dan Hak Asasi Manusia Republik Indonesia",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Tanggal: 15 Desember 2010")
                    Text("Nomor: AHU-1225.AH.02.01-2010")
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "3. Surat Keputusan Kepala Badan Pertanahan Nasional Republik Indonesia",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Tanggal: 17 Oktober 2014")
                    Text("Nomor: 223/KEP-17.3/X/2014")
                }
                }
            }
        }

        Text(
            stringResource(com.example.R.string.donation_gallery_title),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        when (val state = slidesState) {
            MosqueSlidesState.Loading -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(10.dp))
                        Text(stringResource(com.example.R.string.donation_loading))
                    }
                }
            }
            is MosqueSlidesState.Failed -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(com.example.R.string.donation_load_error),
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is MosqueSlidesState.Ready -> {
                if (state.pages.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Image(
                            bitmap = state.pages[currentSlide.coerceIn(state.pages.indices)].asImageBitmap(),
                            contentDescription = stringResource(com.example.R.string.donation_photo_desc, currentSlide + 1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.78f),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { currentSlide = (currentSlide - 1).coerceAtLeast(0) },
                            enabled = currentSlide > 0
                        ) {
                            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = null)
                            Text(stringResource(com.example.R.string.donation_previous))
                        }
                        Text(
                            "${currentSlide + 1} / ${state.pages.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = {
                                currentSlide = (currentSlide + 1).coerceAtMost(state.pages.lastIndex)
                            },
                            enabled = currentSlide < state.pages.lastIndex
                        ) {
                            Text(stringResource(com.example.R.string.donation_next))
                            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
