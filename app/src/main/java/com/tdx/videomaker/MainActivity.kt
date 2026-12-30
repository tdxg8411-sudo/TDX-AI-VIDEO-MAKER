package com.tdx.videomaker

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private const val VIDEO_API_URL = "https://tdx-ai-video-api.tdxg8411.workers.dev/v1/generations"
private val Ink = Color(0xFF090B14)
private val Panel = Color(0xFF171B2A)
private val Violet = Color(0xFF8B5CF6)
private val Muted = Color(0xFFA6AEC4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TdxApp() }
    }
}

@Composable
fun TdxApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var prompt by remember { mutableStateOf("") }
    var accessCode by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("FREE MODE: Paid video generation is disabled. Free AI provider is not ready yet.") }
    var savedVideo by remember { mutableStateOf<Uri?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Violet)) {
        Column(
            Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Brush.linearGradient(listOf(Violet, Color(0xFF22D3EE))), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Text("TDX", color = Color.White, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("TDX AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("VIDEO MAKER  •  STUDIO", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF28204B), Color(0xFF111827))), RoundedCornerShape(24.dp)).padding(20.dp)) {
                Text("YOUR IDEAS. CINEMA.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("Free mode. Paid AI generation is switched off while a free provider is being prepared.", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tag("TEXT → VIDEO")
                    Tag("MP4 EXPORT")
                    Tag("CLOUD AI")
                }
            }
            Text("CREATE NEW VIDEO", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Describe your video", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    placeholder = { Text("A cinematic shot of a futuristic city at sunrise, flying camera, realistic lighting...") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF34394D),
                        focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted
                    )
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("APP ACCESS CODE", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = accessCode,
                    onValueChange = { accessCode = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    placeholder = { Text("Paste the APP_ACCESS_CODE you created in Cloudflare") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF34394D),
                        focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted
                    )
                )
                Text("Do not enter any Hugging Face token. Paid generation is disabled; an access code will not enable paid calls.", color = Muted, fontSize = 11.sp)
            }
            Button(
                enabled = !busy && prompt.isNotBlank() && accessCode.isNotBlank(),
                onClick = {
                    busy = true
                    savedVideo = null
                    status = "Checking the free TDX video service. Paid generation is disabled."
                    scope.launch {
                        try {
                            val uri = withContext(Dispatchers.IO) { generateAndSaveVideo(context, prompt.trim(), accessCode.trim()) }
                            savedVideo = uri
                            status = "Video received and saved as an MP4 in Movies/TDX AI Video Maker."
                        } catch (e: Exception) {
                            status = "Generation failed: ${e.message ?: "Unknown error"}"
                        } finally {
                            busy = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet)
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("GENERATING VIDEO...", fontWeight = FontWeight.Bold)
                } else {
                    Text("GENERATE & SAVE MP4", fontWeight = FontWeight.Bold)
                }
            }
            Text(status, color = Muted, fontSize = 12.sp)
            if (savedVideo != null) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(savedVideo, "video/mp4")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("PLAY GENERATED VIDEO") }
            }
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("FIRST CONNECTION BUILD", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text("FREE MODE SAFETY: Paid provider calls are blocked. A verified free AI video provider has not been connected yet, so real AI MP4 generation is not available in this build. Image-to-video, multi-scene movies, progress tracking and history are also not ready.", color = Muted, fontSize = 12.sp)
            }
            Text("TDX • Creative studio", color = Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

private fun generateAndSaveVideo(context: android.content.Context, prompt: String, accessCode: String): Uri {
    val connection = (URL(VIDEO_API_URL).openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 30_000
        readTimeout = 15 * 60 * 1000
        doOutput = true
        setRequestProperty("Authorization", "Bearer $accessCode")
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
        setRequestProperty("Accept", "video/mp4, application/json")
    }

    try {
        val body = JSONObject().put("prompt", prompt).toString()
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        if (code !in 200..299) {
            val errorText = try {
                (connection.errorStream ?: connection.inputStream).bufferedReader().use { it.readText() }
            } catch (_: Exception) { "HTTP $code" }
            throw IllegalStateException("Server returned HTTP $code: ${errorText.take(350)}")
        }
        val mime = connection.contentType.orEmpty()
        if (!mime.contains("video", ignoreCase = true) && !mime.contains("octet-stream", ignoreCase = true)) {
            val message = connection.inputStream.bufferedReader().use { it.readText() }
            throw IllegalStateException("Server did not return an MP4: ${message.take(350)}")
        }

        val filename = "TDX_Video_${System.currentTimeMillis()}.mp4"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, filename)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/TDX AI Video Maker")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create MP4 in device storage.")
            try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    connection.inputStream.use { input -> input.copyTo(output) }
                } ?: throw IllegalStateException("Could not open MP4 output stream.")
                val done = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
                context.contentResolver.update(uri, done, null, null)
                return uri
            } catch (e: Exception) {
                context.contentResolver.delete(uri, null, null)
                throw e
            }
        } else {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                ?: throw IllegalStateException("Device movie storage is unavailable.")
            if (!directory.exists()) directory.mkdirs()
            val file = File(directory, filename)
            file.outputStream().use { output ->
                connection.inputStream.use { input -> input.copyTo(output) }
            }
            return Uri.fromFile(file)
        }
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun Tag(label: String) {
    Box(Modifier.background(Color.White.copy(alpha = .10f), RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 7.dp)) {
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
