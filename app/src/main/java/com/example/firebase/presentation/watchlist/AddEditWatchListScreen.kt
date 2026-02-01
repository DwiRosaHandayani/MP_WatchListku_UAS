package com.example.firebase.presentation.watchlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.firebase.data.model.WatchList
import com.example.firebase.data.model.WatchStatus
import com.example.firebase.data.model.WatchType
import com.example.firebase.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWatchListScreen(
    watchList: WatchList? = null,
    onSave: (String, String, String, Float, String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(watchList?.title ?: "") }
    var selectedType by remember { mutableStateOf(watchList?.type ?: WatchType.MOVIE.name) }
    var selectedStatus by remember { mutableStateOf(watchList?.status ?: WatchStatus.PLAN.name) }
    var rating by remember { mutableFloatStateOf(watchList?.rating ?: 0f) }
    var notes by remember { mutableStateOf(watchList?.notes ?: "") }

    val isEditMode = watchList != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit WatchList" else "Add WatchList") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title *") },
                placeholder = { Text("e.g., Inception, Breaking Bad") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            // Type Selection
            Text("Type *", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WatchType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type.name,
                        onClick = { selectedType = type.name },
                        label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Status Selection
            Text("Status *", style = MaterialTheme.typography.labelLarge)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WatchStatus.entries.forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status.name,
                        onClick = { selectedStatus = status.name },
                        label = { Text(status.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Rating Input
            Text("Rating (Optional)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    IconButton(
                        onClick = {
                            rating = if (rating == (index + 1).toFloat()) 0f else (index + 1).toFloat()
                        }
                    ) {
                        Icon(
                            imageVector = if (index < rating.toInt()) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Star ${index + 1}",
                            tint = if (index < rating.toInt()) StarGold
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            if (rating > 0) {
                Text(
                    text = "Rating: ${rating.toInt()} / 5",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }

            // Notes Input
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("Your thoughts, recommendations, etc.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5,
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save Button (lebih gelap, dari theme primaryContainer)
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title.trim(), selectedType, selectedStatus, rating, notes.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            ) {
                Text(if (isEditMode) "Update" else "Add to WatchList")
            }

            // Cancel Button
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    }
}
