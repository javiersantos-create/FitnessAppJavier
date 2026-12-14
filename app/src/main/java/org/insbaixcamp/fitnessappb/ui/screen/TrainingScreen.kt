package org.insbaixcamp.fitnessappb.ui.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.insbaixcamp.fitnessappb.ui.component.ExerciseItem
import org.insbaixcamp.fitnessappb.ui.theme.FitnessAppBTheme
import org.insbaixcamp.fitnessappb.ui.vm.TrainingViewModel

@Composable
fun TrainingScreen(viewModel: TrainingViewModel = viewModel()) {
    val exercises = viewModel.exercises
    val listState = rememberLazyListState()
    var cercar by remember { mutableStateOf("") }

    // Demanem la pàgina següent una mica abans d'arribar al final.
    val nearEnd by remember(listState, viewModel) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            viewModel.exercises.isNotEmpty() && lastVisible >= 0 && lastVisible >= viewModel.exercises.size - 6
        }
    }
    LaunchedEffect(nearEnd, exercises.size, viewModel.isLoading, viewModel.error, viewModel.hasNextPage) {
        if (nearEnd && !viewModel.isLoading && viewModel.error == null && viewModel.hasNextPage) {
            viewModel.loadMore()
        }
    }
    LaunchedEffect(cercar) { listState.scrollToItem(0) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = cercar,
            onValueChange = {
                cercar = it
                viewModel.findExercises(it)
            },
            label = { Text("Cercar") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(16.dp, 16.dp, 16.dp, 8.dp)
        )
        Text(
            "${viewModel.exercisesTmp.size} exercicis carregats",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).testTag("exercise-count")
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).testTag("exercise-list"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            items(exercises, key = { it.exerciseId }) { exercise -> ExerciseItem(exercise) }
            item(key = "loading-state") {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        viewModel.isLoading -> {
                            CircularProgressIndicator()
                            Text("Carregant exercicis…")
                        }
                        viewModel.error != null -> {
                            Text(viewModel.error!!, color = MaterialTheme.colorScheme.error)
                            Button(onClick = viewModel::retry) { Text("Reintentar") }
                        }
                        exercises.isEmpty() -> {
                            Text(if (cercar.isBlank()) "No hi ha exercicis disponibles." else "Cap coincidència entre els exercicis carregats.")
                            if (viewModel.hasNextPage) {
                                Button(onClick = viewModel::loadMore) { Text("Cercar en més exercicis") }
                            }
                        }
                        !viewModel.hasNextPage -> Text("Has arribat al final del llistat.")
                    }
                }
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun TrainingScreenPreview() {
    FitnessAppBTheme { TrainingScreen(TrainingViewModel()) }
}
