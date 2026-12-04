package dev.tyfino.foundation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Draws the same focus outline on cards and filters without changing their bounds. */
@Composable
internal fun contentFocusBorder(
    focused: Boolean,
    restingColor: Color = MaterialTheme.colorScheme.outlineVariant,
    focusedColor: Color = MaterialTheme.colorScheme.onSurface,
): BorderStroke = if (focused) BorderStroke(3.dp, focusedColor) else BorderStroke(1.dp, restingColor)
