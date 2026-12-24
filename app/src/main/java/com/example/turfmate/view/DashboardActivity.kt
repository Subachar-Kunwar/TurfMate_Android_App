package com.example.turfmate.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.sp
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchDeep
import com.example.turfmate.ui.theme.PitchGreen
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.UserViewModel

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TurfMateTheme { DashboardBody() } }
    }
}

@Composable
fun DashboardBody() {
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        userViewModel.getUserById(userViewModel.userRepo.getCurrentUserId()) { _, _, user ->
            name = user?.name ?: ""
            role = user?.role ?: ""
        }
    }
    val context = LocalContext.current
    DashboardContent(
        name, role,
        onCreateGame = { context.startActivity(Intent(context, CreateGameActivity::class.java)) },
        onOpenGames = { context.startActivity(Intent(context, GamesActivity::class.java)) },
        onOpenProfile = { context.startActivity(Intent(context, ProfileActivity::class.java)) }
    )
}

private val Players = listOf("RT", "ST", "BK", "HD", "AN", "DP", "KR", "NB", "PR", "SN", "--", "--")
private val Activity = listOf(
    Triple(PitchGreen, "Ramesh confirmed IN", "2 min ago"),
    Triple(PitchGreen, "Suresh confirmed IN", "8 min ago"),
    Triple(Gold, "Bikash dropped out", "15 min ago"),
    Triple(Color(0xFF1E6FD9), "Substitute request sent to Hari", "14 min ago"),
    Triple(PitchGreen, "Anil paid Rs. 150", "22 min ago")
)

@Composable
fun DashboardContent(name: String, role: String, onCreateGame: () -> Unit = {}, onOpenGames: () -> Unit = {}, onOpenProfile: () -> Unit = {}) {
    val canManage = role == "organizer" || role == "admin"
    val initials = name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase()
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Row {
                    Text("Turf", color = PitchGreen, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Mate", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
                Circle(36, PitchGreen, Modifier.clickable { onOpenProfile() }) { Text(initials.ifEmpty { "?" }, color = Color.White, fontWeight = FontWeight.Bold) }
            }
            Text("Hi, $name · ${role.replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.titleMedium)
            if (canManage) Button(onCreateGame, Modifier.fillMaxWidth()) { Text("Create Game") }

            Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(PitchDeep).padding(20.dp), Arrangement.spacedBy(10.dp)) {
                Text("NEXT MATCH", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Saturday · 7:00 AM", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text("KickOff Futsal, Baluwatar", color = Color.White)
                Players.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { p ->
                            if (p == "--") Circle(34, Color.Transparent, Modifier.border(1.dp, Color.White.copy(0.5f), CircleShape)) { Text("--", color = Color.White, fontSize = 11.sp) }
                            else Circle(34, PitchGreen, Modifier.border(1.dp, Color.White.copy(0.6f), CircleShape)) { Text(p, color = Color.White, fontSize = 11.sp) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("10 of 12 confirmed", color = Color.White, fontSize = 13.sp)
                    Text("83%", color = Color.White, fontSize = 13.sp)
                }
                LinearProgressIndicator({ 0.83f }, Modifier.fillMaxWidth(), color = Gold, trackColor = Color.White.copy(0.25f))
                Text("Rs. 150 per player", color = Gold, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onOpenGames, colors = ButtonDefaults.buttonColors(Color.White, PitchDeep)) { Text("View Game") }
                    if (canManage) OutlinedButton({}, border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)) { Text("Edit Game", color = Color.White) }
                }
            }

            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(Color.White)) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(10.dp)) {
                    Text("Live Activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Activity.forEachIndexed { i, (color, text, time) ->
                        if (i > 0) HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                            Text(text, Modifier.weight(1f))
                            Text(time, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(Color.White)) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(10.dp)) {
                    Text("Payment Health", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    PayRow("OK", PitchGreen, "Rs. 1,200 collected")
                    HorizontalDivider()
                    PayRow("..", Gold, "Rs. 600 pending")
                    HorizontalDivider()
                    PayRow("!", Color(0xFFE53935), "Rs. 0 overdue")
                    if (canManage) Button({}, Modifier.fillMaxWidth()) { Text("Send Reminders") }
                }
            }
        }
    }
}

@Composable
private fun Circle(size: Int, fill: Color, modifier: Modifier = Modifier, content: @Composable () -> Unit) =
    Box(modifier.size(size.dp).clip(CircleShape).background(fill), Alignment.Center) { content() }

@Composable
private fun PayRow(symbol: String, color: Color, text: String) =
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Circle(32, color) { Text(symbol, color = Color.White, fontWeight = FontWeight.Bold) }
        Text(text)
    }

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    TurfMateTheme { DashboardContent("Ramesh Kumar", "organizer") }
}