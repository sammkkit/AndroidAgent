package com.samkit.agent.presentation.chat

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import kotlinx.coroutines.launch

// ── Palette ──────────────────────────────────────────────────────────────────
private val BgDeep        = Color(0xFF0A0A0A)
private val BgSurface     = Color(0xFF141414)
private val BgInputBar    = Color(0xFF1C1C1C)
private val BgUserBubble  = Color(0xFF2A2A2A)
private val AccentGreen   = Color(0xFF10A37F)   // ChatGPT brand green
private val AccentGreenDim = Color(0xFF0D8A6B)
private val TextPrimary   = Color(0xFFF0F0F0)
private val TextSecondary = Color(0xFF8A8A8A)
private val DividerColor  = Color(0xFF252525)
private val SendActive    = Color(0xFF10A37F)
private val SendInactive  = Color(0xFF2C2C2C)

@Composable
fun ChatScreen(viewModel: ChatViewModel) {

    val messages  by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState() // add this StateFlow if missing
    var input     by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }

    val listState   = rememberLazyListState()
    val scope       = rememberCoroutineScope()
    val canSend     = input.isNotBlank()

    // Auto-scroll to latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(0)
    }

    // Also scroll when typing indicator appears (keyboard just opened + response incoming)
    LaunchedEffect(isLoading) {
        if (isLoading) listState.animateScrollToItem(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()   // top inset only
                .imePadding()          // shrinks layout when keyboard appears
        ) {

            // ── Top Bar ──────────────────────────────────────────────────────
            ChatTopBar()

            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            // ── Message List ─────────────────────────────────────────────────
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                reverseLayout = true,
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                // Typing indicator
                if (isLoading) {
                    item { TypingIndicator() }
                }

                items(
                    items    = messages.reversed(),
                    key      = { it.id }
                ) { message ->
                    AnimatedVisibility(
                        visible = true,
                        enter   = slideInVertically(initialOffsetY = { it / 2 }) +
                                fadeIn(tween(300))
                    ) {
                        ChatBubble(message)
                    }
                }
            }

            // ── Input Area ───────────────────────────────────────────────────
            ChatInputBar(
                input       = input,
                isFocused   = isFocused,
                canSend     = canSend,
                onValueChange = { input = it },
                onFocusChange = { isFocused = it },
                onSend      = {
                    if (canSend) {
                        viewModel.sendMessage(input.trim())
                        input = ""
                    }
                }
            )
        }
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────────
@Composable
private fun ChatTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Model avatar / icon
            Box(
                modifier = Modifier
                    .size(32.dp)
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
                    modifier           = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text       = "Assistant",
                    style      = TextStyle(
                        color      = TextPrimary,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.1.sp
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(AccentGreen)
                    )
                    Text(
                        text  = "Online",
                        style = TextStyle(
                            color    = AccentGreen,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

// ── Input Bar ─────────────────────────────────────────────────────────────────
@Composable
private fun ChatInputBar(
    input         : String,
    isFocused     : Boolean,
    canSend       : Boolean,
    onValueChange : (String) -> Unit,
    onFocusChange : (Boolean) -> Unit,
    onSend        : () -> Unit
) {
    val borderAlpha by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = tween(200),
        label = "borderAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgDeep)
            .navigationBarsPadding()   // clears the nav bar at the bottom
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isFocused) 8.dp else 2.dp,
                    shape     = RoundedCornerShape(20.dp),
                    ambientColor  = AccentGreen.copy(alpha = 0.15f * borderAlpha),
                    spotColor     = AccentGreen.copy(alpha = 0.15f * borderAlpha)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(BgInputBar)
        ) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Text field
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp)
                ) {
                    if (input.isEmpty()) {
                        Text(
                            text  = "Message Assistant…",
                            style = TextStyle(
                                color    = TextSecondary,
                                fontSize = 15.sp
                            )
                        )
                    }
                    BasicTextField(
                        value         = input,
                        onValueChange = onValueChange,
                        textStyle     = TextStyle(
                            color    = TextPrimary,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        ),
                        cursorBrush   = SolidColor(AccentGreen),
                        modifier      = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { onFocusChange(it.isFocused) },
                        maxLines = 6
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Send button
                val sendBg by animateColorAsState(
                    targetValue   = if (canSend) SendActive else SendInactive,
                    animationSpec = tween(200),
                    label         = "sendBg"
                )
                val sendScale by animateFloatAsState(
                    targetValue   = if (canSend) 1f else 0.88f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label         = "sendScale"
                )

                IconButton(
                    onClick  = onSend,
                    enabled  = canSend,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(sendBg)
                ) {
                    Icon(
                        imageVector        = Icons.Filled.ArrowUpward,
                        contentDescription = "Send",
                        tint               = if (canSend) Color.White else TextSecondary,
                        modifier           = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Disclaimer
        Text(
            text     = "AI can make mistakes. Verify important information.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            style    = TextStyle(
                color    = TextSecondary.copy(alpha = 0.5f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal
            ),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ── Typing Indicator ──────────────────────────────────────────────────────────
@Composable
fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Small AI avatar
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(AccentGreen, Color(0xFF0D6EFD)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint               = Color.White,
                modifier           = Modifier.size(14.dp)
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(BgSurface)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                val offsetY by infiniteTransition.animateFloat(
                    initialValue   = 0f,
                    targetValue    = -5f,
                    animationSpec  = infiniteRepeatable(
                        animation  = tween(500, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                        initialStartOffset = StartOffset(index * 150)
                    ),
                    label = "dot$index"
                )
                Box(
                    modifier = Modifier
                        .offset(y = offsetY.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(TextSecondary)
                )
            }
        }
    }
}