package com.example.turfmate.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.turfmate.model.UserModel
import com.example.turfmate.repo.UserRepo

class UserViewModel(val userRepo: UserRepo) : ViewModel() {

    private fun validEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        if (!validEmail(email.trim()) || password.isEmpty()) callback(false, "Enter a valid email and password")
        else userRepo.login(email.trim(), password, callback)
    }

    fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit) =
        userRepo.getUserById(id, callback)

    fun register(model: UserModel, password: String, confirm: String, callback: (Boolean, String) -> Unit) {
        when {
            model.name.isBlank() -> callback(false, "Enter your full name")
            !validEmail(model.email) -> callback(false, "Enter a valid email")
            password.length < 8 -> callback(false, "Password needs 8+ characters")
            password != confirm -> callback(false, "Passwords do not match")
            else -> userRepo.register(model.email, password) { success, msg, id ->
                if (!success) callback(false, msg)
                else userRepo.addUserToDatabase(id, model.copy(id = id)) { saved, result ->
                    userRepo.logout()
                    callback(saved, result)
                }
            }
        }
    }
}