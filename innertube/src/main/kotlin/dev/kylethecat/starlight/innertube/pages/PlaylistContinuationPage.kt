package dev.kylethecat.starlight.innertube.pages

import dev.kylethecat.starlight.innertube.models.SongItem

data class PlaylistContinuationPage(
    val songs: List<SongItem>,
    val continuation: String?,
)
