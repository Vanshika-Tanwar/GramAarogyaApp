package com.example.gramaarogya.Screens.videocall.model

import org.webrtc.IceCandidate
import org.webrtc.SessionDescription

enum class SignalingType {
    OFFER,
    ANSWER,
    ICE_CANDIDATE,
    END_CALL
}

data class SdpSessionDescription(
    val type: String = "",
    val sdp: String = ""
) {
    fun toSessionDescription(): SessionDescription {
        val sdpType = when (type.lowercase()) {
            "offer" -> SessionDescription.Type.OFFER
            "answer" -> SessionDescription.Type.ANSWER
            "pranswer" -> SessionDescription.Type.PRANSWER
            else -> SessionDescription.Type.OFFER
        }
        return SessionDescription(sdpType, sdp)
    }

    companion object {
        fun fromSessionDescription(sessionDescription: SessionDescription): SdpSessionDescription {
            return SdpSessionDescription(
                type = sessionDescription.type.canonicalForm(),
                sdp = sessionDescription.description
            )
        }
    }
}

data class IceCandidateModel(
    val sdpMid: String = "",
    val sdpMLineIndex: Int = 0,
    val sdp: String = ""
) {
    fun toIceCandidate(): IceCandidate {
        return IceCandidate(sdpMid, sdpMLineIndex, sdp)
    }

    companion object {
        fun fromIceCandidate(candidate: IceCandidate): IceCandidateModel {
            return IceCandidateModel(
                sdpMid = candidate.sdpMid,
                sdpMLineIndex = candidate.sdpMLineIndex,
                sdp = candidate.sdp
            )
        }
    }
}
