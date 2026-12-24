package com.example.turfmate.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchGreen
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.UserViewModel

// Screen showing the logged-in user's profile with a log out button.
class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TurfMateTheme { ProfileBody() } }
    }
}

// Loads the profile from Firebase and handles going back and logging out.
@Composable
fun ProfileBody() {
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        userViewModel.getUserById(userViewModel.userRepo.getCurrentUserId()) { _, _, user ->
            name = user?.name ?: ""
            email = user?.email ?: ""
            role = user?.role ?: ""
        }
    }

    ProfileContent(
        name, email, role,
        onBack = { (context as Activity).finish() },
        // Signs out, then returns to the landing screen and clears the back stack.
        onLogout = {
            userViewModel.userRepo.logout()
            context.startActivity(
                Intent(context, LandingActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    )
}

// Layout only: avatar with initials, name, role badge, email and the two buttons.
@Composable
fun ProfileContent(name: String, email: String, role: String, onBack: () -> Unit, onLogout: () -> Unit) {
    val initials = name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase()
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally
        ) {
            Text("Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Box(Modifier.size(96.dp).clip(CircleShape).background(PitchGreen), Alignment.Center) {
                Text(initials.ifEmpty { "?" }, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                role.replaceFirstChar { it.uppercase() },
                Modifier.clip(CircleShape).background(Gold).padding(horizontal = 14.dp, vertical = 4.dp),
                color = Color.Black, fontWeight = FontWeight.Bold
            )
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(Color.White)) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
                    Text("Email", color = Color.Gray, fontSize = 12.sp)
                    Text(email)
                }
            }
            Spacer(Modifier.weight(1f))
            Button(onLogout, Modifier.fillMaxWidth()) { Text("Log Out") }
            OutlinedButton(onBack, Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfilePreview() {
    TurfMateTheme { ProfileContent("Ramesh Thapa", "ramesh@example.com", "organizer", {}, {}) }
}