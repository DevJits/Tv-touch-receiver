package com.example.tvtouch

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import org.java_websocket.server.WebSocketServer
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.WebSocket
import java.net.InetSocketAddress
import org.json.JSONObject

class TVTouchService : AccessibilityService() {

    private var server: WebSocketServer? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        startWebSocketServer()
        Toast.makeText(this, "TV Touch Service Connected", Toast.LENGTH_SHORT).show()
    }

    private fun startWebSocketServer() {
        server = object : WebSocketServer(InetSocketAddress(8080)) {
            override fun onOpen(conn: WebSocket?, handshake: ClientHandshake?) {}
            override fun onClose(conn: WebSocket?, code: Int, reason: String?, remote: Boolean) {}
            
            override fun onMessage(conn: WebSocket?, message: String?) {
                try {
                    val json = JSONObject(message ?: "")
                    val xRatio = json.getDouble("x").toFloat()
                    val yRatio = json.getDouble("y").toFloat()
                    
                    val displayMetrics = resources.displayMetrics
                    val screenX = xRatio * displayMetrics.widthPixels
                    val screenY = yRatio * displayMetrics.heightPixels

                    simulateClick(screenX, screenY)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onError(conn: WebSocket?, ex: Exception?) {}
            override fun onStart() {}
        }
        server?.start()
    }

    private fun simulateClick(x: Float, y: Float) {
        val path = Path()
        path.moveTo(x, y)
        
        val gestureBuilder = GestureDescription.Builder()
        gestureBuilder.addStroke(GestureDescription.StrokeDescription(path, 0, 50))
        
        dispatchGesture(gestureBuilder.build(), null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        server?.stop()
    }
}
