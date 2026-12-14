package org.insbaixcamp.fitnessappb

import android.widget.Toast
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Gravació optativa: API real, gestos reals i error de xarxa controlat. */
class TrainingVideoTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val status by lazy { File(instrumentation.targetContext.cacheDir, "infinite-video-status") }

    @Test
    fun gravarLlistatRealIImatgePerDefecte() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("recordTrainingVideo") == "true")
        status.delete()
        compose.onNodeWithText("Entrenament").performClick()
        compose.waitUntil(30_000) { count() >= 25 }
        compose.waitUntil(20_000) { imagesWithStatus("Imatge carregada") > 0 }
        compose.onNodeWithTag("exercise-list").performScrollToIndex(0)
        val initialCount = count()
        val airplane = shell("settings get global airplane_mode_on").trim()
        val wifi = shell("settings get global wifi_on").trim()
        val mobile = shell("settings get global mobile_data").trim()
        try {
            mark("ready")
            Thread.sleep(5_000) // Temps perquè l'enregistrador comenci abans dels gestos.
            advanceUntil(initialCount + 25)
            mark("page-1")
            Thread.sleep(2_000)
            advanceUntil(initialCount + 50)
            mark("page-2")
            Thread.sleep(3_000)
            shell("cmd connectivity airplane-mode enable")
            shell("svc wifi disable")
            shell("svc data disable")
            mark("offline")
            compose.runOnUiThread {
                Toast.makeText(instrumentation.targetContext, "Sense connexió: imatge per defecte", Toast.LENGTH_LONG).show()
            }
            // Entrem en una part de la pàgina encara no visitada ni desada a la memòria cau d'imatges.
            repeat(3) {
                compose.onNodeWithTag("exercise-list").performTouchInput { swipeUp(durationMillis = 650) }
                Thread.sleep(900)
            }
            compose.waitUntil(15_000) { imagesWithStatus("Imatge no disponible") > 0 }
            mark("fallback")
            Thread.sleep(4_000)
            mark("done")
            Thread.sleep(2_000)
        } finally {
            shell("cmd connectivity airplane-mode ${if (airplane == "1") "enable" else "disable"}")
            shell("svc wifi ${if (wifi == "1") "enable" else "disable"}")
            shell("svc data ${if (mobile == "1") "enable" else "disable"}")
        }
    }

    private fun advanceUntil(target: Int) {
        val deadline = System.currentTimeMillis() + 20_000
        while (count() < target && System.currentTimeMillis() < deadline) {
            compose.onNodeWithTag("exercise-list").performTouchInput { swipeUp(durationMillis = 650) }
            Thread.sleep(900)
        }
        check(count() >= target) { "No s'ha carregat la pàgina esperada: ${count()} / $target" }
    }

    private fun count(): Int = runCatching {
        val text = compose.onNodeWithTag("exercise-count").fetchSemanticsNode().config[SemanticsProperties.Text]
            .joinToString { it.text }
        text.substringBefore(' ').toInt()
    }.getOrDefault(0)

    private fun imagesWithStatus(value: String): Int = runCatching {
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value))
            .fetchSemanticsNodes().size
    }.getOrDefault(0)

    private fun mark(phase: String) { status.writeText("$phase|${count()}") }

    private fun shell(command: String): String = instrumentation.uiAutomation.executeShellCommand(command).use {
        android.os.ParcelFileDescriptor.AutoCloseInputStream(it).bufferedReader().readText()
    }
}
