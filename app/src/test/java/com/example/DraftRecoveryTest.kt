package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.document.CanonicalDocument
import com.example.document.DocumentLayer
import com.example.storage.ProjectStorageManager
import com.example.viewmodel.StudioViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DraftRecoveryTest {
    @Test
    fun `startup preserves a pending draft`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val storage = ProjectStorageManager(app)
        val saved = CanonicalDocument(
            title = "Existing drawing",
            layers = listOf(DocumentLayer("saved_layer", "Saved ink")),
            activeLayerId = "saved_layer"
        )
        assertTrue(runBlocking { storage.saveLocalDraftAtomic(saved).isSuccess })

        val reopenedViewModel = StudioViewModel(app)
        assertTrue(reopenedViewModel.uiState.value.hasLocalDraft)
        ShadowLooper.idleMainLooper()
        ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS)

        val onDisk = runBlocking { storage.loadLocalDraft().getOrThrow() }
        assertEquals(saved.documentId, onDisk.documentId)
        assertEquals("Existing drawing", onDisk.title)
        assertEquals(listOf("saved_layer"), onDisk.layers.map { it.id })

    }
}
