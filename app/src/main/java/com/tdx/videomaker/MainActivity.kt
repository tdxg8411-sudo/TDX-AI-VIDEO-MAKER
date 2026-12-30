package com.tdx.videomaker

import android.os.Bundle
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val HEALTH_URL = "https://tdx-ai-video-api.tdxg8411.workers.dev/health"
private const val FREE_STUDIO_URL = "https://huggingface.co/spaces/actioneditor/action-editor-studio"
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
    val clipboard = LocalClipboardManager.current
    var prompt by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Free mode is selected. Check the service to see whether a verified free AI provider is ready.") }

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Violet)) {
        Column(
            Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Brush.linearGradient(listOf(Violet, Color(0xFF22D3EE))), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                    Text("TDX", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("TDX AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                    Text("VIDEO MAKER  •  STUDIO", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF28204B), Color(0xFF111827))),
                    RoundedCornerShape(24.dp)
                ).padding(20.dp)
            ) {
                Text("YOUR IDEAS. CINEMA.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("Create your video idea here. TDX is configured for free-only service checks; paid generation is disabled.", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tag("FREE MODE")
                    Tag("NO PAID API")
                    Tag("TDX STUDIO")
                }
            }
            Text("VIDEO IDEA", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Describe your video", color = Color.White, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth().height(155.dp),
                placeholder = { Text("Example: A futuristic city at sunrise, cinematic camera movement, realistic lighting...") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF34394D),
                    focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted
                )
            )
            Button(
                enabled = !checking,
                onClick = {
                    checking = true
                    status = "Checking TDX free service..."
                    scope.launch {
                        status = withContext(Dispatchers.IO) { checkFreeService() }
                        checking = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet)
            ) {
                if (checking) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("CHECKING SERVICE...")
                } else {
                    Text("CHECK FREE AI SERVICE", fontWeight = FontWeight.Bold)
                }
            }
            Button(
                enabled = prompt.isNotBlank(),
                onClick = {
                    clipboard.setText(AnnotatedString(prompt.trim()))
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(FREE_STUDIO_URL))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
            ) {
                Text("COPY IDEA & OPEN FREE STUDIO", fontWeight = FontWeight.Bold)
            }
            Text(
                "Copies your idea to the clipboard, then opens the separate Hugging Face studio in your browser. Paste your idea there. Free quota depends on your account and service availability. TDX does not send a paid token or make payments.",
                color = Muted, fontSize = 11.sp
            )
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("SERVICE STATUS", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(status, color = Muted, fontSize = 13.sp)
            }
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("FREE MODE SAFETY", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text(
                    "Paid AI APIs and automatic payments are disabled. Real text-to-video, image-to-video, MP4 export, long-movie rendering and generation history will be enabled only after a free provider passes a real video-output test. No access code or Hugging Face token is needed for this service check.",
                    color = Muted, fontSize = 12.sp
                )
            }
            Text("TDX • Creative studio", color = Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

private fun checkFreeService(): String {
    val connection = (URL(HEALTH_URL).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15_000
        readTimeout = 15_000
        setRequestProperty("Accept", "application/json")
    }
    try {
        val code = connection.responseCode
        val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (code !in 200..299) return "TDX service returned HTTP $code. Please try again later."
        val data = JSONObject(body)
        val ready = data.optBoolean("freeProviderConfigured", false)
        return if (ready) {
            "The backend reports a free provider is configured. Generation still needs an end-to-end MP4 test before it can be marked ready."
        } else {
            "TDX service is online, but a verified free AI video provider is not connected yet. Video generation is not available. Paid APIs remain disabled."
        }
    } catch (e: Exception) {
        return "Could not reach the TDX service: ${e.message ?: "network error"}. Check your internet and try again."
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
