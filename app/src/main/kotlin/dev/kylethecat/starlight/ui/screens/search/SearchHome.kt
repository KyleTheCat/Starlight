package dev.kylethecat.starlight.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.kylethecat.starlight.LocalDatabase
import dev.kylethecat.starlight.LocalPlayerAwareWindowInsets
import dev.kylethecat.starlight.LocalPlayerConnection
import dev.kylethecat.starlight.R
import dev.kylethecat.starlight.extensions.toMediaItem
import dev.kylethecat.starlight.playback.queues.ListQueue
import dev.kylethecat.starlight.ui.component.AlbumGridItem
import dev.kylethecat.starlight.ui.component.ArtistGridItem
import dev.kylethecat.starlight.ui.component.LocalMenuState
import dev.kylethecat.starlight.ui.component.NavigationTitle
import dev.kylethecat.starlight.ui.component.SnappingLazyRow
import dev.kylethecat.starlight.ui.component.SongListItem
import dev.kylethecat.starlight.ui.menu.SongMenu
import dev.kylethecat.starlight.viewmodels.MoodAndGenresViewModel
import java.time.LocalDateTime
import kotlin.math.abs

private val TileColors =
    listOf(
        Color(0xFF7C8DB5),
        Color(0xFFB38B2F),
        Color(0xFF6E9C6A),
        Color(0xFF8E7BA6),
        Color(0xFFA14D4D),
        Color(0xFFC07A3E),
        Color(0xFF4F8F9E),
        Color(0xFF8A6D5B),
        Color(0xFFB05C8F),
        Color(0xFF5E7F4E),
    )

/** What shows on Search before you type: browse by mood and genre, or your own top music. */
@Composable
fun SearchHome(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(R.drawable.explore_outlined to R.string.search_tab_explore, R.drawable.discover_tune to R.string.search_tab_suggestions)

    Column(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, (icon, label) ->
                val selected = tab == index
                val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).clickable { tab = index }.padding(top = 12.dp),
                ) {
                    Icon(painter = painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(label), style = MaterialTheme.typography.labelLarge, color = color)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier =
                            Modifier
                                .height(3.dp)
                                .fillMaxWidth(0.4f)
                                .clip(CircleShape)
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        when (tab) {
            0 -> ExploreTab(navController)
            else -> SuggestionsTab(navController)
        }
    }
}

@Composable
private fun ExploreTab(
    navController: NavController,
    viewModel: MoodAndGenresViewModel = hiltViewModel(),
) {
    val sections by viewModel.moodAndGenres.collectAsStateWithLifecycle()
    val insets = LocalPlayerAwareWindowInsets.current.asPaddingValues()

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = insets.calculateBottomPadding() + 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        sections?.forEachIndexed { sectionIndex, section ->
            item(key = "mood_title_$sectionIndex", span = { GridItemSpan(maxLineSpan) }) {
                NavigationTitle(title = section.title)
            }
            items(items = section.items, key = { "mood_${sectionIndex}_${it.title}" }) { item ->
                val base = TileColors[abs(item.title.hashCode()) % TileColors.size]
                Box(
                    contentAlignment = Alignment.BottomStart,
                    modifier =
                        Modifier
                            .height(76.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(Brush.linearGradient(listOf(base.copy(alpha = 0.85f), base.copy(alpha = 0.5f))))
                            .clickable {
                                navController.navigate("youtube_browse/${item.endpoint.browseId}?params=${item.endpoint.params}")
                            }.padding(10.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SuggestionsTab(navController: NavController) {
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current
    val menuState = LocalMenuState.current
    val scope = rememberCoroutineScope()
    val since = remember { LocalDateTime.of(2000, 1, 1, 0, 0) }

    val songs by remember { database.mostPlayedSongs(since, limit = 6) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val artists by remember { database.mostPlayedArtists(since, limit = 10) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val albums by remember { database.mostPlayedAlbums(since, limit = 10) }.collectAsStateWithLifecycle(initialValue = emptyList())

    LazyColumn(contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()) {
        if (songs.isEmpty() && artists.isEmpty() && albums.isEmpty()) {
            item(key = "suggestions_empty") {
                Text(
                    text = stringResource(R.string.search_suggestions_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
            }
        }

        if (songs.isNotEmpty()) {
            item(key = "top_songs_title") { NavigationTitle(title = stringResource(R.string.search_top_songs)) }
            items(items = songs, key = { "top_song_${it.id}" }) { song ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SongListItem(
                        song = song,
                        showInLibraryIcon = true,
                        isSwipeable = true,
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    menuState.show {
                                        SongMenu(originalSong = song, onDismiss = menuState::dismiss)
                                    }
                                },
                            ) {
                                Icon(painter = painterResource(R.drawable.more_vert), contentDescription = null)
                            }
                        },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .combinedClickable(
                                    onClick = {
                                        playerConnection?.playQueue(
                                            ListQueue(title = song.title, items = listOf(song.toMediaItem())),
                                        )
                                    },
                                ),
                    )
                }
            }
        }

        if (artists.isNotEmpty()) {
            item(key = "top_artists_title") { NavigationTitle(title = stringResource(R.string.search_top_artists)) }
            item(key = "top_artists_row") {
                SnappingLazyRow(contentPadding = PaddingValues(horizontal = 4.dp)) {
                    items(items = artists, key = { "top_artist_${it.id}" }) { artist ->
                        ArtistGridItem(
                            artist = artist,
                            modifier = Modifier.combinedClickable(onClick = { navController.navigate("artist/${artist.id}") }),
                        )
                    }
                }
            }
        }

        if (albums.isNotEmpty()) {
            item(key = "top_albums_title") { NavigationTitle(title = stringResource(R.string.search_top_albums)) }
            item(key = "top_albums_row") {
                SnappingLazyRow(contentPadding = PaddingValues(horizontal = 4.dp)) {
                    items(items = albums, key = { "top_album_${it.id}" }) { album ->
                        AlbumGridItem(
                            album = album,
                            coroutineScope = scope,
                            modifier = Modifier.combinedClickable(onClick = { navController.navigate("album/${album.id}") }),
                        )
                    }
                }
            }
        }
    }
}
