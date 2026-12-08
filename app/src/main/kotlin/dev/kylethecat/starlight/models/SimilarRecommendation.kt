/**
 * Starlight Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package dev.kylethecat.starlight.models

import dev.kylethecat.starlight.innertube.models.YTItem
import dev.kylethecat.starlight.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
)
