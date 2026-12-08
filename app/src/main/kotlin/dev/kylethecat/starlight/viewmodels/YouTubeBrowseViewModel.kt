/**
 * Starlight Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package dev.kylethecat.starlight.viewmodels

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kylethecat.starlight.innertube.YouTube
import dev.kylethecat.starlight.innertube.models.filterYoutubeShorts
import dev.kylethecat.starlight.innertube.pages.BrowseResult
import dev.kylethecat.starlight.constants.HideExplicitKey
import dev.kylethecat.starlight.constants.HideVideoSongsKey
import dev.kylethecat.starlight.constants.HideYoutubeShortsKey
import dev.kylethecat.starlight.utils.dataStore
import dev.kylethecat.starlight.utils.get
import dev.kylethecat.starlight.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class YouTubeBrowseViewModel
@Inject
constructor(
    @ApplicationContext val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val browseId = savedStateHandle.get<String>("browseId")!!
    private val params = savedStateHandle.get<String>("params")

    val result = MutableStateFlow<BrowseResult?>(null)

    init {
        viewModelScope.launch {
            val hideExplicit = context.dataStore.get(HideExplicitKey, false)
            val hideVideoSongs = context.dataStore.get(HideVideoSongsKey, false)
            val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, false)
            YouTube
                .browse(browseId, params)
                .onSuccess {
                    result.value = it
                        .filterExplicit(hideExplicit)
                        .filterVideoSongs(hideVideoSongs)
                        .filterYoutubeShorts(hideYoutubeShorts)
                }.onFailure {
                    reportException(it)
                }
        }
    }
}
