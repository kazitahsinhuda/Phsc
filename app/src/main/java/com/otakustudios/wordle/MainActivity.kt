package com.otakustudios.wordle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WordleGame() }
    }
}

@Composable
fun WordleGame() {
    val words = listOf("APPLE", "BRAVE", "CRANE", "PLANT", "HOUSE", "LIGHT", "WORLD", "MUSIC", "WATER", "DREAM")
    var level by remember { mutableIntStateOf(1) }
    var answer by remember { mutableStateOf(words.first()) }
    var entry by remember { mutableStateOf("") }
    var guesses by remember { mutableStateOf(listOf<String>()) }
    var message by remember { mutableStateOf("Guess the 5-letter word") }
    var done by remember { mutableStateOf(false) }
    val gold = Color(0xFFFDB813)
    MaterialTheme(colorScheme = darkColorScheme(primary = gold, background = Color(0xFF121315), surface = Color(0xFF202226))) {
        Column(Modifier.fillMaxSize().background(Color(0xFF121315)).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("WORDLE", color = gold, fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text("LEVEL $level", color = Color.White, fontWeight = FontWeight.Bold)
            Text(message, color = Color.LightGray, modifier = Modifier.padding(18.dp))
            repeat(6) { row ->
                Row(horizontalArrangement = Arrangement.Center) {
                    repeat(5) { col ->
                        val word = guesses.getOrNull(row)
                        val ch = word?.get(col)?.toString() ?: if (row == guesses.size && col < entry.length) entry[col].toString() else ""
                        val tile = when {
                            word == null -> Color(0xFF292D32)
                            word[col] == answer[col] -> Color(0xFF538D4E)
                            word[col] in answer -> Color(0xFFB59F3B)
                            else -> Color(0xFF3A3A3C)
                        }
                        Box(Modifier.padding(3.dp).size(48.dp).background(tile, RoundedCornerShape(5.dp)), contentAlignment = Alignment.Center) {
                            Text(ch, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(entry, color = Color.White, fontSize = 24.sp, letterSpacing = 4.sp)
            Spacer(Modifier.height(12.dp))
            ('A'..'Z').chunked(7).forEach { row ->
                Row(horizontalArrangement = Arrangement.Center) {
                    row.forEach { c ->
                        Text(c.toString(), color = Color.White, modifier = Modifier.padding(3.dp).background(Color(0xFF34383D), RoundedCornerShape(5.dp)).clickable { if (!done && entry.length < 5) entry += c }.padding(9.dp))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                Button(onClick = { entry = entry.dropLast(1) }, enabled = !done) { Text("⌫") }
                Button(onClick = {
                    if (entry.length != 5) message = "Enter 5 letters"
                    else if (entry !in words) message = "Try a word from the list"
                    else {
                        guesses = guesses + entry
                        if (entry == answer) { message = "Level cleared!"; done = true }
                        else if (guesses.size >= 5) { message = "Answer: $answer"; done = true }
                        else message = "Keep going!"
                        entry = ""
                    }
                }, enabled = !done) { Text("ENTER") }
                Button(onClick = { level++; answer = words[(level - 1) % words.size]; entry = ""; guesses = emptyList(); done = false; message = "Guess the 5-letter word" }) { Text("NEXT") }
            }
        }
    }
}
