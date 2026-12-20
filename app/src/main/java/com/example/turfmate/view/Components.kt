package com.example.turfmate.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.turfmate.ui.theme.Gold
import com.example.turfmate.ui.theme.PitchGreen
import com.example.turfmate.ui.theme.TurfMateTheme

@Composable
fun Brand() = Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Row {
        Text("Turf", color = PitchGreen, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        Text("Mate", color = Gold, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
    }
    Text("Play. Split. Settle.")
}

@Composable
fun RolePicker(selected: String, onSelect: (String) -> Unit) =
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("organizer", "player", "substitute").forEach {
            FilterChip(selected == it, { onSelect(it) }, { Text(it.replaceFirstChar { c -> c.uppercase() }) })
        }
    }

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, secret: Boolean = false) =
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None
    )

@Preview(showBackground = true)
@Composable
fun ComponentsPreview() {
    TurfMateTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Brand()
            RolePicker("player") {}
            Field("", {}, "Email")
        }
    }
}