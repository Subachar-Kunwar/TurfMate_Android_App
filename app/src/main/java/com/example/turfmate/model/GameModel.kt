package com.example.turfmate.model

data class GameModel(
    val id: String = "",
    val organizerId: String = "",
    val date: String = "",
    val time: String = "",
    val venue: String = "",
    val maxPlayers: Int = 12,
    val costPerPlayer: Int = 0,
    val notes: String = "",
    val status: String = "open"
)