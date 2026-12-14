package org.insbaixcamp.fitnessappb

import java.io.IOException
import okhttp3.Request
import okio.Timeout
import org.insbaixcamp.fitnessappb.data.Exercise
import org.insbaixcamp.fitnessappb.data.ExerciseDbApi
import org.insbaixcamp.fitnessappb.data.ExerciseMeta
import org.insbaixcamp.fitnessappb.data.ExerciseResponse
import org.insbaixcamp.fitnessappb.ui.vm.TrainingViewModel
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TrainingViewModelTest {
    @Test
    fun paginaSeguent_utilitzaCursorAfegeixSenseDuplicatsISaturaAlFinal() {
        val api = Api()
        val vm = TrainingViewModel(api)
        assertTrue(vm.isLoading)
        vm.loadMore()
        assertEquals(1, api.calls.size)
        assertEquals(25, api.limits.single())
        api.calls[0].success(page(listOf(exercise("1"), exercise("2")), "cursor-2"))
        vm.loadMore()
        vm.loadMore()
        assertEquals(listOf(null, "cursor-2"), api.cursors)
        api.calls[1].success(page(listOf(exercise("2"), exercise("3")), null))
        assertEquals(listOf("1", "2", "3"), vm.exercises.map { it.exerciseId })
        assertFalse(vm.hasNextPage)
        vm.loadMore()
        assertEquals(2, api.calls.size)
    }

    @Test
    fun filtre_esConservaQuanArribenNousExercicis() {
        val api = Api()
        val vm = TrainingViewModel(api)
        api.calls[0].success(page(listOf(exercise("1", "squat"), exercise("2", "push up")), "next"))
        vm.findExercises("SQUAT")
        vm.loadMore()
        api.calls[1].success(page(listOf(exercise("3", "sumo squat"), exercise("4", "run")), null))
        assertEquals(listOf("1", "3"), vm.exercises.map { it.exerciseId })
        vm.findExercises("")
        assertEquals(4, vm.exercises.size)
    }

    @Test
    fun errorDePagina_conservaDadesIReintentaElMateixCursor() {
        val api = Api()
        val vm = TrainingViewModel(api)
        api.calls[0].success(page(listOf(exercise("1")), "next"))
        vm.loadMore()
        api.calls[1].fail()
        assertNotNull(vm.error)
        assertFalse(vm.isLoading)
        assertEquals(1, vm.exercises.size)
        vm.retry()
        assertNull(vm.error)
        assertEquals(listOf(null, "next", "next"), api.cursors)
        api.calls[2].success(page(listOf(exercise("2")), null))
        assertEquals(2, vm.exercises.size)
    }

    @Test
    fun errorInicial_permetTornarACarregarLaPrimeraPagina() {
        val api = Api()
        val vm = TrainingViewModel(api)
        api.calls[0].fail()
        vm.retry()
        api.calls[1].success(page(listOf(exercise("1")), null))
        assertEquals(listOf(null, null), api.cursors)
        assertEquals(1, vm.exercises.size)
        assertNull(vm.error)
    }

    @Test
    fun cursorRepetit_aturaLesPeticionsPerEvitarUnBucle() {
        val api = Api()
        val vm = TrainingViewModel(api)
        api.calls[0].success(page(listOf(exercise("1")), "same"))
        vm.loadMore()
        api.calls[1].success(page(listOf(exercise("1")), "same"))
        assertFalse(vm.hasNextPage)
        vm.loadMore()
        assertEquals(2, api.calls.size)
    }

    @Test
    fun recarregaDurantUnaPeticio_noEsborraLesPaginesAnteriors() {
        val api = Api()
        val vm = TrainingViewModel(api)
        api.calls[0].success(page(listOf(exercise("1")), "next"))
        vm.loadMore()
        vm.loadExercises()
        assertEquals(1, vm.exercises.size)
        assertEquals(2, api.calls.size)
    }

    private fun exercise(id: String, name: String = "exercise $id") =
        Exercise(id, name, null, listOf("legs"), emptyList(), listOf("quads"), emptyList())

    private fun page(data: List<Exercise>, next: String?) =
        ExerciseResponse(true, ExerciseMeta(100, next != null, next), data)

    private class Api : ExerciseDbApi {
        val calls = mutableListOf<PendingCall>()
        val cursors = mutableListOf<String?>()
        val limits = mutableListOf<Int>()
        override fun getExercises(limit: Int, after: String?): Call<ExerciseResponse> {
            cursors.add(after)
            limits.add(limit)
            return PendingCall().also { calls.add(it) }
        }
        override fun searchExercises(query: String): Call<ExerciseResponse> = error("No s'utilitza en aquesta prova")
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
