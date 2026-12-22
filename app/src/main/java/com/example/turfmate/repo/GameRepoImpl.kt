package com.example.turfmate.repo

import com.example.turfmate.model.GameModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class GameRepoImpl : GameRepo {
    private val ref = FirebaseDatabase.getInstance().getReference("games")

    override fun createGame(model: GameModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: return callback(false, "Could not create game id")
        val organizer = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        ref.child(id).setValue(model.copy(id = id, organizerId = organizer)).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Game created")
            else callback(false, it.exception?.message ?: "Could not create game")
        }
    }
}