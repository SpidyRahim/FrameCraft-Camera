package com.framecraft.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.framecraft.app.AppContainer
import com.framecraft.app.feature.camera.CameraScreen
import com.framecraft.app.feature.camera.CameraViewModel
import com.framecraft.app.feature.gallery.GalleryScreen
import com.framecraft.app.feature.gallery.GalleryViewModel
import com.framecraft.app.feature.gallery.PhotoViewerScreen
import com.framecraft.app.feature.home.HomeScreen
import com.framecraft.app.feature.home.HomeViewModel
import com.framecraft.app.feature.learning.LearningCenterScreen
import com.framecraft.app.feature.learning.LearningViewModel
import com.framecraft.app.feature.learning.LessonDetailScreen
import com.framecraft.app.feature.library.CompositionLibraryScreen
import com.framecraft.app.feature.library.LibraryViewModel
import com.framecraft.app.feature.presets.PresetsScreen
import com.framecraft.app.feature.presets.PresetsViewModel
import com.framecraft.app.feature.settings.SettingsScreen
import com.framecraft.app.feature.settings.SettingsViewModel
import com.framecraft.app.feature.splash.SplashScreen

@Composable
fun FrameCraftNavHost(
    container: AppContainer
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = FrameCraftRoute.SPLASH
    ) {
        composable(FrameCraftRoute.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(FrameCraftRoute.HOME) {
                        popUpTo(FrameCraftRoute.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(FrameCraftRoute.HOME) {
            val vm: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    settingsRepository = container.settingsRepository,
                    presetRepository = container.presetRepository,
                    galleryRepository = container.galleryRepository,
                    resolveActiveGuidesUseCase = container.resolveActiveGuidesUseCase
                )
            )
            HomeScreen(
                viewModel = vm,
                onOpenCamera = { navController.navigate(FrameCraftRoute.CAMERA) },
                onOpenLibrary = { navController.navigate(FrameCraftRoute.LIBRARY) },
                onOpenPresets = { navController.navigate(FrameCraftRoute.PRESETS) },
                onOpenGallery = { navController.navigate(FrameCraftRoute.GALLERY) },
                onOpenPhoto = { id -> navController.navigate(FrameCraftRoute.photoViewer(id)) },
                onOpenLearning = { navController.navigate(FrameCraftRoute.LEARNING) },
                onOpenSettings = { navController.navigate(FrameCraftRoute.SETTINGS) }
            )
        }

        composable(FrameCraftRoute.CAMERA) {
            val vm: CameraViewModel = viewModel(
                factory = CameraViewModel.Factory(
                    settingsRepository = container.settingsRepository,
                    presetRepository = container.presetRepository,
                    galleryRepository = container.galleryRepository,
                    resolveActiveGuidesUseCase = container.resolveActiveGuidesUseCase,
                    evaluateSmartAlignmentUseCase = container.evaluateSmartAlignmentUseCase,
                    feedbackUtils = container.feedbackUtils
                )
            )
            CameraScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenGallery = { navController.navigate(FrameCraftRoute.GALLERY) },
                onOpenSettings = { navController.navigate(FrameCraftRoute.SETTINGS) },
                onOpenLibrary = { navController.navigate(FrameCraftRoute.LIBRARY) }
            )
        }

        composable(FrameCraftRoute.LIBRARY) {
            val vm: LibraryViewModel = viewModel(
                factory = LibraryViewModel.Factory(
                    settingsRepository = container.settingsRepository,
                    resolveActiveGuidesUseCase = container.resolveActiveGuidesUseCase
                )
            )
            CompositionLibraryScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenCameraWithGuide = {
                    navController.navigate(FrameCraftRoute.CAMERA) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(FrameCraftRoute.PRESETS) {
            val vm: PresetsViewModel = viewModel(
                factory = PresetsViewModel.Factory(
                    presetRepository = container.presetRepository,
                    settingsRepository = container.settingsRepository,
                    resolveActiveGuidesUseCase = container.resolveActiveGuidesUseCase
                )
            )
            PresetsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenCamera = {
                    navController.navigate(FrameCraftRoute.CAMERA) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(FrameCraftRoute.LEARNING) {
            val vm: LearningViewModel = viewModel(
                factory = LearningViewModel.Factory(
                    settingsRepository = container.settingsRepository,
                    resolveActiveGuidesUseCase = container.resolveActiveGuidesUseCase
                )
            )
            LearningCenterScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenLesson = { lessonId ->
                    navController.navigate(FrameCraftRoute.lessonDetail(lessonId))
                }
            )
        }

        composable(
            route = FrameCraftRoute.LESSON_DETAIL,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId").orEmpty()
            val vm: LearningViewModel = viewModel(
                factory = LearningViewModel.Factory(
                    settingsRepository = container.settingsRepository,
                    resolveActiveGuidesUseCase = container.resolveActiveGuidesUseCase
                )
            )
            LessonDetailScreen(
                lessonId = lessonId,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onTryInCamera = {
                    navController.navigate(FrameCraftRoute.CAMERA) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(FrameCraftRoute.GALLERY) {
            val vm: GalleryViewModel = viewModel(
                factory = GalleryViewModel.Factory(container.galleryRepository)
            )
            GalleryScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenPhoto = { photoId ->
                    navController.navigate(FrameCraftRoute.photoViewer(photoId))
                },
                onOpenCamera = { navController.navigate(FrameCraftRoute.CAMERA) }
            )
        }

        composable(
            route = FrameCraftRoute.PHOTO_VIEWER,
            arguments = listOf(navArgument("photoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val photoId = backStackEntry.arguments?.getLong("photoId") ?: -1L
            val vm: GalleryViewModel = viewModel(
                factory = GalleryViewModel.Factory(container.galleryRepository)
            )
            PhotoViewerScreen(
                photoId = photoId,
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(FrameCraftRoute.SETTINGS) {
            val vm: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory(container.settingsRepository)
            )
            SettingsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
