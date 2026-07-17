package com.zaeri.sabourinia.flowerapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StartupAndPrivacyPolicyTest {
    @Test
    fun startupContainsNoAutomaticBenchmarkExecution() {
        val kotlinSource = File("src/main/java")
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .joinToString("\n") { it.readText() }

        assertFalse(kotlinSource.contains("BenchmarkLogger"))
        assertFalse(kotlinSource.contains("benchmark_images"))
    }

    @Test
    fun manifestRequiresNoInternetOrStoragePermission() {
        val manifest = File("src/main/AndroidManifest.xml").readText()

        assertFalse(manifest.contains("android.permission.INTERNET"))
        assertFalse(manifest.contains("READ_EXTERNAL_STORAGE"))
        assertFalse(manifest.contains("WRITE_EXTERNAL_STORAGE"))
        assertFalse(manifest.contains("READ_MEDIA_IMAGES"))
        assertTrue(manifest.contains("android.permission.CAMERA"))
    }
}
