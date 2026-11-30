package com.lucas.vcam

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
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
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(0xFF10151D.toInt())
        }
        val title = TextView(this).apply {
            text = "VCam"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Reprodutor e pré-visualizador de vídeo"
            textSize = 14f
            setTextColor(0xFFB8C4D4.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Nenhum vídeo selecionado"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 18)
        }
        video = VideoView(this).apply {
            setBackgroundColor(0xFF000000.toInt())
            setOnPreparedListener { player ->
                player.isLooping = true
                status.text = "Vídeo carregado • reprodução em loop"
            }
            setOnErrorListener { _, _, _ ->
                status.text = "Não foi possível reproduzir este vídeo"
                true
            }
        }
        root.addView(title, match(ViewGroup.LayoutParams.MATCH_PARENT, 56))
        root.addView(subtitle, match(ViewGroup.LayoutParams.MATCH_PARENT, 36))
        root.addView(video, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply {
            topMargin = 20; bottomMargin = 12
        })
        root.addView(status, match(ViewGroup.LayoutParams.MATCH_PARENT, 54))
        val choose = Button(this).apply {
            text = "Escolher vídeo"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "video/*"
                }
                startActivityForResult(intent, pickVideo)
            }
        }
        val play = Button(this).apply {
            text = "Reproduzir / continuar"
            setOnClickListener { if (video.tag != null) video.start() else status.text = "Escolha um vídeo primeiro" }
        }
        val pause = Button(this).apply {
            text = "Pausar"
            setOnClickListener { video.pause() }
        }
        root.addView(choose, match(ViewGroup.LayoutParams.MATCH_PARENT, 54))
        root.addView(play, match(ViewGroup.LayoutParams.MATCH_PARENT, 54))
        root.addView(pause, match(ViewGroup.LayoutParams.MATCH_PARENT, 54))
        setContentView(root)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickVideo && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            video.tag = uri
            video.setVideoURI(uri)
            video.setOnPreparedListener { player ->
                player.isLooping = true
                video.start()
                status.text = "Vídeo selecionado • reprodução em loop"
            }
        }
    }

    private fun match(width: Int, height: Int) = LinearLayout.LayoutParams(width, height)
}
