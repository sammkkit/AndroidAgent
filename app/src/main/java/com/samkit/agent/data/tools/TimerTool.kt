package com.samkit.agent.data.tools

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.samkit.agent.core.timer.TimerService
import com.samkit.agent.domain.Tool

class TimerTool(
    private val context: Context
) : Tool{
    override val name: String
        get() = "timer_tool"
    override val description: String
        get() = "Start a timer for a duration. Example: set timer for 10 minutes"

    override suspend fun execute(params: Map<String, String>): String {
        val duration = params["duration"] ?: return "Invalid duration"
        val durationMillis = parseDuration(duration)
        val intent = Intent(context, TimerService::class.java).apply {
            putExtra("duration", durationMillis)
        }
        ContextCompat.startForegroundService(context, intent)
        return "Timer started for $duration"
    }
    private fun parseDuration(text: String): Long {

        val number = text.filter { it.isDigit() }.toLongOrNull() ?: 1

        return when {
            text.contains("minute") -> number * 60 * 1000
            text.contains("second") -> number * 1000
            else -> number * 60 * 1000
        }
    }

}