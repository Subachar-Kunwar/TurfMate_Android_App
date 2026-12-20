package com.example.turfmate.view

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.turfmate.model.UserModel
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.UserViewModel

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TurfMateTheme { RegistrationBody() } }
    }
}

@Composable
fun RegistrationBody() {
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    var role by rememberSaveable { mutableStateOf("player") }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally
        ) {
            Brand()
            Text("Create your account", style = MaterialTheme.typography.headlineSmall)
            RolePicker(role) { role = it }
            Field(name, { name = it }, "Full Name")
            Field(email, { email = it }, "Email")
            Field(password, { password = it }, "Password", secret = true)
            Field(confirm, { confirm = it }, "Confirm Password", secret = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(agreed, { agreed = it })
                Text("I agree to the Terms & Privacy Policy")
            }
            Button({
                userViewModel.register(UserModel(name = name.trim(), email = email.trim(), role = role), password, confirm) { ok, message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    if (ok) (context as Activity).finish()
                }
            }, Modifier.fillMaxWidth(), enabled = agreed) { Text("Create Account") }
            TextButton({ (context as Activity).finish() }) { Text("Already have an account? Log in") }
        }
    }
}