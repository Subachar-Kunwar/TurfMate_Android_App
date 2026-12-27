package com.example.turfmate.model

// One player's payment for a game: status is "paid" or "pending".
data class PaymentModel(
    val uid: String = "",
    val name: String = "",
    val amount: Int = 0,
    val status: String = "pending"
)