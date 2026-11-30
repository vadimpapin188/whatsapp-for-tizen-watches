package com.vadimpapin.whatsappcompanion

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

class NotificationBridgeService : NotificationListenerService() {
    private var server: PreviewServer? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        if (server == null) {
            val candidate = PreviewServer()
            try {
                candidate.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
                server = candidate
            } catch (_: Exception) {
                candidate.stop()
            }
        }
    }

    override fun onListenerDisconnected() {
        server?.stop()
        server = null
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.whatsapp" && sbn.packageName != "com.whatsapp.w4b") return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.take(120) ?: "WhatsApp"
        val body = (extras.getCharSequence("android.text") ?: extras.getCharSequence("android.bigText"))
            ?.toString()?.take(600) ?: return
        previews.removeAll { it.key == sbn.key }
        previews.add(0, Preview(sbn.key, title, body, sbn.postTime))
        while (previews.size > 20) previews.removeAt(previews.lastIndex)
    }

    private inner class PreviewServer : NanoHTTPD(8765) {
        override fun serve(session: IHTTPSession): Response {
            if (session.uri != "/notifications" && session.uri != "/") {
                return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not found")
            }
            val result = JSONArray()
            previews.forEach { item ->
                result.put(JSONObject().apply {
                    put("title", item.title)
                    put("text", item.text)
                    put("time", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.time)))
                })
            }
            val response = newFixedLengthResponse(Response.Status.OK, "application/json; charset=utf-8", result.toString())
            response.addHeader("Access-Control-Allow-Origin", "*")
            response.addHeader("Cache-Control", "no-store")
            return response
        }
    }

    private data class Preview(val key: String, val title: String, val text: String, val time: Long)

    companion object {
        private val previews = CopyOnWriteArrayList<Preview>()
        fun isNotificationAccessEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
            val component = ComponentName(context, NotificationBridgeService::class.java).flattenToString()
            return enabled.split(':').any { it.equals(component, ignoreCase = true) }
        }
    }
}
