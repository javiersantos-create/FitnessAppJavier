package org.insbaixcamp.fitnessappb

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import okhttp3.Request
import okio.Timeout
import org.insbaixcamp.fitnessappb.data.*
import org.insbaixcamp.fitnessappb.ui.screen.TrainingScreen
import org.insbaixcamp.fitnessappb.ui.theme.FitnessAppBTheme
import org.insbaixcamp.fitnessappb.ui.vm.TrainingViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class TrainingScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val api = Api()

    private fun openTraining() {
        compose.runOnUiThread {
            val vm = TrainingViewModel(api)
            compose.activity.setContent { FitnessAppBTheme { TrainingScreen(vm) } }
        }
        compose.waitForIdle()
    }

    @Test
    fun scroll_carregaTresPaginesIConservaElsExercicisAnteriors() {
        openTraining()
        compose.onNodeWithText("Carregant exercicis…").assertIsDisplayed()
        compose.runOnIdle { api.calls[0].success(page(0, 25, "page-2")) }
        compose.onNodeWithText("25 exercicis carregats").assertIsDisplayed()
        compose.onNodeWithTag("exercise-list").performScrollToIndex(22)
        compose.runOnIdle { assertEquals(2, api.calls.size) }
        compose.onNodeWithText("Carregant exercicis…").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { api.calls[1].success(page(25, 50, "page-3")) }
        compose.onNodeWithText("50 exercicis carregats").assertIsDisplayed()
        compose.onNodeWithTag("exercise-list").performScrollToIndex(47)
        compose.runOnIdle { assertEquals(3, api.calls.size) }
        compose.runOnIdle { api.calls[2].success(page(50, 55, null)) }
        compose.onNodeWithTag("exercise-list").performScrollToIndex(54)
        compose.onNodeWithText("Has arribat al final del llistat.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("55 exercicis carregats").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf(null, "page-2", "page-3"), api.cursors) }
        compose.onNodeWithTag("exercise-list").performScrollToIndex(0)
        compose.onNodeWithText("Exercici 0").assertIsDisplayed()
    }

    @Test
    fun errorDePagina_mostraReintentarISegueixDesDelMateixPunt() {
        openTraining()
        compose.runOnIdle { api.calls[0].success(page(0, 25, "page-2")) }
        compose.onNodeWithTag("exercise-list").performScrollToIndex(22)
        compose.runOnIdle { api.calls[1].fail() }
        compose.onNodeWithText("25 exercicis carregats").assertIsDisplayed()
        compose.onNodeWithText("Reintentar").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(listOf(null, "page-2", "page-2"), api.cursors)
            api.calls[2].success(page(25, 30, null))
        }
        compose.onNodeWithText("30 exercicis carregats").assertIsDisplayed()
    }

    private fun page(start: Int, end: Int, next: String?) = ExerciseResponse(
        true, ExerciseMeta(55, next != null, next), (start until end).map {
            Exercise("test-$it", "Exercici $it", null, listOf("legs"), emptyList(), listOf("quads"), emptyList())
        }
    )

    private class Api : ExerciseDbApi {
        val calls = mutableListOf<PendingCall>()
        val cursors = mutableListOf<String?>()
        override fun getExercises(limit: Int, after: String?): Call<ExerciseResponse> {
            cursors.add(after)
            return PendingCall().also { calls.add(it) }
        }
        override fun searchExercises(query: String): Call<ExerciseResponse> = error("No s'utilitza")
    }

    private class PendingCall : Call<ExerciseResponse> {
        private lateinit var callback: Callback<ExerciseResponse>
        private var cancelled = false
        override fun enqueue(callback: Callback<ExerciseResponse>) { this.callback = callback }
        fun success(body: ExerciseResponse) { callback.onResponse(this, Response.success(body)) }
        fun fail() { callback.onFailure(this, IOException("Network unavailable")) }
        override fun cancel() { cancelled = true }
        override fun isCanceled() = cancelled
        override fun isExecuted() = ::callback.isInitialized
        override fun clone(): Call<ExerciseResponse> = PendingCall()
        override fun execute(): Response<ExerciseResponse> = error("Només asíncron")
        override fun request(): Request = Request.Builder().url("https://example.com/").build()
        override fun timeout(): Timeout = Timeout.NONE
    }
}
