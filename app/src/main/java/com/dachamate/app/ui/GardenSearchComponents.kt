package com.dachamate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.GardenSearchResult

private val SearchForest = Color(0xFF1E513B)
private val SearchMuted = Color(0xFF626F66)

@Composable
fun GardenSearchResultRow(result: GardenSearchResult) {
    val category = when (result.category) {
        "PLANT" -> stringResource(R.string.search_category_plant)
        "ZONE" -> stringResource(R.string.search_category_zone)
        "CARE" -> stringResource(R.string.search_category_care)
        "SEED" -> stringResource(R.string.search_category_seed)
        "SOIL" -> stringResource(R.string.search_category_soil)
        "HARVEST" -> stringResource(R.string.search_category_harvest)
        "PROPERTY" -> stringResource(R.string.search_category_property)
        "INVENTORY" -> stringResource(R.string.search_category_inventory)
        "UTILITY" -> stringResource(R.string.search_category_utility)
        "VISIT" -> stringResource(R.string.search_category_visit)
        "TASK" -> stringResource(R.string.search_category_task)
        "EXPENSE" -> stringResource(R.string.search_category_expense)
        "ROTATION" -> stringResource(R.string.search_category_rotation)
        "REMINDER" -> stringResource(R.string.search_category_reminder)
        "WATER" -> stringResource(R.string.search_category_water)
        "GREENHOUSE" -> stringResource(R.string.search_category_greenhouse)
        "CLIMATE" -> stringResource(R.string.search_category_climate)
        "IRRIGATION" -> stringResource(R.string.search_category_irrigation)
        "IRRIGATION_RUN" -> stringResource(R.string.search_category_irrigation_run)
        else -> result.category
    }
    Card(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(category, color = SearchForest, fontWeight = FontWeight.SemiBold)
            Text(result.title, color = SearchForest, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            if (result.detail.isNotBlank()) Text(result.detail, color = SearchMuted)
        }
    }
}
