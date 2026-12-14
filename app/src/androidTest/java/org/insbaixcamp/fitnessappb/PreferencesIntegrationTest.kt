package org.insbaixcamp.fitnessappb

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.insbaixcamp.fitnessappb.data.SharedPreferencesManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PreferencesIntegrationTest {

    private lateinit var context: Context
    private lateinit var prefsManager: SharedPreferencesManager
    private lateinit var clauProva: String

    @Before
    fun setUp() {
        // Preparamos el contexto y una clave única antes de cada test
        context = InstrumentationRegistry.getInstrumentation().targetContext
        prefsManager = SharedPreferencesManager.getInstance(context)
        clauProva = "prova_integracio_${UUID.randomUUID()}"
    }

    @After
    fun tearDown() {
        // Limpiamos la clave de prueba al finalizar cada test
        context.getSharedPreferences("fitness_app_prefs", Context.MODE_PRIVATE)
            .edit()
            .remove(clauProva)
            .commit()
    }

    @Test
    fun guardarFloat_recuperaElMateixValor() {
        // Arrange
        val pesEsperat = 64.8f

        // Act
        prefsManager.putFloat(clauProva, pesEsperat)
        val pesRecuperat = prefsManager.getFloat(clauProva)

        // Assert
        assertEquals(pesEsperat, pesRecuperat, 0.001f)
    }

    @Test
    fun actualitzarFloat_sobrescriuValorAnterior() {
        // Arrange
        val pesInicial = 70.0f
        val pesActualitzat = 68.2f
        prefsManager.putFloat(clauProva, pesInicial)

        // Act
        prefsManager.putFloat(clauProva, pesActualitzat)
        val resultat = prefsManager.getFloat(clauProva)

        // Assert
        assertEquals(pesActualitzat, resultat, 0.001f)
    }
}