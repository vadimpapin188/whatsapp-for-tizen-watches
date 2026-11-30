package com.vadimpapin.whatsappcompanion

import android.app.Activity
import android.content.Intent
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var address: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
        }
        layout.addView(TextView(this).apply { text = "WhatsApp Companion"; textSize = 24f })
        status = TextView(this).apply { textSize = 16f; setPadding(0, 24, 0, 12) }
        address = TextView(this).apply { textSize = 16f; setPadding(0, 8, 0, 20) }
        layout.addView(status)
        layout.addView(address)
        layout.addView(Button(this).apply {
            text = "Enable notification access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "Refresh status"
            setOnClickListener { refreshInfo() }
        })
        setContentView(layout)
        refreshInfo()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshInfo()
    }

    private fun refreshInfo() {
        val enabled = NotificationBridgeService.isNotificationAccessEnabled(this)
        status.text = if (enabled) "Notification access: enabled." else
            "Notification access: not enabled. Tap the button and allow WhatsApp Companion."
        val ip = findWifiIpv4()
        address.text = if (ip != null) "Phone Wi-Fi address: $ip\nWatch endpoint: http://$ip:8765/notifications"
        else "Phone Wi-Fi address unavailable. Connect the phone to Wi-Fi."
    }

    @Suppress("DEPRECATION")
    private fun findWifiIpv4(): String? {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return null
        val caps = cm.getNetworkCapabilities(network) ?: return null
        if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return null
        val props: LinkProperties = cm.getLinkProperties(network) ?: return null
        return props.linkAddresses.firstNotNullOfOrNull { link ->
            val addr = link.address
            if (addr is java.net.Inet4Address && !addr.isLoopbackAddress) addr.hostAddress else null
        }
    }
}
