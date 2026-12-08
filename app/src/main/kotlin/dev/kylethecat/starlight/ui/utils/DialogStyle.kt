package dev.kylethecat.starlight.ui.utils

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The thin gray outline that keeps a black dialog readable on a black screen. */
@Composable
fun Modifier.dialogBorder(): Modifier = border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge)
