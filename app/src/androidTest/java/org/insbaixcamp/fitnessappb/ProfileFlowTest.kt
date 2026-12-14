package org.insbaixcamp.fitnessappb

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test

class ProfileFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun checklist_guardarActualitzaICancelarConservaLesDades() {
        compose.onNodeWithText("Laia Soler").assertIsDisplayed()
        compose.onNodeWithText("laia.soler@example.com").assertIsDisplayed()
        compose.onNodeWithText("60.0 Kg").assertIsDisplayed()
        compose.onNodeWithContentDescription("Foto de perfil").assertIsDisplayed()
        click("Editar")
        escriure("Nom complet", "Laia Actualitzada")
        escriure("Pes", "63,5")
        click("Objectiu")
        compose.onNodeWithText("Perdre pes").performClick()
        click("Guardar canvis")
        compose.onNodeWithText("Laia Actualitzada").assertIsDisplayed()
        compose.onNodeWithText("63.5 Kg").assertIsDisplayed()
        compose.onNodeWithText("Perdre pes").assertIsDisplayed()

        click("Editar")
        escriure("Nom complet", "Canvi que no es guarda")
        escriure("Pes", "80")
        click("Objectiu")
        compose.onNodeWithText("Mantenir el pes").performClick()
        click("Cancel·lar")
        compose.onNodeWithText("Laia Actualitzada").assertIsDisplayed()
        compose.onNodeWithText("63.5 Kg").assertIsDisplayed()
        compose.onNodeWithText("Perdre pes").assertIsDisplayed()
        compose.onNodeWithText("Canvi que no es guarda").assertDoesNotExist()
        click("Editar")
        compose.onNode(hasText("Laia Actualitzada") and hasSetTextAction()).assertIsDisplayed()
        click("Cancel·lar")
    }

    @Test
    fun eliminarFoto_nomesEsConfirmaEnGuardar() {
        click("Editar")
        click("Eliminar foto")
        compose.onNodeWithContentDescription("Sense foto de perfil").assertIsDisplayed()
        click("Cancel·lar")
        compose.onNodeWithContentDescription("Foto de perfil").assertIsDisplayed()
        click("Editar")
        click("Eliminar foto")
        click("Guardar canvis")
        compose.onNodeWithContentDescription("Sense foto de perfil").assertIsDisplayed()
        click("Editar")
        compose.onNodeWithContentDescription("Sense foto de perfil").assertIsDisplayed()
        click("Cancel·lar")
    }

    private fun click(text: String) {
        compose.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun escriure(label: String, valor: String) {
        compose.onNode(hasText(label) and hasSetTextAction())
            .performScrollTo().performTextReplacement(valor)
    }
}
