package dev.kylethecat.starlight.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import dev.kylethecat.starlight.LocalPlayerConnection
import dev.kylethecat.starlight.R
import dev.kylethecat.starlight.constants.SwipeHintShownKey
import dev.kylethecat.starlight.ui.utils.LocalUndoController
import dev.kylethecat.starlight.utils.dataStore
import dev.kylethecat.starlight.utils.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val ArmDistance = 88.dp
private val LikeDistance = 176.dp

private enum class SwipeZone { None, PlayNext, Queue, Like }

/** Lets only one card per process play the first-run nudge. */
private object SwipeHintGate {
    private var claimed = false

    fun claim(): Boolean {
        if (claimed) return false
        claimed = true
        return true
    }
}

/**
 * A song card with swipe actions:
 * right = play next, further right = like, left = add to queue.
 * The action fires on release once the card passes its threshold. Every action has a haptic
 * tick and an Undo snackbar. The first card shown after install nudges once to hint at it.
 */
@Composable
fun SwipeToSongBox(
    modifier: Modifier = Modifier,
    mediaItem: MediaItem,
    isLiked: Boolean = false,
    onLike: (suspend () -> Unit)? = null,
    onUndoLike: (suspend () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val undo = LocalUndoController.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val armPx = with(density) { ArmDistance.toPx() }
    val likePx = with(density) { LikeDistance.toPx() }
    val maxRight = if (onLike != null) likePx + armPx * 0.25f else armPx * 1.5f
    val maxLeft = armPx * 1.5f
    val offset = remember { mutableFloatStateOf(0f) }

    fun zoneFor(x: Float): SwipeZone =
        when {
            x >= likePx && onLike != null -> SwipeZone.Like
            x >= armPx -> SwipeZone.PlayNext
            x <= -armPx -> SwipeZone.Queue
            else -> SwipeZone.None
        }

    val zone = zoneFor(offset.floatValue)

    // A soft tick each time the card crosses into a new action
    LaunchedEffect(zone) {
        if (zone != SwipeZone.None) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // First-run hint: one card slides open briefly to show the actions behind it
    LaunchedEffect(Unit) {
        if (SwipeHintGate.claim() && !context.dataStore.get(SwipeHintShownKey, false)) {
            delay(600)
            animate(0f, armPx * 0.6f, animationSpec = tween(350)) { value, _ -> offset.floatValue = value }
            delay(700)
            animate(offset.floatValue, 0f, animationSpec = tween(300)) { value, _ -> offset.floatValue = value }
            context.dataStore.edit { it[SwipeHintShownKey] = true }
        }
    }

    fun queueAction(
        afterCurrent: Boolean,
        messageRes: Int,
    ) {
        val player = playerConnection?.player
        val startsFresh = player == null || player.mediaItemCount == 0 || player.playbackState == Player.STATE_IDLE
        if (afterCurrent) playerConnection?.playNext(listOf(mediaItem)) else playerConnection?.addToQueue(listOf(mediaItem))
        undo.show(
            message = context.getString(messageRes),
            // Nothing to take back when the song simply started playing
            undoLabel = if (startsFresh) null else context.getString(R.string.undo),
        ) {
            player?.let { removeQueuedCopy(it, mediaItem.mediaId, afterCurrent) }
        }
    }

    fun like() {
        val action = onLike ?: return
        undo.scope.launch(Dispatchers.IO) { action() }
        undo.show(
            message = context.getString(if (isLiked) R.string.swiped_unliked else R.string.swiped_liked),
            undoLabel = context.getString(R.string.undo),
        ) {
            onUndoLike?.let { revert -> undo.scope.launch(Dispatchers.IO) { revert() } }
        }
    }

    val dragState =
        rememberDraggableState { delta ->
            offset.floatValue = (offset.floatValue + delta).coerceIn(-maxLeft, maxRight)
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = dragState,
                    onDragStopped = {
                        val committed = zoneFor(offset.floatValue)
                        if (committed != SwipeZone.None) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        when (committed) {
                            SwipeZone.PlayNext -> queueAction(afterCurrent = true, messageRes = R.string.swiped_play_next)
                            SwipeZone.Queue -> queueAction(afterCurrent = false, messageRes = R.string.swiped_add_to_queue)
                            SwipeZone.Like -> like()
                            SwipeZone.None -> Unit
                        }
                        scope.launch {
                            animate(offset.floatValue, 0f, animationSpec = tween(250)) { value, _ -> offset.floatValue = value }
                        }
                    },
                ),
    ) {
        val x = offset.floatValue
        if (x != 0f) {
            val armed = zone != SwipeZone.None
            val iconRes =
                when {
                    zone == SwipeZone.Like -> R.drawable.favorite
                    x > 0f -> R.drawable.playlist_play
                    else -> R.drawable.queue_music
                }
            val labelRes =
                when {
                    zone == SwipeZone.Like -> if (isLiked) R.string.swipe_unlike else R.string.like
                    x > 0f -> R.string.play_next
                    else -> R.string.add_to_queue
                }
            val background by animateColorAsState(
                if (armed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                label = "swipeBackground",
            )
            val foreground = if (armed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            Row(
                modifier =
                    Modifier
                        .matchParentSize()
                        .clip(MaterialTheme.shapes.medium)
                        .background(background)
                        .padding(horizontal = 20.dp),
                horizontalArrangement = if (x > 0f) Arrangement.Start else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painter = painterResource(iconRes), contentDescription = null, tint = foreground, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(labelRes), style = MaterialTheme.typography.labelLarge, color = foreground)
            }
        }

        Box(
            modifier =
                Modifier
                    .offset { IntOffset(offset.floatValue.roundToInt(), 0) }
                    .fillMaxWidth()
                    .graphicsLayer {
                        val pull = (abs(offset.floatValue) / armPx).coerceIn(0f, 1f)
                        scaleX = 1f - 0.02f * pull
                        scaleY = scaleX
                    }.background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium),
            content = content,
        )
    }
}

/** Removes the copy of a song that a swipe just queued; "play next" is the first match after the current song. */
private fun removeQueuedCopy(
    player: Player,
    mediaId: String,
    afterCurrent: Boolean,
) {
    val indices = (player.currentMediaItemIndex + 1) until player.mediaItemCount
    val matches = indices.filter { player.getMediaItemAt(it).mediaId == mediaId }
    val index = if (afterCurrent) matches.firstOrNull() else matches.lastOrNull()
    if (index != null) player.removeMediaItem(index)
}
