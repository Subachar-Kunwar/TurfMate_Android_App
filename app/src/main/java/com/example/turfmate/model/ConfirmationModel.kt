package com.example.turfmate.model

// One player's reply for a game: status is "in" or "out".
data class ConfirmationModel(
    val uid: String = "",
    val name: String = "",
    val status: String = ""
)