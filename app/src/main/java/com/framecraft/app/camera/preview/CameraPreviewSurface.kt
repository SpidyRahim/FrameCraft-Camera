package com.framecraft.app.camera.preview

import android.view.ViewGroup
import androidx.camera.view.PreviewView
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Live hardware CameraX PreviewView with pinch-to-zoom and tap-to-focus support.
 */
@Composable
fun CameraPreviewSurface(
    previewView: PreviewView,
    currentZoomRatio: Float,
    minZoomRatio: Float,
    maxZoomRatio: Float,
    onZoomRatioChange: (Float) -> Unit,
    onTapToFocus: (offset: Offset, meteringPoint: androidx.camera.core.MeteringPoint) -> Unit,
    modifier: Modifier = Modifier
) {
    val gestureModifier = Modifier
        .pointerInput(minZoomRatio, maxZoomRatio, currentZoomRatio) {
            detectTransformGestures { _, _, zoom, _ ->
                if (zoom != 1f && maxZoomRatio > minZoomRatio) {
                    val target = (currentZoomRatio * zoom).coerceIn(minZoomRatio, maxZoomRatio)
                    onZoomRatioChange(target)
                }
            }
        }
        .pointerInput(previewView) {
            detectTapGestures { tapOffset ->
                val point = previewView.meteringPointFactory.createPoint(tapOffset.x, tapOffset.y)
                onTapToFocus(tapOffset, point)
            }
        }

    AndroidView(
        factory = {
            previewView.apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        modifier = modifier.then(gestureModifier)
    )
}

@Composable
fun rememberCameraPreviewView(context: android.content.Context): PreviewView {
    return remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
}
