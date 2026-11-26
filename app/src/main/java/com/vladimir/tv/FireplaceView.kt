package com.vladimir.tv

import android.content.Context
import android.graphics.Color
import android.view.KeyEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

/** Full-screen silent loop of a real wood fire, bundled with the app. */
internal class FireplaceView(context: Context) : FrameLayout(context) {
    private val player: ExoPlayer = ExoPlayer.Builder(context).build()

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        setBackgroundColor(Color.BLACK)
        val video = PlayerView(context).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            this.player = this@FireplaceView.player
            setOnClickListener { (context as? MainActivity)?.onBackPressed() }
        }
        addView(video, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        val caption = TextView(context).apply {
            text = "КАМИН  ·  Нажми Назад, чтобы выйти\nВидео: Larvis · Wikimedia Commons · CC BY-SA 4.0"
            setTextColor(0xDDFFFFFF.toInt())
            textSize = 15f
            setPadding(22, 12, 22, 12)
            setBackgroundColor(0x66000000)
            gravity = android.view.Gravity.CENTER
        }
        addView(caption, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
            android.view.Gravity.BOTTOM or android.view.Gravity.CENTER_HORIZONTAL).apply { bottomMargin = 24 })
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.volume = 0f
        val fireUri = RawResourceDataSource.buildRawResourceUri(R.raw.fireplace)
        player.setMediaItem(MediaItem.fromUri(fireUri))
        player.prepare()
        player.playWhenReady = true
        setOnClickListener { (context as? MainActivity)?.onBackPressed() }
    }

    fun play() { player.play() }
    fun pause() { player.pause() }
    fun release() { player.release() }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE) {
            (context as? MainActivity)?.onBackPressed()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
