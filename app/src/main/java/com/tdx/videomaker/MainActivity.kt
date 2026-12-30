package com.tdx.videomaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var mode by remember { mutableStateOf("VIDEO") }
    var prompt by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf("4K") }
    var duration by remember { mutableStateOf("15 seconds") }
    var notice by remember { mutableStateOf("AI generation service connection is required before rendering.") }

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Violet)) {
        Column(
            Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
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
                Text("Create AI videos and build a movie scene by scene.", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tag("TEXT → VIDEO")
                    Tag("PHOTO → VIDEO")
                    Tag("AI MOVIE")
                }
            }
            Text("CREATE NEW", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(5.dp)) {
                listOf("VIDEO", "MOVIE").forEach { item ->
                    Box(Modifier.weight(1f).background(if (mode == item) Violet else Color.Transparent, RoundedCornerShape(12.dp)).clickable { mode = item }.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                        Text(if (item == "VIDEO") "AI VIDEO" else "FULL MOVIE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(if (mode == "VIDEO") "Describe your video" else "Describe your movie story", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth().height(if (mode == "VIDEO") 140.dp else 180.dp), placeholder = { Text(if (mode == "VIDEO") "A cinematic shot of a futuristic city at sunrise..." else "Write your story, characters, scenes and ending...") }, shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF34394D), focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted))
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("OUTPUT QUALITY", color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("720p", "1080p", "4K").forEach { q ->
                        Box(Modifier.weight(1f).background(if (quality == q) Violet.copy(alpha = .25f) else Panel, RoundedCornerShape(12.dp)).clickable { quality = q }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) { Text(q, color = if (quality == q) Color.White else Muted, fontWeight = FontWeight.Bold) }
                    }
                }
                Text("4K export depends on the selected generation provider and its supported output.", color = Muted, fontSize = 11.sp)
            }
            if (mode == "VIDEO") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("VIDEO LENGTH", color = Color.White, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("5 seconds", "15 seconds", "30 seconds").forEach { d ->
                            Box(Modifier.weight(1f).background(if (duration == d) Color(0xFF26304A) else Panel, RoundedCornerShape(12.dp)).clickable { duration = d }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) { Text(d, color = Color.White, fontSize = 11.sp) }
                        }
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                    Text("MOVIE WORKFLOW", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Story → Script → Scene plan → Generate clips → Voice & music → Timeline edit → Export", color = Muted, fontSize = 13.sp)
                }
            }
            Button(onClick = { notice = if (prompt.isBlank()) "Please describe your idea first." else "Your project brief is ready. Connect an AI video provider API to start rendering." }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Violet)) { Text(if (mode == "VIDEO") "PREPARE AI VIDEO" else "BUILD MOVIE PLAN", fontWeight = FontWeight.Bold) }
            Text(notice, color = Muted, fontSize = 12.sp)
            Text("MY PROJECTS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("No projects yet", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Your generated videos and movie projects will appear here.", color = Muted, fontSize = 12.sp)
            }
            Text("TDX • Creative studio", color = Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun Tag(label: String) {
    Box(Modifier.background(Color.White.copy(alpha = .10f), RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 7.dp)) { Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
}