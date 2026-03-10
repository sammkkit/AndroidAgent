package com.samkit.agent.presentation.chat

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Shared palette (keep in sync with ChatScreen) ─────────────────────────────
private val BgSurface    = Color(0xFF141414)
private val BgUserBubble = Color(0xFF2A2A2A)
private val AccentGreen  = Color(0xFF10A37F)
private val TextPrimary  = Color(0xFFF0F0F0)
private val TextMeta     = Color(0xFF5A5A5A)

@Composable
fun ChatBubble(message: ChatMessage) {

    if (message.isUser) {
        UserBubble(message)
    } else {
        AssistantBubble(message)
    }
}

// ── User bubble: right-aligned pill ───────────────────────────────────────────
@Composable
private fun UserBubble(message: ChatMessage) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment     = Alignment.Bottom
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier            = Modifier.widthIn(max = 280.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart    = 18.dp,
                            topEnd      = 4.dp,
                            bottomStart = 18.dp,
                            bottomEnd   = 18.dp
                        )
                    )
                    .background(BgUserBubble)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text  = message.text,
                    style = TextStyle(
                        color      = TextPrimary,
                        fontSize   = 15.sp,
                        lineHeight = 22.sp
                    )
                )
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text  = message.time,   // e.g. "3:41 PM"
                style = TextStyle(
                    color    = TextMeta,
                    fontSize = 10.sp
                )
            )
        }

        Spacer(Modifier.width(8.dp))

        // User avatar initial
        Box(
            modifier         = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF3A3A3A)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = "U",
                style = TextStyle(
                    color      = TextPrimary,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

// ── Assistant bubble: left-aligned, flat with avatar ─────────────────────────
@Composable
private fun AssistantBubble(message: ChatMessage) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // AI avatar
        Box(
            modifier         = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(AccentGreen, Color(0xFF0D6EFD))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = Icons.Outlined.AutoAwesome,
                contentDescription = "AI",
                tint               = Color.White,
                modifier           = Modifier.size(14.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.Start,
            modifier            = Modifier.widthIn(max = 280.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart    = 4.dp,
                            topEnd      = 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd   = 18.dp
                        )
                    )
                    .background(BgSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text  = message.text,
                    style = TextStyle(
                        color      = TextPrimary,
                        fontSize   = 15.sp,
                        lineHeight = 22.sp
                    )
                )
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text  = message.time,
                style = TextStyle(
                    color    = TextMeta,
                    fontSize = 10.sp
                )
            )
        }
    }
}