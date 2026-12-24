package com.example.turfmate.repo

import com.example.turfmate.model.ConfirmationModel

// Contract for saving and loading player replies for a game.
interface ConfirmationRepo {
    // Saves or replaces the reply of one player for one game.
    fun setStatus(gameId: String, model: ConfirmationModel, callback: (Boolean, String) -> Unit)

    // Loads every reply for one game.
    fun getConfirmations(gameId: String, callback: (Boolean, String, List<ConfirmationModel>) -> Unit)
}