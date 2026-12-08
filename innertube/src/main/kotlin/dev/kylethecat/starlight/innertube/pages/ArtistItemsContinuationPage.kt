package dev.kylethecat.starlight.innertube.pages

import dev.kylethecat.starlight.innertube.models.YTItem

data class ArtistItemsContinuationPage(
    val items: List<YTItem>,
    val continuation: String?,
)
