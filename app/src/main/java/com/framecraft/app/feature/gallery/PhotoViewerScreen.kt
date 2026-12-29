package com.framecraft.app.feature.gallery

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.framecraft.app.core.utils.FormatUtils
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun PhotoViewerScreen(
    photoId: Long,
    viewModel: GalleryViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val details by viewModel.selectedDetails.collectAsStateWithLifecycle()
    val pendingDeleteSender by viewModel.pendingDeleteSender.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (photos.isEmpty()) viewModel.refresh()
    }

    val photo = photos.firstOrNull { it.id == photoId }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val deleteSenderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.onDeleteIntentHandled(
            confirmed = result.resultCode == Activity.RESULT_OK,
            onDeleted = onBack
        )
    }

    LaunchedEffect(pendingDeleteSender) {
        pendingDeleteSender?.let { sender ->
            deleteSenderLauncher.launch(IntentSenderRequest.Builder(sender).build())
        }
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (photo != null) {
            AsyncImage(
                model = photo.uriString,
                contentDescription = photo.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            offset = if (newScale > 1f) offset + pan else Offset.Zero
                        }
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )
        } else {
            Text(
                text = "Photo unavailable",
                color = FrameCraftColors.SecondaryText,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(FrameCraftColors.ScrimSubtle)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = FrameCraftColors.PureWhite
                )
            }
            if (photo != null) {
                Text(
                    text = photo.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrameCraftColors.PureWhite,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
            }
        }

        // Bottom action bar
        if (photo != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(FrameCraftColors.ScrimDark)
                    .navigationBarsPadding()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = photo.mimeType
                            putExtra(Intent.EXTRA_STREAM, Uri.parse(photo.uriString))
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Photo"))
                    }
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = FrameCraftColors.PureWhite)
                }
                IconButton(onClick = { viewModel.loadDetails(photo) }) {
                    Icon(Icons.Rounded.Info, contentDescription = "Photo details", tint = FrameCraftColors.PureWhite)
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FrameCraftColors.WarningCoral)
                }
            }
        }
    }

    if (showDeleteConfirm && photo != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = FrameCraftColors.Charcoal,
            title = { Text("Delete Photo?", color = FrameCraftColors.PureWhite) },
            text = {
                Text(
                    text = "This will permanently remove \"${photo.displayName}\" from your device.",
                    color = FrameCraftColors.SecondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deletePhoto(photo, onDeleted = onBack)
                    }
                ) {
                    Text("Delete", color = FrameCraftColors.WarningCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = FrameCraftColors.PureWhite)
                }
            }
        )
    }

    details?.let { info ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.clearDetails() },
            containerColor = FrameCraftColors.Charcoal,
            contentColor = FrameCraftColors.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Photo Details", style = MaterialTheme.typography.titleLarge)
                DetailRow("File", info.photo.displayName)
                DetailRow("Captured", FormatUtils.formatTimestamp(info.photo.dateAddedMillis))
                if (info.photo.width > 0 && info.photo.height > 0) {
                    DetailRow("Dimensions", "${info.photo.width} × ${info.photo.height}")
                }
                DetailRow("File Size", FormatUtils.formatFileSize(info.photo.sizeBytes))
                DetailRow("Location", info.photo.relativePath)
                listOfNotNull(info.cameraMake, info.cameraModel).takeIf { it.isNotEmpty() }?.let {
                    DetailRow("Device", it.joinToString(" "))
                }
                info.aperture?.let { DetailRow("Aperture", it) }
                info.exposureTime?.let { DetailRow("Shutter", it) }
                info.iso?.let { DetailRow("ISO", it) }
                info.focalLength?.let { DetailRow("Focal Length", it) }
                info.orientationLabel?.let { DetailRow("Orientation", it) }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = FrameCraftColors.SecondaryText)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = FrameCraftColors.PureWhite)
    }
}
