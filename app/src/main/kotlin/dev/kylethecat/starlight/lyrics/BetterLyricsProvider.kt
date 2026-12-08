/**
 * Starlight Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package dev.kylethecat.starlight.lyrics

import android.content.Context
import dev.kylethecat.starlight.betterlyrics.BetterLyrics
import dev.kylethecat.starlight.constants.EnableBetterLyricsKey
import dev.kylethecat.starlight.utils.dataStore
import dev.kylethecat.starlight.utils.get

object BetterLyricsProvider : LyricsProvider {
    override val name = "BetterLyrics"

    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableBetterLyricsKey] ?: true

    override suspend fun getLyrics(
        context: Context,
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = BetterLyrics.getLyrics(title, artist, duration, album)
}
