package com.dachamate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.GardenPlant
import com.dachamate.app.data.GardenSearchResult
import com.dachamate.app.ui.components.DachaHeroBanner
import com.dachamate.app.ui.components.DachaMetricTile

@Composable
internal fun DachaHomeSection(
    currentGardenName: String,
    gardenPlants: List<GardenPlant>,
    dueWaterCount: Int,
    distinctBedsCount: Int,
    globalSearchQuery: String,
    onGlobalSearchQueryChange: (String) -> Unit,
    searchResults: List<GardenSearchResult>,
    isTwoPane: Boolean,
    onAddPlant: () -> Unit,
    plantCard: @Composable (GardenPlant) -> Unit,
    emptyState: @Composable () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DachaHeroBanner(
            greeting = stringResource(R.string.greeting),
            subtitle = stringResource(R.string.overview_subtitle),
            gardenName = currentGardenName,
            addPlantLabel = stringResource(R.string.add_plant),
            onAddPlant = onAddPlant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DachaMetricTile(
                label = stringResource(R.string.stat_plants),
                value = gardenPlants.size.toString(),
                icon = Icons.Filled.LocalFlorist,
                modifier = Modifier.weight(1f),
            )
            DachaMetricTile(
                label = stringResource(R.string.stat_due),
                value = dueWaterCount.toString(),
                icon = Icons.Filled.WaterDrop,
                isAttention = dueWaterCount > 0,
                modifier = Modifier.weight(1f),
            )
            DachaMetricTile(
                label = stringResource(R.string.stat_beds),
                value = distinctBedsCount.toString(),
                icon = Icons.Filled.GridView,
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            stringResource(R.string.search_all_records_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        OutlinedTextField(
            value = globalSearchQuery,
            onValueChange = { onGlobalSearchQueryChange(it.take(80)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (globalSearchQuery.isNotBlank()) {
                    IconButton(onClick = { onGlobalSearchQueryChange("") }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cancel),
                        )
                    }
                }
            },
            label = { Text(stringResource(R.string.search_all_records_hint)) },
            singleLine = true,
        )
        if (globalSearchQuery.isNotBlank()) {
            Text(
                stringResource(R.string.search_results_count, searchResults.size),
                color = muted,
                style = MaterialTheme.typography.bodySmall,
            )
            if (searchResults.isEmpty()) {
                Text(stringResource(R.string.search_no_results), color = muted)
            }
            searchResults.forEach { GardenSearchResultRow(it) }
        }
        Text(
            stringResource(R.string.upcoming_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        val upcomingPlants = gardenPlants.sortedBy { it.nextWateringEpochDay }.take(4)
        if (isTwoPane && upcomingPlants.size > 1) {
            upcomingPlants.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { plant ->
                        Box(Modifier.weight(1f)) {
                            plantCard(plant)
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            upcomingPlants.forEach { plant ->
                plantCard(plant)
            }
        }
        if (gardenPlants.isEmpty()) emptyState()
    }
}
