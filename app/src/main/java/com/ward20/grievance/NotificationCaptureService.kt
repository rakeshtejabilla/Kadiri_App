package com.ward20.grievance

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class NotificationCaptureService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val lastNotificationMap = mutableMapOf<String, Long>()
    private val DUPLICATE_WINDOW_MS = 5000L // 5 seconds
    private val API_KEY = "YOUR_SECURE_API_KEY" // Replace with your key if needed

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val packageName = sbn.packageName
        
        // 1. Ignore own app
        if (packageName == applicationContext.packageName) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        // 2. Prevent empty data
        if (title.isEmpty() && text.isEmpty()) return

        // 3. Ignore duplicates
        val uniqueId = "$packageName|$title|$text"
        val currentTime = System.currentTimeMillis()
        if (lastNotificationMap.containsKey(uniqueId)) {
            if (currentTime - lastNotificationMap[uniqueId]!! < DUPLICATE_WINDOW_MS) return
        }
        lastNotificationMap[uniqueId] = currentTime

        // 4. Prepare Data
        val data = NotificationData(
            device_id = NotificationUtils.getDeviceId(applicationContext),
            package_name = packageName,
            app_name = NotificationUtils.getAppNameFromPackage(applicationContext, packageName),
            title = title,
            message = text,
            time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        )

        // 5. Send to Server
        sendNotificationToServer(data)
    }

    private fun sendNotificationToServer(data: NotificationData) {
        serviceScope.launch {
            try {
                // Get server URL from preferences
                val prefs = getSharedPreferences("ward20_prefs", Context.MODE_PRIVATE)
                val serverUrl = prefs.getString("server_url", "http://10.0.2.2:5050") ?: "http://10.0.2.2:5050"
                
                val api = ApiService.create(serverUrl)
                val response = api.sendCapturedNotification(API_KEY, data)
                
                if (!response.isSuccessful) {
                    Log.e("NotificationCapture", "Failed: ${response.code()}")
                } else {
                    Log.d("NotificationCapture", "Notification sent successfully")
                }
            } catch (e: Exception) {
                Log.e("NotificationCapture", "Error: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
