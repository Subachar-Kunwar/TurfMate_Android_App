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
import com.example.turfmate.model.PaymentModel
import com.example.turfmate.repo.ConfirmationRepoImpl
import com.example.turfmate.repo.PaymentRepoImpl
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchDeep
import com.example.turfmate.ui.theme.PitchGreen
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.ConfirmationViewModel
import com.example.turfmate.viewmodel.PaymentViewModel
import com.example.turfmate.viewmodel.UserViewModel

// Screen showing who has paid for a game, with totals; organizers can change a player's status.
class PaymentsActivity : ComponentActivity() {
    // Reads the game id and cost sent from the confirmation board.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val gameId = intent.getStringExtra("gameId") ?: ""
        val cost = intent.getIntExtra("cost", 0)
        setContent { TurfMateTheme { PaymentsBody(gameId, cost) } }
    }
}

// One line of the payment list: a confirmed player and whether they have paid.
data class PaymentRow(val uid: String, val name: String, val paid: Boolean)

// Loads confirmed players, their payments and the user's role, then builds the rows.
@Composable
fun PaymentsBody(gameId: String, cost: Int) {
    val paymentViewModel = remember { PaymentViewModel(PaymentRepoImpl()) }
    val confirmationViewModel = remember { ConfirmationViewModel(ConfirmationRepoImpl()) }
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    var confirmed by remember { mutableStateOf<List<ConfirmationModel>>(emptyList()) }
    var payments by remember { mutableStateOf<List<PaymentModel>>(emptyList()) }
    var role by remember { mutableStateOf("") }

    // Fetches the latest payment records.
    fun refresh() = paymentViewModel.getPayments(gameId) { _, _, list -> payments = list }

    LaunchedEffect(Unit) {
        userViewModel.getUserById(userViewModel.userRepo.getCurrentUserId()) { _, _, user -> role = user?.role ?: "" }
        confirmationViewModel.getConfirmations(gameId) { _, _, list -> confirmed = list.filter { it.status == "in" } }
        refresh()
    }

    // Only players who replied IN owe money; anyone without a record is pending.
    val rows = confirmed.map { c -> PaymentRow(c.uid, c.name, payments.any { it.uid == c.uid && it.status == "paid" }) }

    PaymentsContent(
        rows, cost, canManage = role == "organizer" || role == "admin",
        // Flips one player between paid and pending, then reloads the list.
        onToggle = { row ->
            val status = if (row.paid) "pending" else "paid"
            paymentViewModel.setPayment(gameId, row.uid, row.name, cost, status) { ok, message ->
                if (ok) refresh() else Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        },
        onBack = { (context as Activity).finish() }
    )
}

// Layout only: totals card, then one row per confirmed player.
@Composable
fun PaymentsContent(rows: List<PaymentRow>, cost: Int, canManage: Boolean, onToggle: (PaymentRow) -> Unit, onBack: () -> Unit) {
    val paidCount = rows.count { it.paid }
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(14.dp)
        ) {
            Text("Payments", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(PitchDeep).padding(18.dp), Arrangement.spacedBy(6.dp)) {
                Text("Rs. $cost per player", color = Color.White)
                Text("Rs. ${paidCount * cost} collected", color = Gold, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text("Rs. ${(rows.size - paidCount) * cost} pending", color = Color.White)
            }
            if (rows.isEmpty()) Text("No confirmed players yet.")
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(PitchGreen), Alignment.Center) {
                        Text(row.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(row.name)
                        Text(if (row.paid) "PAID" else "PENDING", color = if (row.paid) PitchGreen else Color(0xFFB8860B), fontWeight = FontWeight.Bold)
                    }
                    if (canManage) TextButton({ onToggle(row) }) { Text(if (row.paid) "Undo" else "Mark paid") }
                }
                HorizontalDivider()
            }
            OutlinedButton(onBack, Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PaymentsPreview() {
    TurfMateTheme {
        PaymentsContent(listOf(PaymentRow("1", "Ramesh", true), PaymentRow("2", "Suresh", false), PaymentRow("3", "Anil", true)), 150, true, {}, {})
    }
}