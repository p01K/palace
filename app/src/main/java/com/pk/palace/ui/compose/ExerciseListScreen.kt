package com.pk.palace.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pk.palace.model.ExerciseCategory
import com.pk.palace.model.TargetGroup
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
    val filteredExercises by viewModel.filteredExercises.collectAsState()
    val selectedCategories by viewModel.selectedCategories.collectAsState()
    val selectedTargetGroups by viewModel.selectedTargetGroups.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ExerciseFilterSection(
            selectedCategories = selectedCategories,
            selectedTargetGroups = selectedTargetGroups,
            onCategoryToggle = { viewModel.toggleCategory(it) },
            onTargetGroupToggle = { viewModel.toggleTargetGroup(it) },
            onClearFilters = { viewModel.clearFilters() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredExercises.size) { index ->
                val bite = filteredExercises[index]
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

@Composable
fun ExerciseFilterSection(
    selectedCategories: Set<ExerciseCategory>,
    selectedTargetGroups: Set<TargetGroup>,
    onCategoryToggle: (ExerciseCategory) -> Unit,
    onTargetGroupToggle: (TargetGroup) -> Unit,
    onClearFilters: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val activeCount = selectedCategories.size + selectedTargetGroups.size

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (activeCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(text = "$activeCount", fontSize = 12.sp)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeCount > 0) {
                        TextButton(onClick = onClearFilters) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear")
                        }
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Expand Filters"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ExerciseCategory.values()) { category ->
                            FilterChip(
                                selected = selectedCategories.contains(category),
                                onClick = { onCategoryToggle(category) },
                                label = { Text(category.displayName()) },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = category.toDrawable()),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Target Muscle",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TargetGroup.values()) { targetGroup ->
                            val drawableId = runCatching { targetGroup.toDrawable() }.getOrNull()
                            FilterChip(
                                selected = selectedTargetGroups.contains(targetGroup),
                                onClick = { onTargetGroupToggle(targetGroup) },
                                label = { Text(targetGroup.displayName()) },
                                leadingIcon = if (drawableId != null) {
                                    {
                                        Image(
                                            painter = painterResource(id = drawableId),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }
}
