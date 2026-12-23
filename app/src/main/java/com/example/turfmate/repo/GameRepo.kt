package com.example.turfmate.repo

import com.example.turfmate.model.GameModel

// Contract for saving and loading games, so the data source can change without touching screens.
interface GameRepo {
    // Saves a new game and reports success with a message.
    fun createGame(model: GameModel, callback: (Boolean, String) -> Unit)

    // Loads every game, returning the list in the callback.
    fun getAllGames(callback: (Boolean, String, List<GameModel>) -> Unit)
}