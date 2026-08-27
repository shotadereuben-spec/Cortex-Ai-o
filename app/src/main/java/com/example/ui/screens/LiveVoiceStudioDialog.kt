package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ui.theme.*
import com.example.util.GeminiLiveVoiceManager
import com.example.util.LiveVoiceState
import kotlinx.coroutines.delay

@Composable
fun LiveVoiceStudioDialog(
    voiceManager: GeminiLiveVoiceManager,
    onDismiss: () -> Unit,
    onSaveTurnToChat: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val voiceState by voiceManager.voiceState.collectAsState()
    val statusMessage by voiceManager.statusMessage.collectAsState()
    val userTranscript by voiceManager.userTranscript.collectAsState()
    val aiTranscript by voiceManager.aiTranscript.collectAsState()
    val amplitude by voiceManager.audioAmplitude.collectAsState()
    val isMuted by voiceManager.isMicMuted.collectAsState()
    val turns by voiceManager.liveTurns.collectAsState()
    val selectedVoice by voiceManager.selectedVoice.collectAsState()

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            voiceManager.startLiveSession(onSaveTurnToChat)
            voiceManager.startListening()
        }
    }

    LaunchedEffect(Unit) {
        if (hasAudioPermission) {
            voiceManager.startLiveSession(onSaveTurnToChat)
            voiceManager.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Dialog(
        onDismissRequest = {
            voiceManager.endLiveSession()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B12))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(BlueCyan, BluePrimary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = CortexDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Gemini Live Voice",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF0F2537))
                                        .border(1.dp, BlueCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "LIVE API",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BlueCyan
                                    )
                                }
                            }
                            Text(
                                text = "Model: ${voiceManager.liveModelName}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Close / End Call Button
                    IconButton(
                        onClick = {
                            voiceManager.endLiveSession()
                            onDismiss()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F293D))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Live Voice",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Voice Preset Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Voice:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(voiceManager.availableVoices) { voice ->
                            val isSelected = selectedVoice == voice
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) BluePrimary else Color(0xFF141F32))
                                    .border(
                                        1.dp,
                                        if (isSelected) BlueCyan else CortexBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { voiceManager.setVoice(voice) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = voice,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) CortexDark else TextPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Central Visualizer Orb Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.45f),
                    contentAlignment = Alignment.Center
                ) {
                    LiveVoiceVisualizerOrb(
                        voiceState = voiceState,
                        amplitude = amplitude
                    )
                }

                // Status & State Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E1A2E))
                        .border(1.dp, BluePrimary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val dotColor = when (voiceState) {
                            LiveVoiceState.LISTENING -> Color(0xFF10B981) // Green
                            LiveVoiceState.SPEAKING -> BlueCyan
                            LiveVoiceState.THINKING -> Color(0xFFF59E0B) // Amber
                            LiveVoiceState.CONNECTING -> BlueAccent
                            else -> TextSecondary
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = statusMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live Captions / Transcript Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.35f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, CortexBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    val listState = rememberLazyListState()
                    LaunchedEffect(turns.size, userTranscript, aiTranscript) {
                        if (turns.isNotEmpty()) {
                            listState.animateScrollToItem(turns.size - 1)
                        }
                    }

                    if (turns.isEmpty() && userTranscript.isEmpty() && aiTranscript.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = BlueCyan.copy(alpha = 0.5f),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Speak naturally — Gemini Live responds in real time.",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(turns, key = { it.id }) { turn ->
                                val isUser = turn.speaker == "You"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isUser) Color(0xFF1E3A8A) else Color(0xFF1E293B))
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .widthIn(max = 280.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = turn.speaker,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isUser) BlueCyan else BlueAccent
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = turn.text,
                                                fontSize = 12.sp,
                                                color = TextPrimary,
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Voice Prompts for instant conversation
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF132338))
                                .border(1.dp, BlueCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { voiceManager.handleUserSpeechInput("Who created Cortex AI?") }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("🇳🇬 Who created Cortex AI?", fontSize = 11.sp, color = BlueCyan)
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF132338))
                                .border(1.dp, BlueCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { voiceManager.handleUserSpeechInput("Explain Newton's laws of motion with examples") }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("📐 Explain Newton's laws", fontSize = 11.sp, color = TextPrimary)
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF132338))
                                .border(1.dp, BlueCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { voiceManager.handleUserSpeechInput("How do I write a binary search in Kotlin?") }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("💻 Binary search in Kotlin", fontSize = 11.sp, color = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Live Voice Control Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute / Unmute Button
                    IconButton(
                        onClick = { voiceManager.toggleMicMute() },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (isMuted) Color(0xFFEF4444).copy(alpha = 0.2f) else Color(0xFF1E293B))
                            .border(1.dp, if (isMuted) Color(0xFFEF4444) else CortexBorder, CircleShape)
                            .testTag("live_voice_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Toggle Mute",
                            tint = if (isMuted) Color(0xFFEF4444) else BlueCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Push-to-Listen / Trigger Mic
                    IconButton(
                        onClick = { voiceManager.startListening() },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(BlueCyan)
                            .testTag("live_voice_listen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Tap to Speak",
                            tint = CortexDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Interrupt / Give Floor Button
                    IconButton(
                        onClick = { voiceManager.interruptAiSpeech() },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .border(1.dp, BlueAccent.copy(alpha = 0.5f), CircleShape)
                            .testTag("live_voice_interrupt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Interrupt AI",
                            tint = BlueAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // End Session Button
                    IconButton(
                        onClick = {
                            voiceManager.endLiveSession()
                            onDismiss()
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .testTag("live_voice_end_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveVoiceVisualizerOrb(
    voiceState: LiveVoiceState,
    amplitude: Float
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val dynamicScale = (pulseScale + (amplitude * 0.4f)).coerceIn(0.85f, 1.6f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(220.dp)
    ) {
        // Outer glowing ripple ring 1
        Box(
            modifier = Modifier
                .size((180.dp * dynamicScale).coerceAtMost(220.dp))
                .clip(CircleShape)
                .background(
                    when (voiceState) {
                        LiveVoiceState.SPEAKING -> BlueCyan.copy(alpha = 0.15f)
                        LiveVoiceState.LISTENING -> Color(0xFF10B981).copy(alpha = 0.15f)
                        LiveVoiceState.THINKING -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                        else -> BluePrimary.copy(alpha = 0.10f)
                    }
                )
        )

        // Middle ripple ring 2
        Box(
            modifier = Modifier
                .size((130.dp * dynamicScale).coerceAtMost(170.dp))
                .clip(CircleShape)
                .background(
                    when (voiceState) {
                        LiveVoiceState.SPEAKING -> BluePrimary.copy(alpha = 0.35f)
                        LiveVoiceState.LISTENING -> Color(0xFF10B981).copy(alpha = 0.35f)
                        LiveVoiceState.THINKING -> Color(0xFFF59E0B).copy(alpha = 0.35f)
                        else -> Color(0xFF1E3A8A).copy(alpha = 0.35f)
                    }
                )
        )

        // Core Glowing Energy Orb
        Box(
            modifier = Modifier
                .size(90.dp)
                .scale(dynamicScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = when (voiceState) {
                            LiveVoiceState.SPEAKING -> listOf(Color.White, BlueCyan, BluePrimary, Color(0xFF1E3A8A))
                            LiveVoiceState.LISTENING -> listOf(Color.White, Color(0xFF34D399), Color(0xFF059669), Color(0xFF064E3B))
                            LiveVoiceState.THINKING -> listOf(Color.White, Color(0xFFFCD34D), Color(0xFFD97706), Color(0xFF78350F))
                            else -> listOf(BlueAccent, BluePrimary, Color(0xFF1E293B))
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (voiceState) {
                    LiveVoiceState.SPEAKING -> Icons.Default.VolumeUp
                    LiveVoiceState.LISTENING -> Icons.Default.Mic
                    LiveVoiceState.THINKING -> Icons.Default.Psychology
                    else -> Icons.Default.Mic
                },
                contentDescription = null,
                tint = CortexDark,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}
