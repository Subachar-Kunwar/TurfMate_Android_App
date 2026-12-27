package com.example.turfmate.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.turfmate.model.GameModel
import com.example.turfmate.repo.GameRepoImpl
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.GameViewModel

// Screen that lists all games saved in Firebase.
class GamesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TurfMateTheme { GamesBody() } }
    }
}

// Loads the games from Firebase when the screen opens and passes them to the layout.
@Composable
fun GamesBody() {
    val gameViewModel = remember { GameViewModel(GameRepoImpl()) }
    val context = LocalContext.current
    var games by remember { mutableStateOf<List<GameModel>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        gameViewModel.getAllGames { _, _, result ->
            games = result
            loading = false
        }
    }
    // Opens the confirmation board of the tapped game, passing its details.
    GamesContent(
        games, loading,
        onOpen = { g ->
            context.startActivity(
                Intent(context, ConfirmationActivity::class.java)
                    .putExtra("gameId", g.id).putExtra("date", g.date).putExtra("time", g.time)
                    .putExtra("venue", g.venue).putExtra("maxPlayers", g.maxPlayers).putExtra("cost", g.costPerPlayer)
            )
        },
        onBack = { (context as Activity).finish() }
    )
}

// Layout only: a title, a loading or empty message, or one card per game.
@Composable
fun GamesContent(games: List<GameModel>, loading: Boolean, onOpen: (GameModel) -> Unit, onBack: () -> Unit) {
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), Arrangement.spacedBy(12.dp)) {
            Text("Games", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            when {
                loading -> CircularProgressIndicator()
                games.isEmpty() -> Text("No games yet.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    items(games) { GameCard(it, onOpen) }
                }
            }
            OutlinedButton(onBack, Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}

// One game shown as a card with date, time, venue, player count and cost.
@Composable
private fun GameCard(game: GameModel, onOpen: (GameModel) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onOpen(game) }, colors = CardDefaults.cardColors(Color.White)) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
            Text("${game.date} at ${game.time}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(game.venue)
            Text("${game.maxPlayers} players, Rs. ${game.costPerPlayer} each", color = MaterialTheme.colorScheme.primary)
            if (game.notes.isNotBlank()) Text(game.notes)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GamesPreview() {
    TurfMateTheme {
        GamesContent(
            listOf(
                GameModel(date = "2026-12-27", time = "7:00 AM", venue = "KickOff Futsal, Baluwatar", costPerPlayer = 150),
                GameModel(date = "2026-12-20", time = "6:00 PM", venue = "Dhumbarahi Arena", maxPlayers = 10, costPerPlayer = 200, notes = "Bring bibs")
            ), false, {}, {}
        )
    }
}