package com.zaeri.sabourinia.flowerapp

import com.zaeri.sabourinia.flowerapp.utils.TemporaryCameraFileManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class TemporaryCameraFileManagerTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun managedCameraFileIsDeleted() {
        val manager = TemporaryCameraFileManager(temporaryFolder.root)
        val file = manager.create()
        assertTrue(file.exists())

        assertTrue(manager.delete(file))
        assertFalse(file.exists())
    }

    @Test
    fun fileOutsideManagedDirectoryIsNeverDeleted() {
        val manager = TemporaryCameraFileManager(temporaryFolder.root)
        val unrelated = File(temporaryFolder.root, "unrelated.jpg").apply { writeText("keep") }

        assertFalse(manager.delete(unrelated))
        assertTrue(unrelated.exists())
    }
}
