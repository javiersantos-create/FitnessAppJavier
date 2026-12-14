package org.insbaixcamp.fitnessappb

import android.net.Uri
import android.util.Base64
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.insbaixcamp.fitnessappb.data.Exercise
import org.insbaixcamp.fitnessappb.ui.component.ExerciseItem
import org.insbaixcamp.fitnessappb.ui.theme.FitnessAppBTheme
import org.junit.Rule
import org.junit.Test
import java.io.File

class ExerciseImageTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun imatgeAbsentOErrorDeCarrega_mostrenElRecursPerDefecte() {
        compose.runOnUiThread {
            compose.activity.setContent {
                FitnessAppBTheme {
                    Column {
                        ExerciseItem(exercise("Sense URL", null))
                        ExerciseItem(exercise("URL errònia", "file:///does-not-exist/exercise.gif"))
                    }
                }
            }
        }
        compose.waitUntil(10_000) {
            compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Imatge no disponible"))
                .fetchSemanticsNodes().size == 2
        }
        compose.onNodeWithContentDescription("Imatge de Sense URL").assertIsDisplayed()
        compose.onNodeWithContentDescription("Imatge de URL errònia").assertIsDisplayed()
        compose.onAllNodesWithText("Imatge no disponible").assertCountEquals(2)
    }

    @Test
    fun gifValid_esDescodificaCorrectament() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("exercise-test-", ".gif", context.cacheDir)
        // GIF mínim creat com a dada de prova, sense recursos d'una API externa.
        file.writeBytes(Base64.decode("R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7", Base64.DEFAULT))
        try {
            compose.runOnUiThread {
                compose.activity.setContent {
                    FitnessAppBTheme { ExerciseItem(exercise("GIF de prova", Uri.fromFile(file).toString())) }
                }
            }
            compose.waitUntil(10_000) {
                compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Imatge carregada"))
                    .fetchSemanticsNodes().size == 1
            }
            compose.onNodeWithText("Imatge no disponible").assertDoesNotExist()
        } finally {
            file.delete()
        }
    }

    private fun exercise(name: String, image: String?) =
        Exercise(name, name, image, listOf("legs"), emptyList(), listOf("quads"), emptyList())
}
