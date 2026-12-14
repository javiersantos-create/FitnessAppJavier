package org.insbaixcamp.fitnessappb

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Color
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

class PhotoPickerTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    @SdkSuppress(minSdkVersion = 29)
    fun seleccionarFoto_delSistemaEsMostraIEsGuardaAlPerfil() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val resolver = instrumentation.targetContext.contentResolver
        val uri = checkNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "fitness-test-photo.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/FitnessTest")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }))
        try {
            val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.RED)
            resolver.openOutputStream(uri)!!.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
            bitmap.recycle()
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            compose.onNodeWithText("Editar").performScrollTo().performClick()
            compose.onNodeWithText("Canviar foto").performClick()

            var photo: AccessibilityNodeInfo? = null
            try {
                compose.waitUntil(15_000) {
                    photo = trobarFoto(instrumentation.uiAutomation.rootInActiveWindow)
                    photo != null
                }
            } catch (error: Throwable) {
                throw AssertionError(descriure(instrumentation.uiAutomation.rootInActiveWindow), error)
            }
            check(photo!!.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            // Les versions recents del selector demanen confirmar amb Done.
            var done: AccessibilityNodeInfo? = null
            compose.waitUntil(15_000) {
                val root = instrumentation.uiAutomation.rootInActiveWindow
                done = trobarConfirmacio(root)
                done != null || root?.packageName == instrumentation.targetContext.packageName
            }
            done?.let { check(it.performAction(AccessibilityNodeInfo.ACTION_CLICK)) }
            compose.waitUntil(15_000) { fotoEsVermella() }
            compose.onNodeWithText("Guardar canvis").performScrollTo().performClick()
            compose.waitUntil(15_000) { fotoEsVermella() }
        } finally {
            resolver.delete(uri, null, null)
        }
    }

    private fun trobarFoto(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        val description = node.contentDescription?.toString().orEmpty()
        if (description.any { it.isDigit() } &&
            listOf("Photo", "Foto", "Imatge").any { description.startsWith(it) }) {
            var target: AccessibilityNodeInfo? = node
            while (target != null && !target.isClickable) target = target.parent
            return target
        }
        for (index in 0 until node.childCount) {
            trobarFoto(node.getChild(index))?.let { return it }
        }
        return null
    }

    private fun trobarConfirmacio(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.text?.toString() in listOf("Done", "Hecho", "Fet") ||
            node.contentDescription?.toString() in listOf("Done", "Hecho", "Fet")) {
            var target: AccessibilityNodeInfo? = node
            while (target != null && !target.isClickable) target = target.parent
            return target
        }
        for (index in 0 until node.childCount) {
            trobarConfirmacio(node.getChild(index))?.let { return it }
        }
        return null
    }

    private fun descriure(node: AccessibilityNodeInfo?): String {
        if (node == null) return "Sense finestra activa"
        return "${node.className}: ${node.text} / ${node.contentDescription} / clickable=${node.isClickable}\n" +
            (0 until node.childCount).joinToString("") { descriure(node.getChild(it)) }
    }

    private fun fotoEsVermella(): Boolean = runCatching {
        val image = compose.onNodeWithContentDescription("Foto de perfil").captureToImage()
        val pixel = image.toPixelMap()[image.width / 2, image.height / 2]
        pixel.red > 0.9f && pixel.green < 0.1f && pixel.blue < 0.1f
    }.getOrDefault(false)
}
