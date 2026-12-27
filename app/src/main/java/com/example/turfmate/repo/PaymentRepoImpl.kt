package com.example.turfmate.repo

import com.example.turfmate.model.PaymentModel
import com.google.firebase.database.FirebaseDatabase

// Firebase implementation storing payments at payments/{gameId}/{uid}.
class PaymentRepoImpl : PaymentRepo {
    private val ref = FirebaseDatabase.getInstance().getReference("payments")

    // Uses the player's uid as the key, so a new status replaces the old one.
    override fun setPayment(gameId: String, model: PaymentModel, callback: (Boolean, String) -> Unit) {
        ref.child(gameId).child(model.uid).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Payment updated")
            else callback(false, it.exception?.message ?: "Could not update payment")
        }
    }

    // Reads all payment records of the game once.
    override fun getPayments(gameId: String, callback: (Boolean, String, List<PaymentModel>) -> Unit) {
        ref.child(gameId).get().addOnCompleteListener {
            if (it.isSuccessful) {
                val list = it.result.children.mapNotNull { c -> c.getValue(PaymentModel::class.java) }
                callback(true, "Loaded", list)
            } else callback(false, it.exception?.message ?: "Could not load payments", emptyList())
        }
    }
}