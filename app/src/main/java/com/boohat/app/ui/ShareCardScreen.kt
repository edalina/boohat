package com.boohat.app.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Make a picture of a workout (photo or plain background + details and records) to share or save. */
@Composable
fun ShareCardScreen(workoutId: Long, onBack: () -> Unit) {
    val app = rememberApp()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val content by produceState<ShareCardContent?>(null, workoutId) {
        value = withContext(Dispatchers.IO) {
            val w = app.dao.observeWorkout(workoutId).first() ?: return@withContext null
            ShareCardContent.from(w, app.dao.recordsFor(w))
        }
    }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var showStats by remember { mutableStateOf(true) }
    var showRecords by remember { mutableStateOf(true) }
    var loadingPhoto by remember { mutableStateOf(false) }

    val accent = app.settings.accent.onDark.toArgb()
    val card by produceState<Bitmap?>(null, content, photo, showStats, showRecords, accent) {
        val c = content ?: return@produceState
        value = withContext(Dispatchers.Default) { ShareCardRenderer.render(c, photo, showStats, showRecords, accent) }
    }

    fun usePhoto(uri: Uri) {
        loadingPhoto = true
        scope.launch {
            val loaded = withContext(Dispatchers.IO) { ShareCardFiles.loadPhoto(context, uri) }
            loadingPhoto = false
            if (loaded != null) photo = loaded
            else Toast.makeText(context, "Couldn't open that photo", Toast.LENGTH_SHORT).show()
        }
    }

    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        val uri = cameraUri
        if (taken && uri != null) usePhoto(uri)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) usePhoto(uri)
    }

    fun save(bitmap: Bitmap) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) { ShareCardFiles.saveToGallery(context, bitmap) }
            Toast.makeText(
                context,
                if (ok) "Saved to your gallery (Pictures/Boohat)" else "Couldn't save the picture",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val bitmap = card
        if (granted && bitmap != null) save(bitmap)
        else if (!granted) Toast.makeText(context, "Storage permission is needed to save", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar(title = "Share workout", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(ShareCardRenderer.WIDTH / ShareCardRenderer.HEIGHT.toFloat())
                    .clip(CardShape)
                    .background(Panel),
                contentAlignment = Alignment.Center,
            ) {
                card?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Share card preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (card == null || loadingPhoto) CircularProgressIndicator(color = Accent)
            }

            SectionLabel("Background")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                BackgroundButton("Camera", Icons.Rounded.PhotoCamera, Modifier.weight(1f)) {
                    val uri = ShareCardFiles.newCameraUri(context)
                    cameraUri = uri
                    try {
                        camera.launch(uri)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "No camera app found", Toast.LENGTH_SHORT).show()
                    }
                }
                BackgroundButton("Gallery", Icons.Rounded.PhotoLibrary, Modifier.weight(1f)) {
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                BackgroundButton("Plain", Icons.Rounded.FormatColorFill, Modifier.weight(1f)) { photo = null }
            }

            SectionLabel("Show")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleChip("Stats", showStats) { showStats = it }
                val recordCount = content?.records?.size ?: 0
                ToggleChip(if (recordCount == 0) "Records (none)" else "Records ($recordCount)", showRecords && recordCount > 0, enabled = recordCount > 0) {
                    showRecords = it
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val bitmap = card ?: return@OutlinedButton
                        if (ShareCardFiles.needsStoragePermission(context)) {
                            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        } else {
                            save(bitmap)
                        }
                    },
                    enabled = card != null,
                    modifier = Modifier.weight(1f).height(52.dp),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save")
                }
                Button(
                    onClick = {
                        val bitmap = card ?: return@Button
                        try {
                            ShareCardFiles.share(context, bitmap)
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, "No app to share with", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = card != null,
                    modifier = Modifier.weight(1f).height(52.dp),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share")
                }
            }
            Text(
                "Photos stay on your phone. Nothing is uploaded unless you share it.",
                style = MaterialTheme.typography.bodySmall,
                color = TextLo,
            )
        }
    }
}

@Composable
private fun BackgroundButton(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(48.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, maxLines = 1)
    }
}

@Composable
private fun ToggleChip(label: String, selected: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    FilterChip(
        selected = selected,
        onClick = { onChange(!selected) },
        label = { Text(label) },
        enabled = enabled,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = Ink,
        ),
    )
}
