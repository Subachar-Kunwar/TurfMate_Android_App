package com.example.turfmate.repo

import com.example.turfmate.model.GameModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

// Firebase Realtime Database implementation of GameRepo, storing games under "games".
class GameRepoImpl : GameRepo {
    private val ref = FirebaseDatabase.getInstance().getReference("games")

    // Creates a unique game id, tags the game with the organizer's uid and saves it.
    override fun createGame(model: GameModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: return callback(false, "Could not create game id")
        val organizer = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        ref.child(id).setValue(model.copy(id = id, organizerId = organizer)).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Game created")
            else callback(false, it.exception?.message ?: "Could not create game")
        }
    }

    // Reads all games once and converts each child into a GameModel.
    override fun getAllGames(callback: (Boolean, String, List<GameModel>) -> Unit) {
        ref.get().addOnCompleteListener {
            if (it.isSuccessful) {
                val games = it.result.children.mapNotNull { child -> child.getValue(GameModel::class.java) }
                callback(true, "Games loaded", games)
            } else callback(false, it.exception?.message ?: "Could not load games", emptyList())
        }
    }
}