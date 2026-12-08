package dev.kylethecat.starlight.tile

import android.media.AudioManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.KeyEvent
import dev.kylethecat.starlight.R

/**
 * Quick Settings tile that toggles play/pause.
 *
 * It sends a media key to whichever player is active, so it needs no connection to the
 * music service. If nothing has played recently, the key goes nowhere; the tile then shows
 * itself as off again the next time the panel opens.
 */
class PlayPauseTileService : TileService() {
    override fun onStartListening() {
        refresh()
    }

    override fun onClick() {
        val audio = getSystemService(AudioManager::class.java) ?: return
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))

        // Flip right away; refresh() corrects it on the next open if the key had no effect
        qsTile?.let {
            it.state = if (it.state == Tile.STATE_ACTIVE) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
            it.updateTile()
        }
    }

    private fun refresh() {
        val tile = qsTile ?: return
        val audio = getSystemService(AudioManager::class.java)
        tile.state = if (audio?.isMusicActive == true) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_play_pause)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(R.string.app_name)
        }
        tile.updateTile()
    }
}
