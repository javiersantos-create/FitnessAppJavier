package org.insbaixcamp.fitnessappb

import org.insbaixcamp.fitnessappb.utils.CalculadoraIMC
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraIMCUnitTest {

    @Test
    fun calcularIMC_pesNormal_retornaValorCorrecte() {
        // Arrange
        val pesKg = 68.5
        val alcadaCm = 175

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert (68.5 / 1.75^2 = 22.367 -> 22.37)
        assertEquals(22.37, resultat, 0.01)
    }

    @Test
    fun calcularIMC_sobrepes_retornaValorCorrecte() {
        // Arrange
        val pesKg = 92.0
        val alcadaCm = 182

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert (92.0 / 1.82^2 = 27.774 -> 27.77)
        assertEquals(27.77, resultat, 0.01)
    }

    @Test
    fun calcularIMC_alcadaMolBaixa_retornaIMCAlt() {
        // Arrange
        val pesKg = 50.0
        val alcadaCm = 120

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert (50.0 / 1.20^2 = 34.722 -> 34.72)
        assertEquals(34.72, resultat, 0.01)
    }

    @Test
    fun calcularIMC_alcadaMoltAlta_retornaIMCBaix() {
        // Arrange
        val pesKg = 80.0
        val alcadaCm = 210

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert (80.0 / 2.10^2 = 18.140 -> 18.14)
        assertEquals(18.14, resultat, 0.01)
    }

    @Test
    fun calcularIMC_pesZero_retornaZero() {
        // Arrange
        val pesKg = 0.0
        val alcadaCm = 165

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert
        assertEquals(0.0, resultat, 0.01)
    }

    @Test
    fun calcularIMC_alcadaZero_retornaZero() {
        // Arrange
        val pesKg = 75.0
        val alcadaCm = 0

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert
        assertEquals(0.0, resultat, 0.01)
    }

    @Test
    fun calcularIMC_alcadaNegativa_retornaZero() {
        // Arrange
        val pesKg = 75.0
        val alcadaCm = -165

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert
        assertEquals(0.0, resultat, 0.01)
    }

    @Test
    fun calcularIMC_pesNegatiu_retornaZero() {
        // Arrange
        val pesKg = -55.0
        val alcadaCm = 165

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert
        assertEquals(0.0, resultat, 0.01)
    }

    @Test
    fun calcularIMC_ambduesDadesInvalides_retornaZero() {
        // Arrange
        val pesKg = -10.0
        val alcadaCm = -50

        // Act
        val resultat = CalculadoraIMC.calcularIMC(pesKg, alcadaCm)

        // Assert
        assertEquals(0.0, resultat, 0.01)
        assertTrue(resultat == 0.0)
    }
}