package com.example.turfmate.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.turfmate.repo.UserRepoImpl
import com.example.turfmate.ui.theme.TurfMateTheme
import com.example.turfmate.viewmodel.UserViewModel
import androidx.compose.ui.tooling.preview.Preview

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
    DashboardContent(name, role)
}

@Composable
fun DashboardContent(name: String, role: String) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(12.dp)
        ) {
            Brand()
            Text("Hi, $name · ${role.replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.titleMedium)
            Section("Next Match", "Saturday · 7:00 AM", "KickOff Futsal, Baluwatar", "10 of 12 confirmed", "Rs. 150 per player") {
                LinearProgressIndicator({ 10f / 12f }, Modifier.fillMaxWidth())
            }
            Section("Live Activity", "Ramesh confirmed IN", "Suresh confirmed IN", "Bikash dropped out", "Anil paid Rs. 150")
            Section("Payment Health", "Rs. 1,200 collected", "Rs. 600 pending", "Rs. 0 overdue")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    TurfMateTheme { DashboardContent("Subs", "organizer") }
}

@Composable
private fun Section(title: String, vararg lines: String, extra: @Composable () -> Unit = {}) =
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            lines.forEach { Text(it) }
            extra()
        }
    }