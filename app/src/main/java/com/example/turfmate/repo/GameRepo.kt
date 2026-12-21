package com.example.turfmate.repo

import com.example.turfmate.model.GameModel

interface GameRepo {
    fun createGame(model: GameModel, callback: (Boolean, String) -> Unit)
}