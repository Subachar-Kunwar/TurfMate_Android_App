package com.example.turfmate.viewmodel

import androidx.lifecycle.ViewModel
import com.example.turfmate.model.GameModel
import com.example.turfmate.repo.GameRepo

class GameViewModel(val gameRepo: GameRepo) : ViewModel() {

    fun createGame(
        date: String, time: String, venue: String, players: String, cost: String, notes: String,
        callback: (Boolean, String) -> Unit
    ) {
        val maxPlayers = players.toIntOrNull()
        val costPerPlayer = cost.toIntOrNull()
        when {
            !Regex("\\d{4}-\\d{2}-\\d{2}").matches(date.trim()) -> callback(false, "Enter the date as YYYY-MM-DD")
            time.isBlank() -> callback(false, "Pick a time")
            venue.isBlank() -> callback(false, "Enter the venue")
            maxPlayers == null || maxPlayers < 2 -> callback(false, "Players must be 2 or more")
            costPerPlayer == null || costPerPlayer < 0 -> callback(false, "Enter a valid cost")
            else -> gameRepo.createGame(
                GameModel(date = date.trim(), time = time, venue = venue.trim(), maxPlayers = maxPlayers,
                    costPerPlayer = costPerPlayer, notes = notes.trim()),
                callback
            )
        }
    }
}