package com.example.turfmate.repo

import com.example.turfmate.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class UserRepoImpl : UserRepo {
    val auth = FirebaseAuth.getInstance()
    val ref = FirebaseDatabase.getInstance().getReference("users")

    override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Welcome back")
            else callback(false, it.exception?.message ?: "Login failed")
        }
    }

    override fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Registered", getCurrentUserId())
            else callback(false, it.exception?.message ?: "Sign up failed", "")
        }
    }

    override fun addUserToDatabase(id: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Account created, please log in")
            else {
                auth.currentUser?.delete()
                callback(false, it.exception?.message ?: "Could not save profile")
            }
        }
    }

    override fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit) {
        ref.child(id).get().addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Profile loaded", it.result.getValue(UserModel::class.java))
            else callback(false, "Could not load profile", null)
        }
    }

    override fun getCurrentUserId() = auth.currentUser?.uid ?: ""

    override fun logout() = auth.signOut()
}