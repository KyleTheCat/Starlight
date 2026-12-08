package dev.kylethecat.starlight.innertube.pages

import dev.kylethecat.starlight.innertube.models.YTItem

data class LibraryContinuationPage(
    val items: List<YTItem>,
    val continuation: String?,
)
