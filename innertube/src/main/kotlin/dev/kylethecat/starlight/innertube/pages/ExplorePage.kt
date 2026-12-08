package dev.kylethecat.starlight.innertube.pages

import dev.kylethecat.starlight.innertube.models.AlbumItem

data class ExplorePage(
    val newReleaseAlbums: List<AlbumItem>,
    val moodAndGenres: List<MoodAndGenres.Item>,
)
