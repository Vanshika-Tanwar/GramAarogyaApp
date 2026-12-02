package com.example.gramaarogya.Screens.videocall.model

enum class CallState {
    IDLE,
    CREATING_ROOM,
    JOINING_ROOM,
    CONNECTING,
    CONNECTED,
    ENDED,
    ERROR
}

enum class UserRole {
    PATIENT,
    DOCTOR
}

data class VideoCallUiState(
    val callState: CallState = CallState.IDLE,
    val role: UserRole = UserRole.PATIENT,
    val roomId: String = "",
    val isMicMuted: Boolean = false,
    val isVideoMuted: Boolean = false,
    val isSpeakerOn: Boolean = true,
    val isFrontCamera: Boolean = true,
    val callDurationSeconds: Long = 0,
    val errorMessage: String? = null
)
