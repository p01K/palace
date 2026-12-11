package com.pk.palace.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pk.palace.ui.viewmodel.ExerciseViewModel

@Composable
fun ExerciseListScreen(
    viewModel: ExerciseViewModel,
    onItemSelected: (String) -> Unit
) {
    ExerciseList(viewModel, onItemSelected)
}

@Composable
fun ExerciseList(
    viewModel: ExerciseViewModel = viewModel(),
    onItemSelected: (String) -> Unit = {}
) {
    val notes by viewModel.exercises.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(notes.size) { index ->
                val bite = notes[index]
                ExerciseListItem(
                    text = bite.title,
                    categories = bite.categories,
                    targetGroups = bite.targetGroups,
                    onClick = { onItemSelected(bite.id.value.toString()) }
                )
            }
        }
    }
}
