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
import androidx.compose.ui.tooling.preview.Preview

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

    RegistrationContent(
        role, name, email, password, confirm, agreed,
        { role = it }, { name = it }, { email = it }, { password = it }, { confirm = it }, { agreed = it },
        onSubmit = {
            userViewModel.register(UserModel(name = name.trim(), email = email.trim(), role = role), password, confirm) { ok, message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                if (ok) (context as Activity).finish()
            }
        },
        onBack = { (context as Activity).finish() }
    )
}

@Composable
fun RegistrationContent(
    role: String, name: String, email: String, password: String, confirm: String, agreed: Boolean,
    onRole: (String) -> Unit, onName: (String) -> Unit, onEmail: (String) -> Unit,
    onPassword: (String) -> Unit, onConfirm: (String) -> Unit, onAgree: (Boolean) -> Unit,
    onSubmit: () -> Unit, onBack: () -> Unit
) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally
        ) {
            Brand()
            Text("Create your account", style = MaterialTheme.typography.headlineSmall)
            RolePicker(role, onRole)
            Field(name, onName, "Full Name")
            Field(email, onEmail, "Email")
            Field(password, onPassword, "Password", secret = true)
            Field(confirm, onConfirm, "Confirm Password", secret = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(agreed, onAgree)
                Text("I agree to the Terms & Privacy Policy")
            }
            Button(onSubmit, Modifier.fillMaxWidth(), enabled = agreed) { Text("Create Account") }
            TextButton(onBack) { Text("Already have an account? Log in") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistrationPreview() {
    TurfMateTheme { RegistrationContent("player", "", "", "", "", true, {}, {}, {}, {}, {}, {}, {}, {}) }
}