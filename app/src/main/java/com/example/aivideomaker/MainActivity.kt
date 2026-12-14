package com.example.aivideomaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090B18)
private val Panel = Color(0xFF171A30)
private val Purple = Color(0xFF9270FF)
private val Cyan = Color(0xFF54D6E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VideoMakerScreen() }
    }
}

@Composable
fun VideoMakerScreen() {
    var prompt by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Реализм") }
    var status by remember { mutableStateOf("Опиши видео — и подготовь его к генерации.") }
    val styles = listOf("Реализм", "Аниме", "3D", "Кинематографично")
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF171332), Night, Color(0xFF080D19)))
        )) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("🎬 AI VIDEO MAKER", color = Color.White, fontWeight = FontWeight.Black, fontSize = 23.sp)
                Text("Создавай видео из своих идей", color = Color.LightGray)
                Text("Твоя идея — твоё видео", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ОПИСАНИЕ ВИДЕО", color = Cyan, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = prompt, onValueChange = { prompt = it },
                            modifier = Modifier.fillMaxWidth().height(145.dp),
                            placeholder = { Text("Например: футуристический город на закате...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = Purple, unfocusedBorderColor = Color.Gray
                            )
                        )
                        Text("ВЫБЕРИ СТИЛЬ", color = Cyan, fontWeight = FontWeight.Bold)
                        styles.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = style == item, onClick = { style = item })
                                Text(item, color = Color.White)
                            }
                        }
                        Button(onClick = {
                            status = if (prompt.isBlank()) "Сначала напиши описание видео."
                            else "Интерфейс работает. Для генерации настоящего видео нужно подключить сервер и видеогенератор."
                        }, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                            Icon(Icons.Default.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Создать видео")
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("СТАТУС", color = Cyan, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(status, color = Color.White)
                    }
                }
                Text("Версия 1.0 • Android", color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}
