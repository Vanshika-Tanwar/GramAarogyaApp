package com.example.gramaarogya.Screens.videocall.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.SpeakerGroup
import androidx.compose.material.icons.filled.SwitchCamera
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun VideoCallControls(
    isMicMuted: Boolean,
    isVideoMuted: Boolean,
    isSpeakerOn: Boolean,
    onToggleMic: () -> Unit,
    onToggleVideo: () -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Mute Mic Button
        IconButton(
            onClick = onToggleMic,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (isMicMuted) Color.Red.copy(alpha = 0.8f) else Color.Gray.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = if (isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = "Toggle Mic",
                tint = Color.White
            )
        }

        // Toggle Video Button
        IconButton(
            onClick = onToggleVideo,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (isVideoMuted) Color.Red.copy(alpha = 0.8f) else Color.Gray.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = if (isVideoMuted) Icons.Default.VideocamOff else Icons.Default.Videocam,
                contentDescription = "Toggle Video",
                tint = Color.White
            )
        }

        // Switch Camera Button
        IconButton(
            onClick = onSwitchCamera,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.Gray.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Default.SwitchCamera,
                contentDescription = "Switch Camera",
                tint = Color.White
            )
        }

        // Speakerphone Button
        IconButton(
            onClick = onToggleSpeaker,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (isSpeakerOn) Color(0xFF00897B).copy(alpha = 0.8f) else Color.Gray.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = if (isSpeakerOn) Icons.Default.SpeakerGroup else Icons.Default.Speaker,
                contentDescription = "Speakerphone",
                tint = Color.White
            )
        }

        // End Call Button
        Button(
            onClick = onEndCall,
            modifier = Modifier.size(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = CircleShape,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CallEnd,
                contentDescription = "End Call",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
