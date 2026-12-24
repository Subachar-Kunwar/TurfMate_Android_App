package com.example.turfmate.viewmodel

import androidx.lifecycle.ViewModel
import com.example.turfmate.model.ConfirmationModel
import com.example.turfmate.repo.ConfirmationRepo

// Logic for the confirmation board: validates a reply before saving it.
class ConfirmationViewModel(val repo: ConfirmationRepo) : ViewModel() {

    // Saves the reply only when the game, player and status are all valid.
    fun setStatus(gameId: String, uid: String, name: String, status: String, callback: (Boolean, String) -> Unit) {
        when {
            gameId.isBlank() || uid.isBlank() -> callback(false, "Please log in again")
            status != "in" && status != "out" -> callback(false, "Invalid reply")
            else -> repo.setStatus(gameId, ConfirmationModel(uid, name, status), callback)
        }
    }

    // Loads all replies for the game.
    fun getConfirmations(gameId: String, callback: (Boolean, String, List<ConfirmationModel>) -> Unit) =
        repo.getConfirmations(gameId, callback)
}