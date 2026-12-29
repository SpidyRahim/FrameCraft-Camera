package com.framecraft.app.core.navigation

object FrameCraftRoute {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val CAMERA = "camera"
    const val LIBRARY = "library"
    const val PRESETS = "presets"
    const val LEARNING = "learning"
    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val GALLERY = "gallery"
    const val PHOTO_VIEWER = "photo/{photoId}"
    const val SETTINGS = "settings"

    fun lessonDetail(lessonId: String): String = "lesson/$lessonId"
    fun photoViewer(photoId: Long): String = "photo/$photoId"
}
