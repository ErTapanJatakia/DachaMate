package com.dachamate.app.ui.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material 3 window width breakpoints computed from actual container constraints
 * so foldables, split-screen, and tablets respond reliably without extra dependencies.
 */
enum class DachaWindowWidthClass {
    Compact,
    Medium,
    Expanded,
    ;

    val isCompact: Boolean get() = this == Compact
    val isMedium: Boolean get() = this == Medium
    val isExpanded: Boolean get() = this == Expanded
    val useNavigationRail: Boolean get() = this != Compact

    val contentMaxWidth: Dp
        get() = when (this) {
            Compact -> 600.dp
            Medium -> 840.dp
            Expanded -> 1200.dp
        }

    val recommendedGridColumns: Int
        get() = when (this) {
            Compact -> 1
            Medium -> 2
            Expanded -> 3
        }

    val horizontalPadding: Dp
        get() = when (this) {
            Compact -> 16.dp
            Medium -> 24.dp
            Expanded -> 32.dp
        }

    companion object {
        val MediumBreakpoint: Dp = 600.dp
        val ExpandedBreakpoint: Dp = 840.dp

        fun fromWidth(maxWidth: Dp): DachaWindowWidthClass = when {
            maxWidth >= ExpandedBreakpoint -> Expanded
            maxWidth >= MediumBreakpoint -> Medium
            else -> Compact
        }
    }
}

@Immutable
data class DachaWindowLayoutInfo(
    val widthClass: DachaWindowWidthClass = DachaWindowWidthClass.Compact,
    val maxWidth: Dp = 412.dp,
    val maxHeight: Dp = 915.dp,
) {
    val isLandscape: Boolean get() = maxWidth > maxHeight
    val isTwoPaneCandidate: Boolean get() = widthClass == DachaWindowWidthClass.Expanded || (widthClass == DachaWindowWidthClass.Medium && isLandscape)
}

val LocalDachaWindowLayout = staticCompositionLocalOf { DachaWindowLayoutInfo() }

@Composable
fun ProvideDachaWindowLayout(
    modifier: Modifier = Modifier.fillMaxSize(),
    content: @Composable (DachaWindowLayoutInfo) -> Unit,
) {
    BoxWithConstraints(modifier = modifier) {
        val layoutInfo = DachaWindowLayoutInfo(
            widthClass = DachaWindowWidthClass.fromWidth(maxWidth),
            maxWidth = maxWidth,
            maxHeight = maxHeight,
        )
        CompositionLocalProvider(LocalDachaWindowLayout provides layoutInfo) {
            content(layoutInfo)
        }
    }
}
