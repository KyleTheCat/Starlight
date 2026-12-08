package dev.kylethecat.starlight.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.kylethecat.starlight.LocalDatabase
import dev.kylethecat.starlight.LocalPlayerAwareWindowInsets
import dev.kylethecat.starlight.R
import dev.kylethecat.starlight.constants.ArtistSortType
import dev.kylethecat.starlight.constants.InnerTubeCookieKey
import dev.kylethecat.starlight.constants.PlaylistSortType
import dev.kylethecat.starlight.innertube.utils.parseCookieString
import dev.kylethecat.starlight.ui.component.ArtistGridItem
import dev.kylethecat.starlight.ui.component.NavigationTitle
import dev.kylethecat.starlight.ui.component.PlaylistGridItem
import dev.kylethecat.starlight.ui.component.SnappingLazyRow
import dev.kylethecat.starlight.utils.rememberPreference

private class QuickTile(
    val icon: Int,
    val title: Int,
    val subtitle: Int,
    val route: String,
)

/**
 * The Library overview: quick-access cards, then your playlists and artists.
 * The filter chips at the top open the full lists.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryHome(
    navController: NavController,
    filterContent: @Composable () -> Unit,
    onOpenPlaylists: () -> Unit = {},
) {
    val database = LocalDatabase.current
    val (innerTubeCookie) = rememberPreference(InnerTubeCookieKey, "")
    val isLoggedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }

    val playlists by remember { database.playlists(PlaylistSortType.CREATE_DATE, true) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val artists by remember { database.artistsBookmarked(ArtistSortType.CREATE_DATE, true) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val tiles =
        buildList {
            add(QuickTile(R.drawable.favorite, R.string.liked, R.string.library_liked_sub, "auto_playlist/liked"))
            add(QuickTile(R.drawable.offline, R.string.offline, R.string.library_offline_sub, "auto_playlist/downloaded"))
            add(QuickTile(R.drawable.cached, R.string.cached_playlist, R.string.library_cached_sub, "cache_playlist/cached"))
            add(QuickTile(R.drawable.trending_up, R.string.my_top, R.string.library_top_sub, "top_playlist/50"))
            if (isLoggedIn) {
                add(QuickTile(R.drawable.sync, R.string.uploaded_playlist, R.string.library_uploaded_sub, "auto_playlist/uploaded"))
            }
        }

    LazyColumn(contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()) {
        item(key = "filters") { filterContent() }

        item(key = "quick_tiles") {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                tiles.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        pair.forEach { tile ->
                            QuickCard(
                                tile = tile,
                                onClick = { navController.navigate(tile.route) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (playlists.isNotEmpty()) {
            item(key = "playlists_title") {
                NavigationTitle(title = stringResource(R.string.filter_playlists), onClick = onOpenPlaylists)
            }
            item(key = "playlists_row") {
                SnappingLazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)) {
                    items(items = playlists.take(10), key = { "lib_playlist_${it.id}" }) { playlist ->
                        PlaylistGridItem(
                            playlist = playlist,
                            fillMaxWidth = false,
                            modifier =
                                Modifier.combinedClickable(
                                    onClick = { navController.navigate("local_playlist/${playlist.id}") },
                                ),
                        )
                    }
                }
            }
        }

        if (artists.isNotEmpty()) {
            item(key = "artists_title") {
                NavigationTitle(title = stringResource(R.string.filter_artists))
            }
            item(key = "artists_row") {
                SnappingLazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)) {
                    items(items = artists.take(12), key = { "lib_artist_${it.id}" }) { artist ->
                        ArtistGridItem(
                            artist = artist,
                            fillMaxWidth = false,
                            modifier =
                                Modifier.combinedClickable(
                                    onClick = { navController.navigate("artist/${artist.id}") },
                                ),
                        )
                    }
                }
            }
        }

        item(key = "bottom_space") { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickCard(
    tile: QuickTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                Icon(
                    painter = painterResource(tile.icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(tile.title),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(tile.subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
