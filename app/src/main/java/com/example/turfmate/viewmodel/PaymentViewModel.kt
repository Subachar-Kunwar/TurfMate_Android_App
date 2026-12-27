package com.example.turfmate.viewmodel

import androidx.lifecycle.ViewModel
import com.example.turfmate.model.PaymentModel
import com.example.turfmate.repo.PaymentRepo

// Logic for payments: validates a status change before saving it.
class PaymentViewModel(val repo: PaymentRepo) : ViewModel() {

    // Saves the payment only when the game, player, amount and status are valid.
    fun setPayment(gameId: String, uid: String, name: String, amount: Int, status: String, callback: (Boolean, String) -> Unit) {
        when {
            gameId.isBlank() || uid.isBlank() -> callback(false, "Missing game or player")
            amount < 0 -> callback(false, "Invalid amount")
            status != "paid" && status != "pending" -> callback(false, "Invalid status")
            else -> repo.setPayment(gameId, PaymentModel(uid, name, amount, status), callback)
        }
    }

    // Loads all payment records of the game.
    fun getPayments(gameId: String, callback: (Boolean, String, List<PaymentModel>) -> Unit) =
        repo.getPayments(gameId, callback)
}