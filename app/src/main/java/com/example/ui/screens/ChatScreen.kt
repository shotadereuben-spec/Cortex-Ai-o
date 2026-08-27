package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.ChatMessageEntity
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueCyan
import com.example.ui.theme.BlueDark
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CortexBorder
import com.example.ui.theme.CortexCard
import com.example.ui.theme.CortexDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    isSending: Boolean,
    isSpeaking: Boolean,
    currentlySpeakingId: String?,
    onSendMessage: (text: String, uri: String?, name: String?, type: String?) -> Unit,
    onToggleSpeak: (text: String, utteranceId: String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }
    var attachedName by remember { mutableStateOf<String?>(null) }
    var attachedType by remember { mutableStateOf<String?>(null) } // "image", "video", "file"
    var showAttachmentMenu by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Launchers for media / document picking
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedUri = uri
            attachedName = "Image_${System.currentTimeMillis().toString().takeLast(4)}.jpg"
            attachedType = "image"
        }
    }

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedUri = uri
            attachedName = "Video_${System.currentTimeMillis().toString().takeLast(4)}.mp4"
            attachedType = "video"
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedUri = uri
            attachedName = "Document_${System.currentTimeMillis().toString().takeLast(4)}.pdf"
            attachedType = "file"
        }
    }

    val quickPrompts = listOf(
        "🇳🇬 Who created Cortex AI?",
        "⚡ What are all your key capabilities?",
        "💻 Help me write a Jetpack Compose screen",
        "🔬 Explain Quantum Computing in simple terms",
        "🌍 Summarize recent AI advancements"
    )

    // Automatically scroll to the bottom whenever new messages arrive
    LaunchedEffect(messages.size, isSending) {
        if (messages.isNotEmpty()) {
            delay(50)
            val targetIndex = if (isSending) messages.size else (messages.size - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CortexDark)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Chat Header bar with Clear Chat
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Conversational AI & Multimodal Assistant",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )

            if (messages.size > 1) {
                IconButton(
                    onClick = { onClearChat() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear Chat",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Chat Messages Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val utteranceId = "msg_${msg.id}"
                val isCurrentlySpeaking = isSpeaking && currentlySpeakingId == utteranceId

                ChatMessageItem(
                    message = msg,
                    isSpeaking = isCurrentlySpeaking,
                    onToggleSpeak = {
                        onToggleSpeak(msg.text, utteranceId)
                    },
                    onCopyText = { text ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cortex AI", text))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            if (isSending) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BluePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = CortexDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(CortexCard)
                                .border(1.dp, CortexBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = BluePrimary,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Cortex AI is analyzing & generating answer...",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Quick Suggestion Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            items(quickPrompts) { prompt ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(CortexCard)
                        .border(1.dp, CortexBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            inputText = prompt.replace(Regex("^[^a-zA-Z0-9]+"), "").trim()
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = prompt,
                        fontSize = 11.sp,
                        color = BlueAccent
                    )
                }
            }
        }

        // Media Attachment Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Attach Image Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0F1A30))
                    .border(1.dp, if (attachedType == "image") BlueCyan else CortexBorder, RoundedCornerShape(10.dp))
                    .clickable { imageLauncher.launch("image/*") }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = "Attach Image",
                    tint = BlueCyan,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Image",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = BlueCyan
                )
            }

            // Attach Video Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0F1A30))
                    .border(1.dp, if (attachedType == "video") BlueAccent else CortexBorder, RoundedCornerShape(10.dp))
                    .clickable { videoLauncher.launch("video/*") }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = "Attach Video",
                    tint = BlueAccent,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Video",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = BlueAccent
                )
            }

            // Attach Document / File Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0F1A30))
                    .border(1.dp, if (attachedType == "file") BluePrimary else CortexBorder, RoundedCornerShape(10.dp))
                    .clickable { fileLauncher.launch("*/*") }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.UploadFile,
                    contentDescription = "Attach Document",
                    tint = BluePrimary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Document",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = BluePrimary
                )
            }
        }

        // Detailed Media/File Preview Before Sending
        AnimatedVisibility(
            visible = attachedUri != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0B192C), Color(0xFF0F2744))
                        )
                    )
                    .border(1.dp, BluePrimary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (attachedType == "image" && attachedUri != null) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, BlueCyan, RoundedCornerShape(8.dp))
                            ) {
                                AsyncImage(
                                    model = attachedUri,
                                    contentDescription = "Image Preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        } else if (attachedType == "video") {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E293B))
                                    .border(1.dp, BlueAccent, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = "Video Preview",
                                    tint = BlueAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E293B))
                                    .border(1.dp, BluePrimary, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = "Document Preview",
                                    tint = BluePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (attachedType) {
                                            "image" -> BlueCyan.copy(alpha = 0.2f)
                                            "video" -> BlueAccent.copy(alpha = 0.2f)
                                            else -> BluePrimary.copy(alpha = 0.2f)
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = when (attachedType) {
                                        "image" -> "🖼️ IMAGE ATTACHMENT"
                                        "video" -> "🎬 VIDEO MEDIA"
                                        else -> "📄 DOCUMENT FILE"
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (attachedType) {
                                        "image" -> BlueCyan
                                        "video" -> BlueAccent
                                        else -> BluePrimary
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = attachedName ?: "Attached File",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    // Remove Attachment Button
                    IconButton(
                        onClick = {
                            attachedUri = null
                            attachedName = null
                            attachedType = null
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0xFF1E293B), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove attachment",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Chat Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = if (attachedUri != null) "Ask question about attached $attachedType..." 
                               else "Type your question or request...",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CortexCard,
                    unfocusedContainerColor = CortexCard,
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = CortexBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                leadingIcon = {
                    Box {
                        IconButton(
                            onClick = { showAttachmentMenu = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Attach image, video or file",
                                tint = if (attachedUri != null) BlueCyan else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showAttachmentMenu,
                            onDismissRequest = { showAttachmentMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("🖼️ Attach Image") },
                                onClick = {
                                    showAttachmentMenu = false
                                    imageLauncher.launch("image/*")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🎬 Attach Video") },
                                onClick = {
                                    showAttachmentMenu = false
                                    videoLauncher.launch("video/*")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("📄 Attach Document / File") },
                                onClick = {
                                    showAttachmentMenu = false
                                    fileLauncher.launch("*/*")
                                }
                            )
                        }
                    }
                },
                maxLines = 4
            )

            // Send Button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (inputText.isNotBlank() || attachedUri != null) BluePrimary else Color(0xFF1E293B))
                    .clickable(enabled = (inputText.isNotBlank() || attachedUri != null) && !isSending) {
                        val text = inputText
                        val uriStr = attachedUri?.toString()
                        val nameStr = attachedName
                        val typeStr = attachedType

                        inputText = ""
                        attachedUri = null
                        attachedName = null
                        attachedType = null

                        onSendMessage(text, uriStr, nameStr, typeStr)

                        coroutineScope.launch {
                            delay(50)
                            if (messages.isNotEmpty()) {
                                listState.animateScrollToItem(messages.size)
                            }
                        }
                    }
                    .testTag("chat_submit_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Send",
                    tint = if (inputText.isNotBlank() || attachedUri != null) CortexDark else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatMessageEntity,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onCopyText: (String) -> Unit
) {
    if (message.isFromUser) {
        // User Message (Right Side)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                // Attached Image
                if (message.attachmentType == "image" && !message.attachmentUri.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, BlueCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = message.attachmentUri,
                            contentDescription = "Attached photo",
                            modifier = Modifier
                                .width(220.dp)
                                .height(140.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                // Attachment Badge on User Message (video / document)
                if (!message.attachmentName.isNullOrEmpty() && message.attachmentType != "image") {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E3A8A))
                            .border(1.dp, BlueCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = when (message.attachmentType) {
                                    "video" -> Icons.Default.Movie
                                    else -> Icons.Default.Description
                                },
                                contentDescription = null,
                                tint = BlueCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = message.attachmentName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BlueCyan
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 4.dp
                            )
                        )
                        .background(BlueDark)
                        .padding(14.dp)
                ) {
                    Text(
                        text = message.text,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    } else {
        // AI Message (Left Side)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BluePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "Cortex AI",
                    tint = CortexDark,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 20.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 20.dp
                            )
                        )
                        .background(CortexCard)
                        .border(1.dp, CortexBorder, RoundedCornerShape(20.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = message.text,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Model: ${message.modelUsed}",
                                fontSize = 10.sp,
                                color = TextMuted
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // 🔊 Voice Read-Aloud Button
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSpeaking) BluePrimary.copy(alpha = 0.2f) else Color.Transparent)
                                        .clickable { onToggleSpeak() }
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = if (isSpeaking) "Stop Voice" else "Read Answer Aloud",
                                        tint = if (isSpeaking) BlueCyan else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isSpeaking) "Playing..." else "Read Aloud",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSpeaking) BlueCyan else TextSecondary
                                    )
                                }

                                // 📋 Copy Text Button
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy message",
                                    tint = TextMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onCopyText(message.text) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
