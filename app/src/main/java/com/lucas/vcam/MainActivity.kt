package com.lucas.vcam

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.VideoView

/**
 * VCam media preview MVP.
 * This app previews user-selected media locally; it does not intercept or replace
 * another app's camera feed.
 */
class MainActivity : Activity() {
    private lateinit var video: VideoView
    private lateinit var status: TextView
    private val pickVideo = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = 0xFF10151D.toInt()
        window.navigationBarColor = 0xFF10151D.toInt()

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(0xFF10151D.toInt())
        }

        val title = TextView(this).apply {
            text = "VCam"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Pré-visualizador de vídeo"
            textSize = 14f
            setTextColor(0xFFB8C4D4.toInt())
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Selecione um vídeo da galeria para começar."
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }

        video = VideoView(this).apply {
            setBackgroundColor(0xFF202733.toInt())
            setOnErrorListener { _, _, _ ->
                status.text = "Não foi possível reproduzir este vídeo. Tente outro arquivo."
                true
            }
        }

        val choose = Button(this).apply {
            text = "ESCOLHER VÍDEO"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "video/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, pickVideo)
            }
        }
        val play = Button(this).apply {
            text = "REPRODUZIR / CONTINUAR"
            setOnClickListener {
                if (video.tag != null) video.start()
                else status.text = "Primeiro toque em ESCOLHER VÍDEO."
            }
        }
        val pause = Button(this).apply {
            text = "PAUSAR"
            setOnClickListener {
                if (video.tag != null) video.pause()
            }
        }

        content.addView(title, match(ViewGroup.LayoutParams.MATCH_PARENT, 44))
        content.addView(subtitle, match(ViewGroup.LayoutParams.MATCH_PARENT, 30))
        content.addView(video, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(220)
        ).apply { topMargin = dp(12) })
        content.addView(status, match(ViewGroup.LayoutParams.MATCH_PARENT, dp(64)))
        content.addView(choose, match(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)))
        content.addView(play, match(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)))
        content.addView(pause, match(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0xFF10151D.toInt())
            addView(content)
        }
        setContentView(scroll)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickVideo && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // The provider may grant a temporary read permission only.
            }
            video.tag = uri
            video.setVideoURI(uri)
            video.setOnPreparedListener { player ->
                player.isLooping = true
                video.start()
                status.text = "Vídeo carregado • reprodução em loop"
            }
            status.text = "Carregando vídeo..."
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun match(width: Int, height: Int) = LinearLayout.LayoutParams(width, height)
}
