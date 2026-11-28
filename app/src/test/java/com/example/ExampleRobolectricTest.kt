package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.GameSessionViewModel
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Chinatown 1965", appName)
    }

    @Test
    fun `app launches cleanly without initialized FirebaseApp`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        // Simulate an APK built on CI without google-services.json
        FirebaseApp.getApps(app).forEach { it.delete() }

        val viewModel = GameSessionViewModel(app)
        assertNotNull(viewModel.uiState.value)

        val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume()
        assertNotNull(controller.get())
        controller.pause().stop().destroy()
    }

    @Test
    fun `pixel avatar catalog has 30 distinct funny 16x16 portraits that render cleanly`() {
        val catalog = com.example.ui.components.PixelAvatarCatalog.all
        assertEquals(30, catalog.size)
        assertEquals((0..29).toList(), catalog.map { it.id })
        catalog.forEach { spec ->
            assertEquals(16, spec.rows.size)
            spec.rows.forEach { row -> assertEquals(16, row.length) }
            assertNotNull(spec.titleEn.takeIf { it.isNotBlank() })
            assertNotNull(spec.titleFa.takeIf { it.isNotBlank() })
            val bitmap = com.example.ui.components.PixelAvatarCatalog.imageBitmapFor(spec.id)
            assertEquals(16, bitmap.width)
            assertEquals(16, bitmap.height)
        }
    }
}

