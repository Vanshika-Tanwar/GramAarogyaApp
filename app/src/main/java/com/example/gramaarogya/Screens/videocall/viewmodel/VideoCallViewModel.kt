package com.example.gramaarogya.Screens.videocall.viewmodel

import android.content.Context
import android.media.AudioManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gramaarogya.Screens.videocall.model.CallState
import com.example.gramaarogya.Screens.videocall.model.UserRole
import com.example.gramaarogya.Screens.videocall.model.VideoCallUiState
import com.example.gramaarogya.Screens.videocall.signaling.SignalingClient
import com.example.gramaarogya.Screens.videocall.webrtc.WebRtcClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.webrtc.PeerConnection
import org.webrtc.SurfaceViewRenderer
import java.util.UUID

class VideoCallViewModel(
    private val signalingClient: SignalingClient = SignalingClient()
) : ViewModel() {

    companion object {
        private const val TAG = "VideoCallViewModel"
    }

    private val _uiState = MutableStateFlow(VideoCallUiState())
    val uiState: StateFlow<VideoCallUiState> = _uiState.asStateFlow()

    private var webRtcClient: WebRtcClient? = null
    private var timerJob: Job? = null
    private var isInitialized = false

    fun initWebRtc(
        context: Context,
        localRenderer: SurfaceViewRenderer,
        remoteRenderer: SurfaceViewRenderer
    ) {
        if (isInitialized) return
        isInitialized = true

        webRtcClient = WebRtcClient(
            context = context.applicationContext,
            onIceCandidateGenerated = { candidate ->
                val currentRoomId = _uiState.value.roomId
                val isCaller = _uiState.value.role == UserRole.DOCTOR
                if (currentRoomId.isNotEmpty()) {
                    signalingClient.sendIceCandidate(currentRoomId, candidate, isCaller)
                }
            },
            onConnectionStateChanged = { connectionState ->
                when (connectionState) {
                    PeerConnection.PeerConnectionState.CONNECTED -> {
                        _uiState.update { it.copy(callState = CallState.CONNECTED) }
                        startTimer()
                    }
                    PeerConnection.PeerConnectionState.FAILED,
                    PeerConnection.PeerConnectionState.DISCONNECTED -> {
                        _uiState.update { 
                            it.copy(
                                callState = CallState.ENDED,
                                errorMessage = "Connection lost or disconnected."
                            ) 
                        }
                        stopTimer()
                    }
                    else -> {}
                }
            }
        )

        webRtcClient?.initLocalSurfaceView(localRenderer)
        webRtcClient?.initRemoteSurfaceView(remoteRenderer)
        webRtcClient?.startLocalVideo()
        webRtcClient?.initPeerConnection()
    }

    fun startCallAsDoctor(providedRoomId: String = "") {
        val roomId = providedRoomId.ifBlank { "ROOM-${UUID.randomUUID().toString().take(6).uppercase()}" }
        _uiState.update { 
            it.copy(
                callState = CallState.CREATING_ROOM,
                roomId = roomId,
                role = UserRole.DOCTOR
            ) 
        }

        webRtcClient?.createOffer { offerSdp ->
            signalingClient.createRoom(
                roomId = roomId,
                offerSdp = offerSdp,
                onSuccess = { createdId ->
                    _uiState.update { it.copy(callState = CallState.CONNECTING) }
                    // Listen for patient's answer
                    signalingClient.listenForAnswer(createdId) { answerSdp ->
                        webRtcClient?.setRemoteDescription(answerSdp)
                    }
                    // Listen for ICE candidates from patient
                    signalingClient.listenForRemoteIceCandidates(
                        roomId = createdId,
                        isCaller = true
                    ) { candidate ->
                        webRtcClient?.addIceCandidate(candidate)
                    }
                },
                onError = { error ->
                    _uiState.update { 
                        it.copy(callState = CallState.ERROR, errorMessage = error) 
                    }
                }
            )
        }
    }

    fun joinCallAsPatient(roomId: String) {
        if (roomId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Room ID cannot be empty.") }
            return
        }

        _uiState.update { 
            it.copy(
                callState = CallState.JOINING_ROOM,
                roomId = roomId,
                role = UserRole.PATIENT
            ) 
        }

        signalingClient.joinRoom(
            roomId = roomId,
            onOfferReceived = { offerSdp ->
                webRtcClient?.setRemoteDescription(offerSdp) {
                    webRtcClient?.createAnswer { answerSdp ->
                        signalingClient.sendAnswer(
                            roomId = roomId,
                            answerSdp = answerSdp,
                            onSuccess = {
                                _uiState.update { it.copy(callState = CallState.CONNECTING) }
                            },
                            onError = { err ->
                                _uiState.update { 
                                    it.copy(callState = CallState.ERROR, errorMessage = err) 
                                }
                            }
                        )
                    }
                }
                // Listen for ICE candidates from doctor
                signalingClient.listenForRemoteIceCandidates(
                    roomId = roomId,
                    isCaller = false
                ) { candidate ->
                    webRtcClient?.addIceCandidate(candidate)
                }
            },
            onError = { error ->
                _uiState.update { 
                    it.copy(callState = CallState.ERROR, errorMessage = error) 
                }
            }
        )
    }

    fun toggleMic() {
        val newMuteState = !_uiState.value.isMicMuted
        webRtcClient?.toggleAudio(newMuteState)
        _uiState.update { it.copy(isMicMuted = newMuteState) }
    }

    fun toggleVideo() {
        val newVideoState = !_uiState.value.isVideoMuted
        webRtcClient?.toggleVideo(newVideoState)
        _uiState.update { it.copy(isVideoMuted = newVideoState) }
    }

    fun switchCamera() {
        webRtcClient?.switchCamera()
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun toggleSpeaker(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val newSpeakerState = !_uiState.value.isSpeakerOn
        audioManager?.isSpeakerphoneOn = newSpeakerState
        _uiState.update { it.copy(isSpeakerOn = newSpeakerState) }
    }

    fun endCall() {
        stopTimer()
        val currentRoomId = _uiState.value.roomId
        if (currentRoomId.isNotEmpty()) {
            signalingClient.endCall(currentRoomId)
        }
        webRtcClient?.close()
        _uiState.update { 
            it.copy(
                callState = CallState.ENDED,
                callDurationSeconds = 0
            ) 
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(callDurationSeconds = it.callDurationSeconds + 1) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        endCall()
    }
}
