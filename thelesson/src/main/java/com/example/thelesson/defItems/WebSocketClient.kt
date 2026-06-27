package com.example.thelesson.defItems

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.CopyOnWriteArrayList

class WebSocketClient(url: String) {

    private val client = OkHttpClient()
    private val request = Request.Builder().url(url).build()
    private val webSocket = client.newWebSocket(request, WebSocketListenerImpl())
    private val messageListeners = CopyOnWriteArrayList<(String) -> Unit>()

    private inner class WebSocketListenerImpl : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            Log.d("WebSocket", "Connected")
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            Log.d("WebSocket", "Message received: $text")
            // Notify all listeners
            for (listener in messageListeners) {
                listener(text)
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            Log.e("WebSocket", "Error: ${t.message}")
        }
    }

    fun sendMessage(message: String) {
        webSocket.send(message)
    }

    fun close() {
        webSocket.close(1000, "Goodbye")
    }

    fun setOnMessageReceivedListener(listener: (String) -> Unit) {
        messageListeners.add(listener)
    }
}