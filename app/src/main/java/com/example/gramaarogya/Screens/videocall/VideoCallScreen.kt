package com.example.gramaarogya.Screens.videocall

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.gramaarogya.Screens.videocall.model.CallState
import com.example.gramaarogya.Screens.videocall.model.UserRole
import com.example.gramaarogya.Screens.videocall.ui.VideoCallControls
import com.example.gramaarogya.Screens.videocall.ui.VideoCallPermissionHandler
import com.example.gramaarogya.Screens.videocall.ui.WebRtcSurfaceView
import com.example.gramaarogya.Screens.videocall.viewmodel.VideoCallViewModel
import com.example.gramaarogya.Screens.videocall.viewmodel.VideoCallViewModelFactory
import org.webrtc.SurfaceViewRenderer

@Composable
fun VideoCallScreen(
    navHostController: NavHostController,
    viewModel: VideoCallViewModel = viewModel(factory = VideoCallViewModelFactory())
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    var inputRoomId by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.PATIENT) }

    var localRenderer by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var remoteRenderer by remember { mutableStateOf<SurfaceViewRenderer?>(null) }

    VideoCallPermissionHandler(
        onPermissionsGranted = {
            if (localRenderer != null && remoteRenderer != null) {
                viewModel.initWebRtc(context, localRenderer!!, remoteRenderer!!)
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // WebRTC Video Surfaces (always composed so views are instantiated for WebRTC init)
            Box(modifier = Modifier.fillMaxSize()) {
                // Remote Video Surface (Fullscreen background)
                WebRtcSurfaceView(
                    modifier = Modifier.fillMaxSize(),
                    onSurfaceReady = { renderer ->
                        remoteRenderer = renderer
                        if (localRenderer != null) {
                            viewModel.initWebRtc(context, localRenderer!!, remoteRenderer!!)
                        }
                    }
                )

                // Local Video Surface (Floating Picture-in-Picture overlay)
                if (uiState.callState == CallState.CONNECTED || uiState.callState == CallState.CONNECTING) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 80.dp, end = 16.dp)
                            .size(120.dp, 160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .background(Color.DarkGray)
                    ) {
                        WebRtcSurfaceView(
                            modifier = Modifier.fillMaxSize(),
                            onSurfaceReady = { renderer ->
                                localRenderer = renderer
                                if (remoteRenderer != null) {
                                    viewModel.initWebRtc(context, localRenderer!!, remoteRenderer!!)
                                }
                            }
                        )
                    }
                } else {
                    // Invisible renderer for local view initialization prior to active call
                    WebRtcSurfaceView(
                        modifier = Modifier.size(1.dp),
                        onSurfaceReady = { renderer ->
                            localRenderer = renderer
                            if (remoteRenderer != null) {
                                viewModel.initWebRtc(context, localRenderer!!, remoteRenderer!!)
                            }
                        }
                    )
                }
            }

            // Top Control Bar Overlay when calling
            if (uiState.callState == CallState.CONNECTED || uiState.callState == CallState.CONNECTING) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 16.dp, end = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            viewModel.endCall()
                            navHostController.popBackStack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (uiState.role == UserRole.DOCTOR) "Doctor View" else "Patient View",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Room: ${uiState.roomId}",
                                    color = Color.LightGray,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Room ID",
                                    tint = Color.LightGray,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            clipboardManager.setText(AnnotatedString(uiState.roomId))
                                        }
                                )
                            }
                        }
                    }

                    // Timer / Status
                    Text(
                        text = if (uiState.callState == CallState.CONNECTING) "Connecting..." else formatSeconds(uiState.callDurationSeconds),
                        color = if (uiState.callState == CallState.CONNECTING) Color.Yellow else Color.Green,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Bottom Call Controls Overlay
                VideoCallControls(
                    isMicMuted = uiState.isMicMuted,
                    isVideoMuted = uiState.isVideoMuted,
                    isSpeakerOn = uiState.isSpeakerOn,
                    onToggleMic = { viewModel.toggleMic() },
                    onToggleVideo = { viewModel.toggleVideo() },
                    onSwitchCamera = { viewModel.switchCamera() },
                    onToggleSpeaker = { viewModel.toggleSpeaker(context) },
                    onEndCall = { viewModel.endCall() },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Room Join / Create Overlay (When IDLE, CREATING_ROOM, JOINING_ROOM, ERROR, ENDED)
            if (uiState.callState == CallState.IDLE ||
                uiState.callState == CallState.CREATING_ROOM ||
                uiState.callState == CallState.JOINING_ROOM ||
                uiState.callState == CallState.ERROR ||
                uiState.callState == CallState.ENDED
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "Video Call",
                                    tint = Color(0xFF00897B),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Gram Aarogya Teleconsult",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            if (uiState.callState == CallState.ENDED) {
                                Text(
                                    text = "Call Ended",
                                    color = Color.Red,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { navHostController.popBackStack() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Back to Dashboard", color = Color.White)
                                }
                            } else {
                                // Role Selector
                                Text(
                                    text = "Select Your Role:",
                                    color = Color.Gray,
                                    fontSize = 14.sp,
                                    modifier = Modifier.align(Alignment.Start)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RoleChip(
                                        title = "Patient",
                                        icon = Icons.Default.Person,
                                        isSelected = selectedRole == UserRole.PATIENT,
                                        onClick = { selectedRole = UserRole.PATIENT },
                                        modifier = Modifier.weight(1f)
                                    )
                                    RoleChip(
                                        title = "Doctor",
                                        icon = Icons.Default.LocalHospital,
                                        isSelected = selectedRole == UserRole.DOCTOR,
                                        onClick = { selectedRole = UserRole.DOCTOR },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Room ID Input
                                OutlinedTextField(
                                    value = inputRoomId,
                                    onValueChange = { inputRoomId = it.uppercase() },
                                    label = { Text("Consultation Room ID") },
                                    placeholder = { Text(if (selectedRole == UserRole.DOCTOR) "Auto-generated or enter custom" else "Enter room ID from Doctor") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF00897B),
                                        unfocusedBorderColor = Color.Gray,
                                        focusedLabelColor = Color(0xFF00897B),
                                        unfocusedLabelColor = Color.Gray
                                    )
                                )

                                if (uiState.errorMessage != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = uiState.errorMessage!!,
                                        color = Color.Red,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                if (uiState.callState == CallState.CREATING_ROOM || uiState.callState == CallState.JOINING_ROOM) {
                                    CircularProgressIndicator(color = Color(0xFF00897B))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (uiState.callState == CallState.CREATING_ROOM) "Creating Call Room..." else "Joining Call Room...",
                                        color = Color.LightGray,
                                        fontSize = 14.sp
                                    )
                                } else {
                                    Button(
                                        onClick = {
                                            if (selectedRole == UserRole.DOCTOR) {
                                                viewModel.startCallAsDoctor(inputRoomId)
                                            } else {
                                                viewModel.joinCallAsPatient(inputRoomId)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
                                    ) {
                                        Text(
                                            text = if (selectedRole == UserRole.DOCTOR) "Start Doctor Consultation" else "Join Doctor Consultation",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFF00897B) else Color(0xFF2D2D2D))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) Color.White else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = if (isSelected) Color.White else Color.Gray,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

private fun formatSeconds(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
