package com.example.turfmate.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchDeep
import com.example.turfmate.ui.theme.TurfMateTheme

class LandingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TurfMateTheme { LandingBody() } }
    }
}

@Composable
fun LandingBody() {
    val context = LocalContext.current
    LandingContent(
        onLogin = { context.startActivity(Intent(context, LoginActivity::class.java)) },
        onSignUp = { context.startActivity(Intent(context, RegistrationActivity::class.java)) }
    )
}

private val Features = listOf(
    "Substitute queue" to "Notifies the next player in line when someone drops out.",
    "Payment tracking" to "See who has paid, who has not, and send reminders.",
    "Reliability score" to "A trust score from attendance, punctuality and payments.",
    "Fair rotation" to "Playing minutes are tracked so everyone gets a fair game.",
    "Game history" to "Past games, attendance and player stats in one place.",
    "Venue memory" to "Save your usual courts and reuse them in a tap."
)
private val Steps = listOf(
    "Create the game" to "Pick the date, venue and cost. Your squad gets the invite.",
    "Tap IN or OUT" to "Everyone confirms in one tap. If someone drops, a substitute is notified automatically.",
    "Split and settle" to "Add the expenses once. TurfMate works out who owes whom."
)

@Composable
fun LandingContent(onLogin: () -> Unit, onSignUp: () -> Unit) {
    Scaffold(contentWindowInsets = WindowInsets(0)) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Column(
                Modifier.fillMaxWidth().background(PitchDeep).statusBarsPadding().padding(24.dp),
                Arrangement.spacedBy(14.dp)
            ) {
                Row {
                    Text("Turf", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Mate", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(24.dp))
                Text("Weekly futsal, sorted", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 42.sp)
                Text("Confirm players, fill substitute spots and settle group expenses in one place.", color = Color.White.copy(0.85f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onSignUp, colors = ButtonDefaults.buttonColors(Gold, Color.Black)) { Text("Get Started") }
                    OutlinedButton(onLogin, border = BorderStroke(1.dp, Color.White)) { Text("Log In", color = Color.White) }
                }
                Spacer(Modifier.height(16.dp))
            }
            Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp)) {
                Text("Built for the squad", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Features.forEach { (title, text) ->
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(Color.White)) {
                        Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
                            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(text)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Three taps from booked to done", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Steps.forEachIndexed { i, (title, text) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("${i + 1}", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        Column { Text(title, fontWeight = FontWeight.Bold); Text(text) }
                    }
                }
            }
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(24.dp),
                Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally
            ) {
                Text("Next game, sorted.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Set up your squad in under a minute.")
                Button(onSignUp) { Text("Create your account") }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LandingPreview() {
    TurfMateTheme { LandingContent({}, {}) }
}