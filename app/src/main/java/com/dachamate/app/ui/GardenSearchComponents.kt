package com.dachamate.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.GardenSearchResult
import com.dachamate.app.ui.theme.LocalDachaMateColors

@Composable
fun GardenSearchResultRow(result: GardenSearchResult) {
    val semantic = LocalDachaMateColors.current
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
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.18f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    category,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Text(
                result.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            if (result.detail.isNotBlank()) {
                Text(
                    result.detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
