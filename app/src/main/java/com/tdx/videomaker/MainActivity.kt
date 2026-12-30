package com.tdx.videomaker

import android.content.ContentValues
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
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SPACE_URL = "https://actioneditor-action-editor-studio.hf.space"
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
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var prompt by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var seconds by remember { mutableFloatStateOf(5f) }
    var agreed by remember { mutableStateOf(false) }
    var working by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("TDX is ready. Choose a prompt and start a short free video test.") }\n    var pausedJobId by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Violet)) {
        Column(
            Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Brush.linearGradient(listOf(Violet, Color(0xFF22D3EE))), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                    Text("TDX", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("TDX AI VIDEO MAKER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                    Text("FREE ZERO-GPU VIDEO", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF28204B), Color(0xFF111827))), RoundedCornerShape(22.dp)).padding(18.dp)) {
                Text("MAKE YOUR VIDEO", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("TDX sends your prompt directly to the public Hugging Face video studio. Paid AI APIs are not used.", color = Muted, fontSize = 13.sp)
            }
            Text("VIDEO PROMPT", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            OutlinedTextField(
                value = prompt, onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth().height(140.dp),
                placeholder = { Text("Example: A cinematic shot of a futuristic city at sunrise, flying cars, realistic lighting...") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF34394D),
                    focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted
                )
            )
            Text("VIDEO LENGTH: ${seconds.toInt()} SECONDS", color = Color.White, fontWeight = FontWeight.Bold)
            Slider(value = seconds, onValueChange = { seconds = it }, valueRange = 5f..30f, steps = 4)
            Text("5–30 seconds per request. Longer films need separate scenes and more free GPU time.", color = Muted, fontSize = 11.sp)
            OutlinedTextField(
                value = token, onValueChange = { token = it.trim() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Hugging Face token (optional)") },
                placeholder = { Text("hf_… — Read permission only") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF34394D),
                    focusedLabelColor = Violet, unfocusedLabelColor = Muted
                )
            )
            Text("Without a token, the studio may allow only limited shared anonymous GPU time. With your own free-account Read token, GPU minutes are used from your Hugging Face account (free accounts have a daily limit). The token is kept only in app memory for this session and sent directly to Hugging Face, never to TDX servers. Never paste it into chat.", color = Muted, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = agreed, onCheckedChange = { agreed = it }, colors = CheckboxDefaults.colors(checkedColor = Violet))
                Text("I understand this uses limited free GPU time and is not unlimited.", color = Color.White, fontSize = 12.sp)
            }
            Button(
                enabled = !working && prompt.isNotBlank() && agreed,
                onClick = {
                    working = true
                    status = "Connecting to the free video studio..."
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            try {
                                val resultUrl = generateVideo(prompt.trim(), seconds.toInt(), token.ifBlank { null })
                                val saved = saveVideo(context, resultUrl, token.ifBlank { null })
                                "VIDEO SAVED: $saved"
                            } catch (e: Exception) {
                                "Video was not completed: ${e.message ?: "unknown error"}. No paid API was called."
                            }
                        }
                        status = result
                        working = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet)
            ) {
                if (working) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("GENERATING VIDEO...")
                } else {
                    Text(if (pausedJobId.isBlank()) "GENERATE FREE VIDEO" else "RESUME FREE VIDEO", fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("GENERATION STATUS", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(status, color = Muted, fontSize = 13.sp)
            }
            Text("Free GPU quota and queue availability are controlled by Hugging Face. A free account currently has a daily GPU-minute limit; unlimited free generation cannot be promised. TDX does not use paid inference APIs.", color = Muted, fontSize = 11.sp)
        }
    }
}

private fun auth(token: String?): String? = token?.takeIf { it.startsWith("hf_") }?.let { "Bearer $it" }

private fun HttpURLConnection.addHfAuth(token: String?) {
    auth(token)?.let {
        // ZeroGPU uses X-HF-Authorization for GPU attribution. The Space's
        // API also reads Authorization for bucket ownership and saved results.
        setRequestProperty("X-HF-Authorization", it)
        setRequestProperty("Authorization", it)
    }
}

private fun requestJson(path: String, payload: JSONObject, token: String?): JSONObject {
    val connection = (URL("$SPACE_URL$path").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 20_000
        readTimeout = 300_000
        doOutput = true
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Accept", "application/json")
        addHfAuth(token)
    }
    try {
        connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (code !in 200..299) throw IllegalStateException("Studio HTTP $code: ${body.take(500)}")
        return JSONObject(body)
    } finally {
        connection.disconnect()
    }
}

private fun awaitGradio(endpoint: String, eventId: String, token: String?): JSONArray {
    val connection = (URL("$SPACE_URL/gradio_api/call/$endpoint/$eventId").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 20_000
        readTimeout = 300_000
        setRequestProperty("Accept", "text/event-stream")
        addHfAuth(token)
    }
    try {
        val code = connection.responseCode
        if (code !in 200..299) {
            val body = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            throw IllegalStateException("Studio result HTTP $code: ${body.take(400)}")
        }
        var event = ""
        connection.inputStream.bufferedReader().useLines { lines ->
            lines.forEach { line ->
                if (line.startsWith("event:")) event = line.substringAfter(":").trim()
                if (line.startsWith("data:")) {
                    val data = line.substringAfter(":").trim()
                    if (event == "error") throw IllegalStateException("Studio error: $data")
                    if (event == "complete") return JSONArray(data)
                }
            }
        }
        throw IllegalStateException("Studio closed the job without a complete result.")
    } finally {
        connection.disconnect()
    }
}

private fun callGradio(endpoint: String, data: JSONArray, token: String?): JSONArray {
    val submitted = requestJson("/gradio_api/call/$endpoint", JSONObject().put("data", data), token)
    val eventId = submitted.optString("event_id")
    if (eventId.isBlank()) throw IllegalStateException("Studio did not return a job event ID.")
    return awaitGradio(endpoint, eventId, token)
}

private fun generateVideo(prompt: String, seconds: Int, token: String?, resumeJobId: String? = null, onJobCreated: (String) -> Unit = {}): String {
    if (token != null && !token.startsWith("hf_")) throw IllegalArgumentException("Hugging Face token format is invalid.")

    // Confirmed by this Space's /gradio_api/info and app.py:
    // /start(kind, params) creates a job; /step(job) performs at most one GPU call.
    // Use the documented fast Wan 2.2 TI2V 5B option and the UI's Landscape 480p.
    val params = JSONObject()
        .put("prompt", prompt)
        .put("model", "Fast")
        .put("size", "Landscape 480p")
        .put("seconds", seconds)
        .put("piece", "5 s")
        .put("seed", 1)
        .put("budget", 5)

    var job = resumeJobId.orEmpty()
    var lastStatus = "Resuming saved video job."
    if (job.isBlank()) {
        val startResult = callGradio("start", JSONArray().put("video").put(params), token)
        val start = startResult.optJSONObject(0)
                ?: throw IllegalStateException("Studio returned an unreadable /start result: ${startResult.toString().take(400)}")
        if (start.optBoolean("refused")) {
            throw IllegalStateException(start.optString("status", "Studio refused the job."))
        }
        job = start.optString("job")
        if (job.isBlank()) {
            throw IllegalStateException("Studio /start result did not include a job ID: ${start.toString().take(400)}")
        }
        onJobCreated(job)
        lastStatus = start.optString("status", "Video job started.")
    }
    repeat(240) {
        val stepResult = callGradio("step", JSONArray().put(job), token)
        val state = stepResult.optJSONObject(0)
                ?: throw IllegalStateException("Studio returned an unreadable /step result: ${stepResult.toString().take(400)}")
        lastStatus = state.optString("status", lastStatus)
        if (state.optBoolean("save_blocked")) {
            throw IllegalStateException(state.optString("status", "Saving is blocked; stop or retry after storage is available."))
        }

        val files = state.optJSONArray("files")
        if (state.optBoolean("done")) {
            if (files != null) {
                for (i in 0 until files.length()) {
                    val item = files.opt(i)
                    val raw = when (item) {
                        is JSONObject -> item.optString("url", item.optString("path", item.optString("name")))
                        is String -> item
                        else -> ""
                    }
                    if (raw.isNotBlank() && (raw.contains(".mp4") || raw.contains("file="))) {
                        return if (raw.startsWith("http://") || raw.startsWith("https://")) raw
                        else "${SPACE_URL.trimEnd('/')}/${raw.trimStart('/')}"
                    }
                }
            }
            throw IllegalStateException("Job ended but the API did not return an MP4 link. $lastStatus")
        }
        if (state.optBoolean("paused")) {
            throw IllegalStateException("Free GPU quota is paused/exhausted. Your finished pieces remain with the provider. Job ID: $job. After Hugging Face quota becomes available, tap RESUME FREE VIDEO. $lastStatus")
        }
        Thread.sleep(1500)
    }
    throw IllegalStateException("Generation is still running or queued. Last provider status: $lastStatus")
}

private fun saveVideo(context: android.content.Context, fileUrl: String, token: String?): String {
    val connection = (URL(fileUrl).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 20_000
        readTimeout = 180_000
        addHfAuth(token)
    }
    try {
        val code = connection.responseCode
        if (code !in 200..299) throw IllegalStateException("MP4 download failed (HTTP $code).")
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val name = "TDX_Video_$stamp.mp4"
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, name)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/TDX")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create a video file in Movies/TDX.")
            context.contentResolver.openOutputStream(uri)?.use { output ->
                connection.inputStream.use { input -> input.copyTo(output) }
            } ?: throw IllegalStateException("Could not write the MP4 file.")
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            return "Movies/TDX/$name"
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                ?: throw IllegalStateException("Phone storage is unavailable.")
            val file = java.io.File(dir, name)
            connection.inputStream.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
            return file.absolutePath
        }
    } finally {
        connection.disconnect()
    }
}
