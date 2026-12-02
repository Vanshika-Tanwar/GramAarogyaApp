package com.example.gramaarogya.Screens.videocall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gramaarogya.Screens.videocall.signaling.SignalingClient

class VideoCallViewModelFactory(
    private val signalingClient: SignalingClient = SignalingClient()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VideoCallViewModel::class.java)) {
            return VideoCallViewModel(signalingClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
