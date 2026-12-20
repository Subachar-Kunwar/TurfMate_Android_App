package com.example.turfmate.view

import android.content.Intent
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
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.UserViewModel
import androidx.compose.ui.tooling.preview.Preview

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TurfMateTheme { LoginBody() } }
    }
}

@Composable
fun LoginBody() {
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LoginContent(
        email, password, { email = it }, { password = it },
        onLogin = {
            userViewModel.login(email, password) { ok, message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                if (ok) context.startActivity(
                    Intent(context, DashboardActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
        },
        onRegister = { context.startActivity(Intent(context, RegistrationActivity::class.java)) }
    )
}

@Composable
fun LoginContent(
    email: String, password: String,
    onEmailChange: (String) -> Unit, onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit, onRegister: () -> Unit
) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally
        ) {
            Brand()
            Text("Welcome back", style = MaterialTheme.typography.headlineSmall)
            Field(email, onEmailChange, "Email")
            Field(password, onPasswordChange, "Password", secret = true)
            Button(onLogin, Modifier.fillMaxWidth()) { Text("Log In") }
            TextButton(onRegister) { Text("New here? Create an account") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginPreview() {
    TurfMateTheme { LoginContent("", "", {}, {}, {}, {}) }
}