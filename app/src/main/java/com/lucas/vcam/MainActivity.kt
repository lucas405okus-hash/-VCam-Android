package com.lucas.vcam

import android.app.Activity
import android.content.Intent
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity(), TextureView.SurfaceTextureListener {
    private lateinit var status: TextView
    private var selectedUri: Uri? = null
    private var player: MediaPlayer? = null
    private var outputSurface: Surface? = null
    private var prepared = false
    private val pickVideo = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF10151D.toInt()
        window.navigationBarColor = 0xFF10151D.toInt()

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(14), dp(16), dp(18))
            setBackgroundColor(0xFF10151D.toInt())
        }
        val title = TextView(this).apply {
            text = "VCam"; textSize = 28f
            setTextColor(0xFFFFFFFF.toInt()); gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Pré-visualizador de vídeo"; textSize = 14f
            setTextColor(0xFFB8C4D4.toInt()); gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Selecione um vídeo da galeria para começar."
            textSize = 14f; setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER; setPadding(dp(8), dp(10), dp(8), dp(10))
        }
        val texture = TextureView(this).apply {
            surfaceTextureListener = this@MainActivity
            setBackgroundColor(0xFF202733.toInt())
        }
        val previewFrame = FrameLayout(this).apply {
            setBackgroundColor(0xFF202733.toInt())
            addView(texture, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ))
        }
        val choose = Button(this).apply {
            text = "ESCOLHER VÍDEO"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE); type = "video/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, pickVideo)
            }
        }
        val play = Button(this).apply {
            text = "REPRODUZIR / CONTINUAR"
            setOnClickListener {
                if (prepared) {
                    try { player?.start(); status.text = "Reproduzindo vídeo em loop" }
                    catch (_: Exception) { status.text = "Selecione o vídeo novamente." }
                } else status.text = "Escolha um vídeo primeiro."
            }
        }
        val pause = Button(this).apply {
            text = "PAUSAR"
            setOnClickListener {
                if (prepared) { player?.pause(); status.text = "Vídeo pausado" }
            }
        }
        content.addView(title, match(-1, dp(42)))
        content.addView(subtitle, match(-1, dp(28)))
        content.addView(previewFrame, match(-1, dp(260)))
        content.addView(status, match(-1, dp(64)))
        content.addView(choose, match(-1, dp(52)))
        content.addView(play, match(-1, dp(52)))
        content.addView(pause, match(-1, dp(52)))
        setContentView(ScrollView(this).apply {
            isFillViewport = true; addView(content); setBackgroundColor(0xFF10151D.toInt())
        })
    }

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        outputSurface = Surface(texture)
        selectedUri?.let { startPlayback(it) }
    }
    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {}
    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) {}
    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        outputSurface?.release(); outputSurface = null
        return true
    }

    private fun startPlayback(uri: Uri) {
        val surface = outputSurface ?: run { status.text = "Preparando pré-visualização..."; return }
        releasePlayer()
        status.text = "Carregando vídeo..."
        try {
            player = MediaPlayer().apply {
                setDataSource(this@MainActivity, uri)
                setSurface(surface)
                isLooping = true
                setOnPreparedListener {
                    prepared = true
                    it.start()
                    status.text = "Vídeo carregado • reprodução em loop"
                }
                setOnErrorListener { _, what, extra ->
                    prepared = false
                    status.text = "Erro ao reproduzir ($what/$extra). Tente um vídeo MP4."
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            releasePlayer()
            status.text = "Não foi possível abrir o vídeo. Tente outro arquivo."
        }
    }

    @Deprecated("Deprecated in Android API; retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickVideo && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: SecurityException) {}
            selectedUri = uri
            if (outputSurface != null) startPlayback(uri)
            else status.text = "Vídeo selecionado. Preparando pré-visualização..."
        }
    }

    private fun releasePlayer() {
        prepared = false
        try { player?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        player = null
    }
    override fun onDestroy() {
        releasePlayer()
        outputSurface?.release(); outputSurface = null
        super.onDestroy()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun match(width: Int, height: Int) = LinearLayout.LayoutParams(width, height)
}
