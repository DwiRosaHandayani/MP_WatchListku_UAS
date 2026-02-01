package com.example.firebase.presentation.watchlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.data.model.UserData
import com.example.firebase.data.model.WatchList
import com.example.firebase.data.model.WatchStatus
import com.example.firebase.data.model.WatchType
import com.example.firebase.ui.theme.CompletedGreen
import com.example.firebase.ui.theme.MovieBadge
import com.example.firebase.ui.theme.PlanBlue
import com.example.firebase.ui.theme.SeriesBadge
import com.example.firebase.ui.theme.StarGold
import com.example.firebase.ui.theme.WatchingOrange
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchListScreen(
    userData: UserData?,
    viewModel: WatchListViewModel,
    onSignOut: () -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    val watchLists by viewModel.watchLists.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val filteredLists = remember(watchLists, selectedFilter) {
        if (selectedFilter == null) watchLists
        else watchLists.filter { it.status == selectedFilter!!.name }
    }

    // Load data saat pertama kali
    LaunchedEffect(userData) {
        userData?.userId?.let { userId ->
            viewModel.loadWatchLists(userId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WatchListKu") },
                actions = {
                    TextButton(onClick = onSignOut) {
                        Text("Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add WatchList")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // User Info
            if (userData != null) {
                UserInfoCard(userData)
            }

            // Filter Chips
            FilterSection(
                selectedFilter = selectedFilter,
                onFilterChange = { viewModel.setFilter(it) }
            )

            // Stats
            StatsSection(watchLists = watchLists)

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // List
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredLists.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedFilter == null) "Belum ada watchlist"
                        else "Tidak ada ${selectedFilter!!.name.lowercase()}",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredLists, key = { it.id }) { watchList ->
                        WatchListItem(
                            watchList = watchList,
                            onClick = { onNavigateToDetail(watchList.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UserInfoCard(userData: UserData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "👋 Halo, ${userData.username ?: "User"}!",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSection(
    selectedFilter: WatchStatus?,
    onFilterChange: (WatchStatus?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedFilter == null,
            onClick = { onFilterChange(null) },
            label = { Text("All") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        WatchStatus.entries.forEach { status ->
            FilterChip(
                selected = selectedFilter == status,
                onClick = { onFilterChange(status) },
                label = { Text(status.name.lowercase().replaceFirstChar { it.uppercase() }) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
fun StatsSection(watchLists: List<WatchList>) {
    val planCount = watchLists.count { it.status == WatchStatus.PLAN.name }
    val watchingCount = watchLists.count { it.status == WatchStatus.WATCHING.name }
    val completedCount = watchLists.count { it.status == WatchStatus.COMPLETED.name }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem("Plan", planCount, PlanBlue)
        StatItem("Watching", watchingCount, WatchingOrange)
        StatItem("Completed", completedCount, CompletedGreen)
    }
}

@Composable
fun StatItem(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun WatchListItem(
    watchList: WatchList,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title + Type Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = watchList.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Type Badge (soft pink / soft purple)
                Text(
                    text = watchList.type,
                    fontSize = 11.sp,
                    color = Color.White,
                    modifier = Modifier
                        .background(
                            color = if (watchList.type == WatchType.MOVIE.name) MovieBadge else SeriesBadge,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status Badge + Rating
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                val statusBg = when (watchList.status) {
                    WatchStatus.PLAN.name -> PlanBlue.copy(alpha = 0.18f)
                    WatchStatus.WATCHING.name -> WatchingOrange.copy(alpha = 0.18f)
                    WatchStatus.COMPLETED.name -> CompletedGreen.copy(alpha = 0.18f)
                    else -> Color.LightGray.copy(alpha = 0.2f)
                }

                val statusTextColor = when (watchList.status) {
                    WatchStatus.PLAN.name -> PlanBlue
                    WatchStatus.WATCHING.name -> WatchingOrange
                    WatchStatus.COMPLETED.name -> CompletedGreen
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                }

                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = watchList.status.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = statusTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Rating
                if (watchList.rating > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", watchList.rating),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Notes preview
            if (watchList.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = watchList.notes,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
