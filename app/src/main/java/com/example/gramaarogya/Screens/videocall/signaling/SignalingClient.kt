package com.example.gramaarogya.Screens.videocall.signaling

import android.util.Log
import com.example.gramaarogya.Screens.videocall.model.IceCandidateModel
import com.example.gramaarogya.Screens.videocall.model.SdpSessionDescription
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import org.webrtc.IceCandidate
import org.webrtc.SessionDescription

class SignalingClient(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val TAG = "SignalingClient"
        private const val CALLS_COLLECTION = "calls"
        private const val CALLER_CANDIDATES = "callerCandidates"
        private const val CALLEE_CANDIDATES = "calleeCandidates"
    }

    private var roomListener: ListenerRegistration? = null
    private var candidateListener: ListenerRegistration? = null

    fun createRoom(
        roomId: String,
        offerSdp: SessionDescription,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val roomRef = firestore.collection(CALLS_COLLECTION).document(roomId)
        val offerData = mapOf(
            "offer" to SdpSessionDescription.fromSessionDescription(offerSdp)
        )

        roomRef.set(offerData)
            .addOnSuccessListener {
                Log.d(TAG, "Room created successfully with ID: $roomId")
                onSuccess(roomId)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to create room: ${e.message}", e)
                onError(e.message ?: "Failed to create room")
            }
    }

    fun joinRoom(
        roomId: String,
        onOfferReceived: (SessionDescription) -> Unit,
        onError: (String) -> Unit
    ) {
        val roomRef = firestore.collection(CALLS_COLLECTION).document(roomId)
        roomRef.get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val offerMap = snapshot.get("offer") as? Map<String, Any>
                    if (offerMap != null) {
                        val sdp = offerMap["sdp"] as? String ?: ""
                        val type = offerMap["type"] as? String ?: "offer"
                        val sessionDesc = SdpSessionDescription(type, sdp).toSessionDescription()
                        onOfferReceived(sessionDesc)
                    } else {
                        onError("Room found, but offer SDP is missing.")
                    }
                } else {
                    onError("Room with ID $roomId does not exist.")
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error joining room: ${e.message}", e)
                onError(e.message ?: "Error joining room")
            }
    }

    fun sendAnswer(
        roomId: String,
        answerSdp: SessionDescription,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val roomRef = firestore.collection(CALLS_COLLECTION).document(roomId)
        val answerData = mapOf(
            "answer" to SdpSessionDescription.fromSessionDescription(answerSdp)
        )

        roomRef.update(answerData)
            .addOnSuccessListener {
                Log.d(TAG, "Answer SDP sent successfully")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to send Answer SDP: ${e.message}", e)
                onError(e.message ?: "Failed to send answer SDP")
            }
    }

    fun listenForAnswer(
        roomId: String,
        onAnswerReceived: (SessionDescription) -> Unit
    ) {
        val roomRef = firestore.collection(CALLS_COLLECTION).document(roomId)
        roomListener = roomRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen for answer failed: ${error.message}", error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val answerMap = snapshot.get("answer") as? Map<String, Any>
                if (answerMap != null) {
                    val sdp = answerMap["sdp"] as? String ?: ""
                    val type = answerMap["type"] as? String ?: "answer"
                    val sessionDesc = SdpSessionDescription(type, sdp).toSessionDescription()
                    onAnswerReceived(sessionDesc)
                }
            }
        }
    }

    fun sendIceCandidate(
        roomId: String,
        candidate: IceCandidate,
        isCaller: Boolean
    ) {
        val collectionName = if (isCaller) CALLER_CANDIDATES else CALLEE_CANDIDATES
        val candidatesRef = firestore.collection(CALLS_COLLECTION)
            .document(roomId)
            .collection(collectionName)

        val candidateModel = IceCandidateModel.fromIceCandidate(candidate)
        candidatesRef.add(candidateModel)
            .addOnSuccessListener {
                Log.d(TAG, "ICE candidate added to $collectionName")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error adding ICE candidate: ${e.message}", e)
            }
    }

    fun listenForRemoteIceCandidates(
        roomId: String,
        isCaller: Boolean,
        onCandidateReceived: (IceCandidate) -> Unit
    ) {
        // If local user is caller, listen for callee candidates; and vice versa
        val collectionName = if (isCaller) CALLEE_CANDIDATES else CALLER_CANDIDATES
        val candidatesRef = firestore.collection(CALLS_COLLECTION)
            .document(roomId)
            .collection(collectionName)

        candidateListener = candidatesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen for ICE candidates failed: ${error.message}", error)
                return@addSnapshotListener
            }

            snapshot?.documentChanges?.forEach { change ->
                if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                    val sdpMid = change.document.getString("sdpMid") ?: ""
                    val sdpMLineIndex = change.document.getLong("sdpMLineIndex")?.toInt() ?: 0
                    val sdp = change.document.getString("sdp") ?: ""
                    
                    if (sdp.isNotEmpty()) {
                        val iceCandidate = IceCandidate(sdpMid, sdpMLineIndex, sdp)
                        onCandidateReceived(iceCandidate)
                    }
                }
            }
        }
    }

    fun endCall(roomId: String) {
        roomListener?.remove()
        candidateListener?.remove()

        if (roomId.isNotEmpty()) {
            val roomRef = firestore.collection(CALLS_COLLECTION).document(roomId)
            roomRef.delete().addOnSuccessListener {
                Log.d(TAG, "Room document $roomId deleted")
            }
        }
    }
}
