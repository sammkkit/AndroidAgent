package com.samkit.agent.presentation.chat

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ChatMessage(
    val id     : String  = UUID.randomUUID().toString(),
    val text   : String,
    val isUser : Boolean,
    val time   : String  = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
)