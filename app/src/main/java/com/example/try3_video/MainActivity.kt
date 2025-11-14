package com.example.try3_video

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.try3_video.ui.theme.Try3videoTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*

class MainActivity : ComponentActivity() {

    private lateinit var client: OkHttpClient
    private var webSocket: WebSocket? = null
    private val serverUrl = "wss://example.com" // предположим, WebSocket сервер

    private val TAG = "VoiceCallApp"

    private val audioPermissions = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.MODIFY_AUDIO_SETTINGS
    )

    private val requestAudioPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions.all { it.value }) {
                Log.d(TAG, "Audio permissions granted")
            } else {
                Log.d(TAG, "Audio permissions denied")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        client = OkHttpClient()

        // Запрос разрешений для аудио
        if (!hasAudioPermissions()) {
            requestAudioPermissions.launch(audioPermissions)
        }

        setContent {
            Try3videoTheme {
                var connected by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(onClick = {
                        if (!connected) {
                            connectToServer()
                        } else {
                            disconnectFromServer()
                        }
                        connected = !connected
                    }) {
                        Text(text = if (connected) "Отключиться" else "Подключиться")
                    }
                }
            }
        }
    }

    private fun hasAudioPermissions(): Boolean {
        return audioPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun connectToServer() {
        val request = Request.Builder().url(serverUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket Connected")
                // Можно запустить аудио-поток сюда (запись и отправка звука)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Received message: $text")
                // Обработка текстовых сообщений от сервера
            }

            override fun onMessage(webSocket: WebSocket, bytes: okio.ByteString) {
                Log.d(TAG, "Received bytes: ${bytes.size}")
                // Обработка аудио данных от сервера
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket Closing: $reason")
                webSocket.close(1000, null)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}")
            }
        })
    }

    private fun disconnectFromServer() {
        webSocket?.close(1000, "User disconnected")
        webSocket = null
    }

    override fun onDestroy() {
        super.onDestroy()
        disconnectFromServer()
        client.dispatcher.executorService.shutdown()
    }
}
