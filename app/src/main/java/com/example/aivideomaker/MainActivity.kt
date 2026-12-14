package com.example.aivideomaker

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("ai_video_prefs", Context.MODE_PRIVATE) }

    var apiKey by remember { mutableStateOf(prefs.getString("hf_token", "") ?: "") }
    var prompt by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Реализм") }
    var status by remember { mutableStateOf("Вставь токен Hugging Face, опиши видео и нажми «Создать видео».") }
    var isLoading by remember { mutableStateOf(false) }
    var generatedVideoFile by remember { mutableStateOf<File?>(null) }

    val styles = listOf("Реализм", "Аниме", "3D", "Кинематографично")

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Night,
            surface = Panel,
            primary = Purple,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF171332), Night, Color(0xFF080D19))))
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("🎬 AI VIDEO MAKER", color = Color.White, fontWeight = FontWeight.Black, fontSize = 23.sp)
                Text("Создавай ИИ-видео из своих идей", color = Color.LightGray)

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("КЛЮЧ ДОСТУПА (HUGGING FACE TOKEN)", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = {
                                apiKey = it
                                prefs.edit().putString("hf_token", it.trim()).apply()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            placeholder = { Text("hf_xxxxxxxxxxxxxxxxxxxx") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Purple,
                                unfocusedBorderColor = Color.Gray
                            )
                        )

                        Text("ОПИСАНИЕ ВИДЕО", color = Cyan, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            modifier = Modifier.fillMaxWidth().height(125.dp),
                            placeholder = { Text("Например: футуристический город на закате, летающие машины...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Purple,
                                unfocusedBorderColor = Color.Gray
                            )
                        )

                        Text("ВЫБЕРИ СТИЛЬ", color = Cyan, fontWeight = FontWeight.Bold)
                        styles.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = style == item, onClick = { style = item })
                                Text(item, color = Color.White)
                            }
                        }
                        Button(
                            onClick = {
                                when {
                                    apiKey.isBlank() -> status = "Сначала вставь токен Hugging Face (начинается с hf_)."
                                    prompt.isBlank() -> status = "Сначала напиши описание видео."
                                    else -> {
                                        isLoading = true
                                        generatedVideoFile = null
                                        status = "Отправляем запрос в нейросеть... Генерация занимает 30–90 секунд."
                                        scope.launch {
                                            val result = generateVideoFromApi(context, apiKey.trim(), prompt.trim(), style)
                                            isLoading = false
                                            result.onSuccess { file ->
                                                generatedVideoFile = file
                                                status = "Готово! Видео создано. Посмотри его ниже или сохрани в галерею."
                                            }.onFailure { err ->
                                                status = "Ошибка генерации: ${err.message}"
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Генерируем видео...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Создать видео")
                            }
                        }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("СТАТУС", color = Cyan, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(status, color = Color.White)
                    }
                }

                generatedVideoFile?.let { videoFile ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("РЕЗУЛЬТАТ", color = Cyan, fontWeight = FontWeight.Bold)
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val controller = MediaController(ctx)
                                        controller.setAnchorView(this)
                                        setMediaController(controller)
                                        setVideoURI(Uri.fromFile(videoFile))
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            start()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(14.dp))
                            )
                            Button(
                                onClick = {
                                    val saved = saveVideoToGallery(context, videoFile)
                                    status = if (saved) "Видео сохранено в Галерею (Movies / AI Video Maker)!" else "Не удалось сохранить видео."
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night)
                            ) {
                                Icon(Icons.Default.Download, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Сохранить в галерею", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Text("Версия 2.0 • Android • AI Powered", color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

private suspend fun generateVideoFromApi(context: Context, token: String, userPrompt: String, style: String): Result<File> = withContext(Dispatchers.IO) {
    try {
        val styleSuffix = when (style) {
            "Реализм" -> "photorealistic, ultra detailed, natural lighting, 4k"
            "Аниме" -> "anime style, vibrant colors, studio ghibli aesthetic, smooth animation"
            "3D" -> "3D Pixar style render, unreal engine 5, volumetric lighting"
            "Кинематографично" -> "cinematic movie shot, dramatic lighting, anamorphic lens, film grain"
            else -> ""
        }
        val apiUrl = "https://" + "router.huggingface.co/hf-inference/models/Wan-AI/Wan2.1-T2V-1.3B"
        val client = OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS).readTimeout(180, TimeUnit.SECONDS).build()
        val jsonBody = JSONObject().apply { put("inputs", "$userPrompt, $styleSuffix") }.toString()
        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Content-Type", "application/json")
            .post(jsonBody.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val contentType = response.header("Content-Type") ?: ""
            if (!response.isSuccessful) {
                val errText = response.body?.string() ?: "Код ${response.code}"
                return@withContext Result.failure(Exception("Сервер вернул ${response.code}: $errText"))
            }
            if (contentType.contains("application/json")) {
                val msg = response.body?.string() ?: "Неизвестный ответ"
                return@withContext Result.failure(Exception("Модель загружается или недоступна: $msg"))
            }
            val bytes = response.body?.bytes() ?: return@withContext Result.failure(Exception("Пустой ответ от сервера"))
            val outFile = File(context.cacheDir, "ai_video_${System.currentTimeMillis()}.mp4")
            FileOutputStream(outFile).use { it.write(bytes) }
            Result.success(outFile)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}

private fun saveVideoToGallery(context: Context, sourceFile: File): Boolean {
    return try {
        val fileName = "AI_Video_${System.currentTimeMillis()}.mp4"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AI Video Maker")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return false
        resolver.openOutputStream(uri)?.use { out -> sourceFile.inputStream().use { input -> input.copyTo(out) } }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
        true
    } catch (e: Exception) {
        false
    }
}
