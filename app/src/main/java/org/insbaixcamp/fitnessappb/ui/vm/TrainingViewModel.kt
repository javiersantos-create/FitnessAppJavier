package org.insbaixcamp.fitnessappb.ui.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.insbaixcamp.fitnessappb.data.Exercise
import org.insbaixcamp.fitnessappb.data.ExerciseApiClient
import org.insbaixcamp.fitnessappb.data.ExerciseDbApi
import org.insbaixcamp.fitnessappb.data.ExerciseResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TrainingViewModel(
    private val api: ExerciseDbApi = ExerciseApiClient.service
) : ViewModel() {
    // Totes les pàgines carregades i el resultat del filtre actual.
    var exercisesTmp by mutableStateOf<List<Exercise>>(emptyList())
        private set
    var exercises by mutableStateOf<List<Exercise>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var hasNextPage by mutableStateOf(false)
        private set

    private var searchQuery = ""
    private var nextCursor: String? = null
    private var currentCall: Call<ExerciseResponse>? = null

    init {
        loadExercises()
    }

    fun findExercises(query: String) {
        searchQuery = query
        exercises = exercisesTmp.filter { it.name.contains(query, ignoreCase = true) }
    }

    fun loadExercises() {
        if (isLoading) return
        nextCursor = null
        hasNextPage = false
        exercisesTmp = emptyList()
        findExercises(searchQuery)
        requestExercises(null)
    }

    fun loadMore() {
        if (isLoading || !hasNextPage) return
        requestExercises(nextCursor ?: return)
    }

    // Conservem el cursor i les pàgines anteriors si falla una petició.
    fun retry() {
        if (!isLoading) requestExercises(nextCursor)
    }

    private fun requestExercises(cursor: String?) {
        if (isLoading) return
        isLoading = true
        error = null
        val call = api.getExercises(after = cursor)
        currentCall = call
        call.enqueue(object : Callback<ExerciseResponse> {
            override fun onResponse(call: Call<ExerciseResponse>, response: Response<ExerciseResponse>) {
                if (call !== currentCall) return
                isLoading = false
                currentCall = null
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    exercisesTmp = (if (cursor == null) body.data else exercisesTmp + body.data)
                        .distinctBy { it.exerciseId }
                    // Un cursor repetit no ha de provocar un bucle de peticions.
                    nextCursor = body.meta.nextCursor?.takeIf { it.isNotBlank() && it != cursor }
                    hasNextPage = body.meta.hasNextPage && nextCursor != null
                    findExercises(searchQuery)
                } else {
                    error = "No s'han pogut carregar els exercicis. Torna-ho a provar."
                }
            }

            override fun onFailure(call: Call<ExerciseResponse>, t: Throwable) {
                if (call !== currentCall) return
                isLoading = false
                currentCall = null
                if (!call.isCanceled) error = "Error de connexió. Torna-ho a provar."
            }
        })
    }

    override fun onCleared() {
        currentCall?.cancel()
        currentCall = null
        super.onCleared()
    }
}
