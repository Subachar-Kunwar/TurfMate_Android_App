package com.example.turfmate.repo

import com.example.turfmate.model.ConfirmationModel
import com.google.firebase.database.FirebaseDatabase

// Firebase implementation storing replies at confirmations/{gameId}/{uid}.
class ConfirmationRepoImpl : ConfirmationRepo {
    private val ref = FirebaseDatabase.getInstance().getReference("confirmations")

    // Uses the player's uid as the key, so a new reply replaces the old one.
    override fun setStatus(gameId: String, model: ConfirmationModel, callback: (Boolean, String) -> Unit) {
        ref.child(gameId).child(model.uid).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Reply saved")
            else callback(false, it.exception?.message ?: "Could not save reply")
        }
    }

    // Reads all replies of the game once and converts them to models.
    override fun getConfirmations(gameId: String, callback: (Boolean, String, List<ConfirmationModel>) -> Unit) {
        ref.child(gameId).get().addOnCompleteListener {
            if (it.isSuccessful) {
                val list = it.result.children.mapNotNull { c -> c.getValue(ConfirmationModel::class.java) }
                callback(true, "Loaded", list)
            } else callback(false, it.exception?.message ?: "Could not load replies", emptyList())
        }
    }
}