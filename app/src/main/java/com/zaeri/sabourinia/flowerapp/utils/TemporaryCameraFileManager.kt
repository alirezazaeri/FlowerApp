package com.zaeri.sabourinia.flowerapp.utils

import java.io.File

class TemporaryCameraFileManager(private val cacheDirectory: File) {
    private val cameraDirectory = File(cacheDirectory, CAMERA_DIRECTORY)

    fun create(): File {
        check(cameraDirectory.exists() || cameraDirectory.mkdirs()) {
            "Unable to create the temporary camera directory."
        }
        return File.createTempFile(FILE_PREFIX, FILE_SUFFIX, cameraDirectory)
    }

    fun delete(file: File?): Boolean {
        if (file == null || !isManagedFile(file)) return false
        return !file.exists() || file.delete()
    }

    fun cleanStaleFiles(
        nowMillis: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = DEFAULT_MAX_AGE_MILLIS
    ): Int {
        if (!cameraDirectory.isDirectory) return 0
        return cameraDirectory.listFiles()
            .orEmpty()
            .filter(::isManagedFile)
            .filter { nowMillis - it.lastModified() >= maxAgeMillis }
            .count { it.delete() }
    }

    private fun isManagedFile(file: File): Boolean {
        val parent = runCatching { file.canonicalFile.parentFile }.getOrNull()
        val expectedParent = runCatching { cameraDirectory.canonicalFile }.getOrNull()
        return parent == expectedParent &&
            file.name.startsWith(FILE_PREFIX) &&
            file.name.endsWith(FILE_SUFFIX)
    }

    companion object {
        const val CAMERA_DIRECTORY = "camera_images"
        private const val FILE_PREFIX = "flower_capture_"
        private const val FILE_SUFFIX = ".jpg"
        private const val DEFAULT_MAX_AGE_MILLIS = 24L * 60L * 60L * 1_000L
    }
}
