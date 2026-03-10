package com.samkit.agent

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.samkit.agent.core.agent.AgentController
import com.samkit.agent.data.llm.GeminiService
import com.samkit.agent.data.tools.AlarmTool
import com.samkit.agent.data.tools.TimerTool
import com.samkit.agent.domain.Tool
import com.samkit.agent.domain.ToolRegistry
import com.samkit.agent.presentation.chat.ChatScreen
import com.samkit.agent.presentation.chat.ChatViewModel
import com.samkit.agent.ui.theme.AgentTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ChatViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        requestNotificationPermission()

        createAlarmChannel(this)

        // --- Agent setup ---
        val geminiService = GeminiService()

        val tools = listOf<Tool>(
            AlarmTool(this),
            TimerTool(this)
        )

        val toolRegistry = ToolRegistry(tools)

        val agentController = AgentController(
            geminiService = geminiService,
            toolRegistry = toolRegistry
        )

        viewModel = ChatViewModel(agentController)

        setContent {
            AgentTheme {
                ChatScreen(viewModel)
            }
        }
    }

    /**
     * Request notification permission for Android 13+
     */
    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }
    }
}

/**
 * Create notification channel for alarms
 */
fun createAlarmChannel(context: Context) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

        val channel = NotificationChannel(
            "alarm_channel",
            "Alarm Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Channel used for alarm alerts"
        }

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        manager.createNotificationChannel(channel)
    }
}