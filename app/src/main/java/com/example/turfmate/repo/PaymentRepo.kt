package com.example.turfmate.repo

import com.example.turfmate.model.PaymentModel

// Contract for saving and loading player payments for a game.
interface PaymentRepo {
    // Saves or replaces one player's payment record.
    fun setPayment(gameId: String, model: PaymentModel, callback: (Boolean, String) -> Unit)

    // Loads every payment record of one game.
    fun getPayments(gameId: String, callback: (Boolean, String, List<PaymentModel>) -> Unit)
}