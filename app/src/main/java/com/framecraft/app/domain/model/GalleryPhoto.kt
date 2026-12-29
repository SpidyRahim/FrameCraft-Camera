package com.framecraft.app.domain.model

data class GalleryPhoto(
    val id: Long,
    val uriString: String,
    val displayName: String,
    val dateAddedMillis: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val relativePath: String
)

data class PhotoDetails(
    val photo: GalleryPhoto,
    val cameraMake: String?,
    val cameraModel: String?,
    val aperture: String?,
    val exposureTime: String?,
    val iso: String?,
    val focalLength: String?,
    val orientationLabel: String?
)
