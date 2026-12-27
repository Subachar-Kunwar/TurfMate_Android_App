package com.example.turfmate.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import com.example.turfmate.model.ConfirmationModel
import com.example.turfmate.repo.ConfirmationRepoImpl
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchDeep
import com.example.turfmate.ui.theme.PitchGreen
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.ConfirmationViewModel
import com.example.turfmate.viewmodel.UserViewModel

// Screen where players reply IN or OUT for one game and see everyone's replies.
class ConfirmationActivity : ComponentActivity() {
    // Reads the game details sent from the games list and shows the board.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val gameId = intent.getStringExtra("gameId") ?: ""
        val summary = "${intent.getStringExtra("date")} at ${intent.getStringExtra("time")}, ${intent.getStringExtra("venue")}"
        val maxPlayers = intent.getIntExtra("maxPlayers", 12)
        val cost = intent.getIntExtra("cost", 0)
        setContent { TurfMateTheme { ConfirmationBody(gameId, summary, maxPlayers, cost) } }
    }
}

// Loads replies and the current user's name, and saves a reply when IN or OUT is tapped.
@Composable
fun ConfirmationBody(gameId: String, summary: String, maxPlayers: Int, cost: Int) {
    val viewModel = remember { ConfirmationViewModel(ConfirmationRepoImpl()) }
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    val uid = userViewModel.userRepo.getCurrentUserId()
    var name by remember { mutableStateOf("") }
    var replies by remember { mutableStateOf<List<ConfirmationModel>>(emptyList()) }

    // Fetches the latest replies from Firebase.
    fun refresh() = viewModel.getConfirmations(gameId) { _, _, list -> replies = list }

    LaunchedEffect(Unit) {
        userViewModel.getUserById(uid) { _, _, user -> name = user?.name ?: "" }
        refresh()
    }

    // Saves the reply, then reloads the list so the board updates.
    fun reply(status: String) = viewModel.setStatus(gameId, uid, name, status) { ok, message ->
        if (!ok) Toast.makeText(context, message, Toast.LENGTH_SHORT).show() else refresh()
    }

    ConfirmationContent(
        summary, maxPlayers, replies, uid, { reply("in") }, { reply("out") },
        // Opens the payments screen of this game.
        onPayments = { context.startActivity(Intent(context, PaymentsActivity::class.java).putExtra("gameId", gameId).putExtra("cost", cost)) },
        onBack = { (context as Activity).finish() }
    )
}

// Layout only: game summary, progress, IN and OUT buttons, and the list of replies.
@Composable
fun ConfirmationContent(
    summary: String, maxPlayers: Int, replies: List<ConfirmationModel>, myUid: String,
    onIn: () -> Unit, onOut: () -> Unit, onPayments: () -> Unit, onBack: () -> Unit
) {
    val confirmed = replies.count { it.status == "in" }
    val spotsLeft = (maxPlayers - confirmed).coerceAtLeast(0)
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(14.dp)
        ) {
            Text("Confirmation Board", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(PitchDeep).padding(18.dp), Arrangement.spacedBy(8.dp)) {
                Text(summary, color = Color.White)
                Text("$confirmed / $maxPlayers", color = Gold, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                LinearProgressIndicator({ (confirmed.toFloat() / maxPlayers).coerceIn(0f, 1f) }, Modifier.fillMaxWidth(), color = Gold, trackColor = Color.White.copy(0.25f))
                Text("$confirmed of $maxPlayers confirmed, $spotsLeft spots left", color = Color.White)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
                Button(onIn, Modifier.weight(1f)) { Text("I am IN") }
                OutlinedButton(onOut, Modifier.weight(1f)) { Text("I am OUT") }
            }
            OutlinedButton(onPayments, Modifier.fillMaxWidth()) { Text("Payments") }
            replies.forEach { r ->
                val isIn = r.status == "in"
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(if (isIn) PitchGreen else Color(0xFFE53935)), Alignment.Center) {
                        Text(r.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(if (r.uid == myUid) "${r.name} (you)" else r.name, Modifier.weight(1f))
                    Text(if (isIn) "IN" else "OUT", color = if (isIn) PitchGreen else Color(0xFFE53935), fontWeight = FontWeight.Bold)
                }
                HorizontalDivider()
            }
            OutlinedButton(onBack, Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConfirmationPreview() {
    TurfMateTheme {
        ConfirmationContent(
            "2026-12-27 at 7:00 AM, KickOff Futsal", 12,
            listOf(ConfirmationModel("1", "Ramesh", "in"), ConfirmationModel("2", "Suresh", "in"), ConfirmationModel("3", "Ram", "out")),
            "1", {}, {}, {}, {}
        )
    }
}