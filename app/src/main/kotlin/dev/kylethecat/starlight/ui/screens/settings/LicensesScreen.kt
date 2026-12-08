/**
 * Starlight Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package dev.kylethecat.starlight.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.RoundedPolygon
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import dev.kylethecat.starlight.innertube.models.WatchEndpoint
import dev.kylethecat.starlight.BuildConfig
import dev.kylethecat.starlight.LocalPlayerAwareWindowInsets
import dev.kylethecat.starlight.LocalPlayerConnection
import dev.kylethecat.starlight.R
import dev.kylethecat.starlight.playback.PlayerConnection
import dev.kylethecat.starlight.playback.queues.YouTubeQueue
import dev.kylethecat.starlight.ui.component.IconButton
import dev.kylethecat.starlight.ui.component.Material3SettingsGroup
import dev.kylethecat.starlight.ui.component.Material3SettingsItem
import dev.kylethecat.starlight.ui.utils.backToMain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Locale

private data class LicenseEntry(
    val name: String,
    val license: String,
    val url: String,
)

private val basedOn = listOf(
    LicenseEntry("Metrolist", "GPL-3.0", "https://github.com/MetrolistGroup/Metrolist"),
    LicenseEntry("ArchiveTune", "GPL-3.0", "https://github.com/koiverse/ArchiveTune"),
    LicenseEntry("OuterTune", "Credited in source headers", "https://github.com/OuterTune/OuterTune"),
    LicenseEntry("InnerTube-X", "See project repository", "https://github.com/MetrolistGroup/innertubex"),
)

private val libraries = listOf(
    LicenseEntry("AndroidX (Compose, Media3, Room, DataStore, Lifecycle, Palette)", "Apache-2.0", "https://developer.android.com/jetpack/androidx"),
    LicenseEntry("Dagger and Hilt", "Apache-2.0", "https://github.com/google/dagger"),
    LicenseEntry("Guava", "Apache-2.0", "https://github.com/google/guava"),
    LicenseEntry("Kotlin coroutines and serialization", "Apache-2.0", "https://github.com/Kotlin"),
    LicenseEntry("Ktor", "Apache-2.0", "https://github.com/ktorio/ktor"),
    LicenseEntry("Coil", "Apache-2.0", "https://github.com/coil-kt/coil"),
    LicenseEntry("Timber", "Apache-2.0", "https://github.com/JakeWharton/timber"),
    LicenseEntry("Kuromoji", "Apache-2.0", "https://github.com/atilika/kuromoji"),
    LicenseEntry("TinyPinyin", "Apache-2.0", "https://github.com/promeG/TinyPinyin"),
    LicenseEntry("uCrop", "Apache-2.0", "https://github.com/Yalantis/uCrop"),
    LicenseEntry("Compose Shimmer", "Apache-2.0", "https://github.com/valentinilk/compose-shimmer"),
    LicenseEntry("Reorderable", "Apache-2.0", "https://github.com/Calvin-LL/Reorderable"),
    LicenseEntry("Material Kolor", "MIT", "https://github.com/jordond/MaterialKolor"),
)

private val fonts = listOf(
    LicenseEntry("Manrope", "SIL Open Font License 1.1", "https://github.com/sharanda/manrope"),
)

@Composable
fun LicensesScreen(
    navController: NavController,
) {
    val uriHandler = LocalUriHandler.current
    val windowInsets = LocalPlayerAwareWindowInsets.current

    @Composable
    fun group(titleRes: Int, entries: List<LicenseEntry>) {
        Material3SettingsGroup(
            title = stringResource(titleRes),
            items = entries.map { e ->
                Material3SettingsItem(
                    title = { Text(e.name, fontWeight = FontWeight.SemiBold) },
                    description = { Text(e.license) },
                    onClick = { uriHandler.openUri(e.url) }
                )
            }
        )
        Spacer(Modifier.height(24.dp))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(
            Modifier.windowInsetsPadding(
                windowInsets.only(WindowInsetsSides.Top)
            )
        )
        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.licenses_gpl_notice),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(16.dp))

        Material3SettingsGroup(
            items = listOf(
                Material3SettingsItem(
                    icon = painterResource(R.drawable.info),
                    title = { Text(stringResource(R.string.credits_license_name), fontWeight = FontWeight.SemiBold) },
                    description = { Text(stringResource(R.string.licenses_full_text)) },
                    onClick = { uriHandler.openUri("https://www.gnu.org/licenses/gpl-3.0.html") }
                )
            )
        )
        Spacer(Modifier.height(24.dp))

        group(R.string.licenses_section_based_on, basedOn)
        group(R.string.licenses_section_libraries, libraries)
        group(R.string.licenses_section_font, fonts)

        Spacer(Modifier.height(24.dp))
    }

    TopAppBar(
        title = { Text(stringResource(R.string.licenses_title)) },
        navigationIcon = {
            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = stringResource(R.string.cd_back),
                )
            }
        }
    )
}
