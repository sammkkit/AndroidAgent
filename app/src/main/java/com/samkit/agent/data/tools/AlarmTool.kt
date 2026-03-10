package com.samkit.agent.data.tools

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.samkit.agent.core.alarm.AlarmReceiver
import com.samkit.agent.domain.Tool
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.jvm.java
class AlarmTool(
    private val context: Context
) : Tool{
    override val name: String
        get() = "set_alarm"
    override val description: String
        get() = "\"Set an alarm at a specific time. Example: set alarm at 7 AM\""

    override suspend fun execute(params: Map<String, String>): String {
        val time = params["time"] ?: return "Invalid time"
        // TODO: integrate AlarmManager later
        val calendar = parseTime(time) ?: return "Could not understand time"

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "ALARM_ACTION"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
        return "Alarm set for $time"
    }
    private fun parseTime(time: String): Calendar? {

        return try {

            val format = SimpleDateFormat("h:mm a", Locale.getDefault())

            val date = format.parse(time)

            val calendar = Calendar.getInstance()

            calendar.set(Calendar.HOUR_OF_DAY, date!!.hours)
            calendar.set(Calendar.MINUTE, date.minutes)
            calendar.set(Calendar.SECOND, 0)

            if (calendar.before(Calendar.getInstance())) {
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

            calendar

        } catch (e: Exception) {
            null
        }
    }
}
