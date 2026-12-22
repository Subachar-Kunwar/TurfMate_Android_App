package com.example.turfmate.view

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.turfmate.repo.GameRepoImpl
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchDeep
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.GameViewModel

class CreateGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TurfMateTheme { CreateGameBody() } }
    }
}

data class GameForm(
    val date: String = "", val time: String = "7:00 AM", val venue: String = "",
    val players: String = "12", val cost: String = "150", val notes: String = ""
)

@Composable
fun CreateGameBody() {
    val gameViewModel = remember { GameViewModel(GameRepoImpl()) }
    val context = LocalContext.current
    var form by remember { mutableStateOf(GameForm()) }

    CreateGameContent(
        form, { form = it },
        onSubmit = {
            gameViewModel.createGame(form.date, form.time, form.venue, form.players, form.cost, form.notes) { ok, message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                if (ok) (context as Activity).finish()
            }
        },
        onCancel = { (context as Activity).finish() }
    )
}

private val Times = listOf("6:00 AM", "7:00 AM", "8:00 AM", "5:00 PM", "6:00 PM", "7:00 PM")

@Composable
fun CreateGameContent(form: GameForm, onChange: (GameForm) -> Unit, onSubmit: () -> Unit, onCancel: () -> Unit) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            Arrangement.spacedBy(12.dp)
        ) {
            Text("Create Game", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            Text("1. When", fontWeight = FontWeight.Bold)
            Field(form.date, { onChange(form.copy(date = it)) }, "Date (YYYY-MM-DD)")
            Times.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { t -> FilterChip(form.time == t, { onChange(form.copy(time = t)) }, { Text(t) }) }
                }
            }

            Text("2. Where", fontWeight = FontWeight.Bold)
            Field(form.venue, { onChange(form.copy(venue = it)) }, "Venue")

            Text("3. Details", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { Field(form.players, { onChange(form.copy(players = it)) }, "Players") }
                Box(Modifier.weight(1f)) { Field(form.cost, { onChange(form.copy(cost = it)) }, "Cost (Rs.)") }
            }
            Field(form.notes, { onChange(form.copy(notes = it)) }, "Notes (optional)")

            Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(PitchDeep).padding(16.dp), Arrangement.spacedBy(6.dp)) {
                Text("LIVE PREVIEW", color = Gold, fontWeight = FontWeight.Bold)
                listOf(
                    "Date" to form.date.ifBlank { "Not set yet" },
                    "Time" to form.time,
                    "Venue" to form.venue.ifBlank { "Not set yet" },
                    "Players" to "${form.players} players",
                    "Cost" to "Rs. ${form.cost} each"
                ).forEach { (label, value) ->
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text(label, color = Color.White.copy(0.7f))
                        Text(value, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onCancel, Modifier.weight(1f)) { Text("Cancel") }
                Button(onSubmit, Modifier.weight(1f)) { Text("Create") }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateGamePreview() {
    TurfMateTheme { CreateGameContent(GameForm("2026-12-27", "7:00 AM", "KickOff Futsal"), {}, {}, {}) }
}