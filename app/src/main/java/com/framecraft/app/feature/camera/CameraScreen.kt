package com.framecraft.app.feature.camera

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.GridOff
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.framecraft.app.camera.controller.FrameCraftCameraController
import com.framecraft.app.camera.preview.CameraPreviewSurface
import com.framecraft.app.camera.preview.rememberCameraPreviewView
import com.framecraft.app.composition.customization.OverlayCustomizationSheet
import com.framecraft.app.composition.engine.CompositionOverlayEngine
import com.framecraft.app.core.design.FrameCraftDimensions
import com.framecraft.app.core.permissions.PermissionManager
import com.framecraft.app.core.utils.FormatUtils
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.FlashModeOption
import com.framecraft.app.smart.horizon.HorizonSensorManager
import com.framecraft.app.ui.components.CompositionThumbnail
import com.framecraft.app.ui.components.FocusIndicator
import com.framecraft.app.ui.components.HorizonLevelIndicator
import com.framecraft.app.ui.theme.FrameCraftColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    onBack: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(PermissionManager.hasCameraPermission(context))
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequestedOnce) {
            permissionLauncher.launch(PermissionManager.cameraPermission)
        }
        if (PermissionManager.hasGalleryReadPermission(context)) {
            viewModel.refreshLatestThumbnail()
        }
    }

    // Re-check permission when user returns from App Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = PermissionManager.hasCameraPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (!hasCameraPermission) {
        val showSettingsHint = permissionRequestedOnce &&
            (context as? Activity)?.let {
                !ActivityCompat.shouldShowRequestPermissionRationale(it, PermissionManager.cameraPermission)
            } == true
        CameraPermissionScreen(
            showOpenSettings = showSettingsHint,
            onRequestPermission = { permissionLauncher.launch(PermissionManager.cameraPermission) },
            onOpenAppSettings = { PermissionManager.openAppSettings(context) },
            onBack = onBack
        )
        return
    }

    val previewView = rememberCameraPreviewView(context)
    val cameraController = remember(context) {
        FrameCraftCameraController(
            context = context,
            onCapabilitiesUpdated = viewModel::updateCapabilities,
            onZoomRatioChanged = viewModel::updateZoomRatio,
            onFacesDetected = viewModel::updateFaces,
            onObjectsDetected = viewModel::updateObjects,
            onError = viewModel::reportError
        )
    }
    val horizonManager = remember(context) { HorizonSensorManager(context) }
    val horizonState by horizonManager.horizonState.collectAsStateWithLifecycle()

    LaunchedEffect(horizonState, state.settings.horizonLevelEnabled) {
        if (state.settings.horizonLevelEnabled) {
            viewModel.updateHorizon(horizonState)
        }
    }

    // Manage sensor & camera orientation lifecycle safely
    DisposableEffect(lifecycleOwner, state.settings.horizonLevelEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    cameraController.startOrientationTracking()
                    if (state.settings.horizonLevelEnabled) horizonManager.start()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    cameraController.stopOrientationTracking()
                    horizonManager.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        cameraController.startOrientationTracking()
        if (state.settings.horizonLevelEnabled) horizonManager.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            horizonManager.stop()
            cameraController.stopOrientationTracking()
        }
    }

    DisposableEffect(cameraController) {
        onDispose { cameraController.release() }
    }

    // Rebind CameraX whenever structural camera configuration changes
    LaunchedEffect(
        state.lensFacing,
        state.aspectRatio,
        state.selectedResolution,
        state.settings.faceDetectionEnabled,
        state.settings.objectDetectionEnabled,
        hasCameraPermission
    ) {
        if (hasCameraPermission) {
            cameraController.bind(
                lifecycleOwner = lifecycleOwner,
                previewView = previewView,
                lensFacing = state.lensFacing,
                aspectRatio = state.aspectRatio,
                flashMode = state.flashMode,
                preferredResolution = state.selectedResolution,
                enableFaceDetection = state.settings.faceDetectionEnabled,
                enableObjectDetection = state.settings.objectDetectionEnabled
            )
        }
    }

    LaunchedEffect(state.flashMode) {
        cameraController.setFlashMode(state.flashMode)
    }

    LaunchedEffect(state.exposureIndex) {
        cameraController.setExposureCompensationIndex(state.exposureIndex)
    }

    // Transient UI overlays
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showControlsSheet by remember { mutableStateOf(false) }
    var focusOffset by remember { mutableStateOf<Offset?>(null) }
    var focusTriggerId by remember { mutableLongStateOf(0L) }
    val shutterFlashAlpha = remember { Animatable(0f) }

    // Auto-clear status/error banners
    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2_200L)
            viewModel.consumeStatusMessage()
        }
    }
    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            delay(3_200L)
            viewModel.consumeErrorMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FrameCraftColors.Obsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── TOP BAR ─────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(FrameCraftDimensions.topBarHeight)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = FrameCraftColors.PureWhite
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Only display Flash control when active camera has a real flash unit
                    if (state.capabilities.hasFlash) {
                        IconButton(onClick = { viewModel.cycleFlashMode() }) {
                            Icon(
                                imageVector = when (state.flashMode) {
                                    FlashModeOption.OFF -> Icons.Rounded.FlashOff
                                    FlashModeOption.ON -> Icons.Rounded.FlashOn
                                    FlashModeOption.AUTO -> Icons.Rounded.FlashAuto
                                },
                                contentDescription = "Flash mode: ${state.flashMode.label}",
                                tint = if (state.flashMode == FlashModeOption.OFF) {
                                    FrameCraftColors.PureWhite
                                } else {
                                    FrameCraftColors.AmberGold
                                }
                            )
                        }
                    }

                    // Active aspect ratio pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(FrameCraftColors.Graphite)
                            .clickable { showControlsSheet = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = state.aspectRatio.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = FrameCraftColors.PureWhite
                        )
                    }

                    // Timer indicator pill if enabled
                    if (state.timerOption.seconds > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(FrameCraftColors.AmberGoldMuted)
                                .clickable { showControlsSheet = true }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = state.timerOption.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = FrameCraftColors.AmberGold
                            )
                        }
                    }

                    if (state.capabilities.supportsCameraSwitch) {
                        IconButton(onClick = { viewModel.toggleLensFacing() }) {
                            Icon(
                                imageVector = Icons.Rounded.FlipCameraAndroid,
                                contentDescription = "Switch camera",
                                tint = FrameCraftColors.PureWhite
                            )
                        }
                    }

                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = FrameCraftColors.PureWhite
                        )
                    }
                }
            }

            // ── CENTER VIEWFINDER ───────────────────────────────────────────
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val targetRatio = state.aspectRatio.ratioPortrait
                val availableRatio = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else targetRatio
                val viewfinderModifier = if (availableRatio > targetRatio) {
                    Modifier.fillMaxHeight().aspectRatio(targetRatio, matchHeightConstraintsFirst = true)
                } else {
                    Modifier.fillMaxWidth().aspectRatio(targetRatio)
                }

                Box(
                    modifier = viewfinderModifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black)
                ) {
                    // 1. Live hardware CameraX preview (clean, untouched)
                    CameraPreviewSurface(
                        previewView = previewView,
                        currentZoomRatio = state.zoomRatio,
                        minZoomRatio = state.capabilities.minZoomRatio,
                        maxZoomRatio = state.capabilities.maxZoomRatio,
                        onZoomRatioChange = { target ->
                            cameraController.setZoomRatio(target)
                        },
                        onTapToFocus = { offset, meteringPoint ->
                            focusOffset = offset
                            focusTriggerId = System.currentTimeMillis()
                            cameraController.focusAtPoint(meteringPoint)
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // 2. Transparent Composition Overlay Canvas (NEVER saved into photo!)
                    CompositionOverlayEngine(
                        config = state.settings.overlayConfig,
                        detectedFaces = if (state.settings.faceDetectionEnabled) state.smartAssist.faces else emptyList(),
                        detectedObjects = if (state.settings.objectDetectionEnabled) state.smartAssist.objects else emptyList(),
                        allowVanishingPointDrag = true,
                        onVanishingPointChanged = { nx, ny ->
                            viewModel.updateOverlayConfig {
                                it.copy(vanishingPointX = nx, vanishingPointY = ny)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // 3. Tap-to-focus indicator
                    focusOffset?.let { offset ->
                        FocusIndicator(
                            tapOffset = offset,
                            triggerId = focusTriggerId
                        )
                    }

                    // 4. Shutter flash feedback animation
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(shutterFlashAlpha.value)
                            .background(Color.White)
                    )

                    // 5. Horizon Level Indicator
                    if (state.settings.horizonLevelEnabled && state.smartAssist.horizon.isAvailable) {
                        HorizonLevelIndicator(
                            horizon = state.smartAssist.horizon,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(top = 48.dp)
                        )
                    }

                    // 6. Subtle Smart Assistance Alignment Hint
                    val smartHint = state.smartAssist.faceHint ?: state.smartAssist.objectHint
                    androidx.compose.animation.AnimatedVisibility(
                        visible = smartHint != null && (state.settings.faceDetectionEnabled || state.settings.objectDetectionEnabled),
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(FrameCraftColors.ScrimDark)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = smartHint.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = FrameCraftColors.AmberGold
                            )
                        }
                    }

                    // 7. Timer Countdown Display
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.countdownSecondsRemaining > 0,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = "${state.countdownSecondsRemaining}",
                            fontSize = 84.sp,
                            fontWeight = FontWeight.Light,
                            color = FrameCraftColors.AmberGold
                        )
                    }

                    // 8. Zoom Badge (only if lens supports zoom)
                    if (state.capabilities.supportsZoom) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(FrameCraftColors.ScrimDark)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val quickStops = listOf(1f, 2f, 3f).filter {
                                it in state.capabilities.minZoomRatio..state.capabilities.maxZoomRatio
                            }
                            if (quickStops.size > 1) {
                                quickStops.forEach { stop ->
                                    val selected = kotlin.math.abs(state.zoomRatio - stop) < 0.18f
                                    Text(
                                        text = "${stop.toInt()}×",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) FrameCraftColors.AmberGold else FrameCraftColors.PureWhite,
                                        modifier = Modifier
                                            .clickable { cameraController.setZoomRatio(stop) }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = FormatUtils.formatZoomRatio(state.zoomRatio),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FrameCraftColors.PureWhite
                                )
                            }
                        }
                    }

                    // 9. Status / Error Toast inside viewfinder bottom-top
                    val banner = state.errorMessage ?: state.statusMessage
                    androidx.compose.animation.AnimatedVisibility(
                        visible = banner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (state.capabilities.supportsZoom) 46.dp else 14.dp)
                    ) {
                        val isError = state.errorMessage != null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isError) FrameCraftColors.WarningCoral else FrameCraftColors.ScrimDark)
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = banner.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isError) FrameCraftColors.Obsidian else FrameCraftColors.PureWhite
                            )
                        }
                    }
                }
            }

            // ── BOTTOM CONTROLS ─────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FrameCraftColors.Obsidian)
                    .navigationBarsPadding()
                    .padding(top = 10.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Composition Guide Selector Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Multi-overlay stacking toggle chip
                    item {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (state.multiSelectMode) FrameCraftColors.AmberGoldMuted else FrameCraftColors.Graphite
                                )
                                .border(
                                    1.dp,
                                    if (state.multiSelectMode) FrameCraftColors.AmberGold else FrameCraftColors.Divider,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.toggleMultiSelectMode() }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = "Stack multiple overlays",
                                    tint = if (state.multiSelectMode) FrameCraftColors.AmberGold else FrameCraftColors.SecondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (state.multiSelectMode) "Stack" else "1×",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.multiSelectMode) FrameCraftColors.AmberGold else FrameCraftColors.SecondaryText
                                )
                            }
                        }
                    }

                    items(CompositionGuideType.entries, key = { it.id }) { guide ->
                        val isActive = state.settings.overlayConfig.activeGuides.contains(guide) &&
                            state.settings.overlayConfig.isVisible
                        Column(
                            modifier = Modifier
                                .width(64.dp)
                                .clickable { viewModel.selectGuide(guide) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CompositionThumbnail(
                                guides = setOf(guide),
                                colorOption = state.settings.overlayConfig.colorOption,
                                highlighted = isActive,
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(38.dp)
                            )
                            Text(
                                text = guide.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) FrameCraftColors.AmberGold else FrameCraftColors.SecondaryText,
                                maxLines = 1
                            )
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .clickable { onOpenLibrary() },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(FrameCraftColors.Graphite)
                                    .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GridOn,
                                    contentDescription = "All Guides",
                                    tint = FrameCraftColors.PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Library",
                                style = MaterialTheme.typography.labelSmall,
                                color = FrameCraftColors.SecondaryText
                            )
                        }
                    }
                }

                // Primary Shutter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gallery thumbnail
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FrameCraftColors.Graphite)
                            .border(1.dp, FrameCraftColors.SubtleBorder, RoundedCornerShape(12.dp))
                            .clickable { onOpenGallery() },
                        contentAlignment = Alignment.Center
                    ) {
                        val latestUri = state.latestPhotoUri
                        if (latestUri != null) {
                            AsyncImage(
                                model = latestUri,
                                contentDescription = "Open gallery",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Open gallery",
                                tint = FrameCraftColors.PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Overlay Visibility Toggle
                    IconButton(
                        onClick = { viewModel.toggleOverlayVisibility() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(FrameCraftColors.Graphite)
                    ) {
                        Icon(
                            imageVector = if (state.settings.overlayConfig.isVisible) {
                                Icons.Rounded.Visibility
                            } else {
                                Icons.Rounded.VisibilityOff
                            },
                            contentDescription = "Toggle overlay",
                            tint = if (state.settings.overlayConfig.isVisible) {
                                FrameCraftColors.AmberGold
                            } else {
                                FrameCraftColors.SecondaryText
                            }
                        )
                    }

                    // Tactile Shutter Button
                    Box(
                        modifier = Modifier
                            .size(FrameCraftDimensions.shutterOuter)
                            .clip(CircleShape)
                            .border(3.dp, FrameCraftColors.PureWhite, CircleShape)
                            .clickable {
                                viewModel.triggerShutter {
                                    coroutineScope.launch {
                                        shutterFlashAlpha.snapTo(0.75f)
                                        shutterFlashAlpha.animateTo(0f, tween(durationMillis = 190))
                                    }
                                    cameraController.capturePhoto(
                                        saveFolder = state.settings.saveFolder,
                                        onSuccess = { uri -> viewModel.onPhotoSaved(uri) },
                                        onFailure = { error -> viewModel.onCaptureFailed(error) }
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isCapturing) {
                            CircularProgressIndicator(
                                color = FrameCraftColors.AmberGold,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(FrameCraftDimensions.shutterInner)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.countdownSecondsRemaining > 0) {
                                            FrameCraftColors.AmberGold
                                        } else {
                                            FrameCraftColors.PureWhite
                                        }
                                    )
                            )
                        }
                    }

                    // Customize Overlay Button
                    IconButton(
                        onClick = { showCustomizeSheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(FrameCraftColors.Graphite)
                    ) {
                        Icon(
                            imageVector = if (state.settings.overlayConfig.isVisible) {
                                Icons.Rounded.GridOn
                            } else {
                                Icons.Rounded.GridOff
                            },
                            contentDescription = "Customize overlay",
                            tint = FrameCraftColors.PureWhite
                        )
                    }

                    // Pro Camera Controls Sheet Button
                    IconButton(
                        onClick = { showControlsSheet = true },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FrameCraftColors.Graphite)
                            .border(1.dp, FrameCraftColors.SubtleBorder, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Camera controls",
                            tint = FrameCraftColors.PureWhite
                        )
                    }
                }
            }
        }
    }

    if (showCustomizeSheet) {
        OverlayCustomizationSheet(
            config = state.settings.overlayConfig,
            onDismiss = { showCustomizeSheet = false },
            onUpdate = viewModel::updateOverlayConfig,
            onResetOverlay = viewModel::resetOverlay
        )
    }

    if (showControlsSheet) {
        CameraControlsSheet(
            state = state,
            onDismiss = { showControlsSheet = false },
            onAspectRatioSelected = viewModel::setAspectRatio,
            onTimerSelected = viewModel::setTimerOption,
            onResolutionSelected = viewModel::setResolution,
            onExposureIndexChanged = viewModel::setExposureIndex,
            onHorizonToggle = viewModel::setHorizonLevelEnabled,
            onFaceToggle = viewModel::setFaceDetectionEnabled,
            onObjectToggle = viewModel::setObjectDetectionEnabled,
            onPresetSelected = viewModel::applyPreset
        )
    }
}

@Composable
private fun CameraPermissionScreen(
    showOpenSettings: Boolean,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = FrameCraftColors.Obsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(FrameCraftColors.Graphite),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = FrameCraftColors.AmberGold,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Camera Access Required",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "FrameCraft needs access to your camera to show a live preview with real-time composition guides and capture photographs. Everything stays offline on your device.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = FrameCraftColors.SecondaryText
            )
            Spacer(modifier = Modifier.height(26.dp))
            if (showOpenSettings) {
                Button(
                    onClick = onOpenAppSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FrameCraftColors.AmberGold,
                        contentColor = FrameCraftColors.Obsidian
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open App Settings")
                }
            } else {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FrameCraftColors.AmberGold,
                        contentColor = FrameCraftColors.Obsidian
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Camera Permission")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go Back", color = FrameCraftColors.PureWhite)
            }
        }
    }
}
