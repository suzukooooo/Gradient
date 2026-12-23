package com.example.emptycomp

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

val BgWarmDark = Color(0xFF131312)
val SurfaceWarm = Color(0xFF1C1B19)
val SurfaceElevated = Color(0xFF252421)
val TextPrimary = Color(0xFFF3EFEA)
val TextSecondary = Color(0xFFA39E95)
val BorderSubtle = Color(0xFF2E2C28)

data class AccentTheme(val name: String, val primary: Color, val soft: Color)

val AccentThemes = listOf(
    AccentTheme("Ambre", Color(0xFFD99B66), Color(0xFF3A2A1E)),
    AccentTheme("Argile", Color(0xFFD47A6A), Color(0xFF3A221E)),
    AccentTheme("Sauge", Color(0xFF7CA68B), Color(0xFF1F2F25)),
    AccentTheme("Ardoise", Color(0xFF7B9CC4), Color(0xFF1E2938))
)

data class AiModel(
    val id: String,
    val name: String,
    val major: Int = 1,
    val minor: Int = 0
) {
    val versionText: String get() = "$major.$minor"
}

data class ReleaseLog(
    val title: String,
    val detail: String,
    val timestamp: String,
    val isMajor: Boolean
)

data class LabState(
    val labName: String = "",
    val models: List<AiModel> = emptyList(),
    val selectedIndex: Int = 0,
    val tokens: Int = 0,
    val cores: Int = 0,
    val streakDays: Int = 0,
    val maxStreakReached: Int = 0,
    val startEpochDay: Long = 0L,
    val lastProcessedEpochDay: Long = 0L,
    val themeIndex: Int = 0,
    val logs: List<ReleaseLog> = emptyList()
)

val CoreMilestones = setOf(7, 14, 30, 60, 90, 180, 365)

fun currentEpochDay(): Long = LocalDate.now().toEpochDay()

fun formatTimestamp(): String =
    SimpleDateFormat("dd MMM • HH:mm", Locale.FRENCH).format(Date())

fun saveLabState(context: Context, state: LabState) {
    val prefs = context.getSharedPreferences("gradient_prod_v1", Context.MODE_PRIVATE)
    val modelsArray = JSONArray()
    state.models.forEach { m ->
        modelsArray.put(JSONObject().apply {
            put("id", m.id)
            put("name", m.name)
            put("major", m.major)
            put("minor", m.minor)
        })
    }
    val logsArray = JSONArray()
    state.logs.take(15).forEach { l ->
        logsArray.put(JSONObject().apply {
            put("title", l.title)
            put("detail", l.detail)
            put("timestamp", l.timestamp)
            put("isMajor", l.isMajor)
        })
    }
    val root = JSONObject().apply {
        put("labName", state.labName)
        put("models", modelsArray)
        put("selectedIndex", state.selectedIndex)
        put("tokens", state.tokens)
        put("cores", state.cores)
        put("streakDays", state.streakDays)
        put("maxStreakReached", state.maxStreakReached)
        put("startEpochDay", state.startEpochDay)
        put("lastProcessedEpochDay", state.lastProcessedEpochDay)
        put("themeIndex", state.themeIndex)
        put("logs", logsArray)
    }
    prefs.edit().putString("state_json", root.toString()).apply()
}

fun loadLabState(context: Context): LabState {
    val prefs = context.getSharedPreferences("gradient_prod_v1", Context.MODE_PRIVATE)
    val raw = prefs.getString("state_json", null) ?: return LabState()
    return try {
        val root = JSONObject(raw)
        val models = mutableListOf<AiModel>()
        val mArr = root.optJSONArray("models") ?: JSONArray()
        for (i in 0 until mArr.length()) {
            val o = mArr.getJSONObject(i)
            models.add(AiModel(o.getString("id"), o.getString("name"), o.getInt("major"), o.getInt("minor")))
        }
        val logs = mutableListOf<ReleaseLog>()
        val lArr = root.optJSONArray("logs") ?: JSONArray()
        for (i in 0 until lArr.length()) {
            val o = lArr.getJSONObject(i)
            logs.add(ReleaseLog(o.getString("title"), o.getString("detail"), o.getString("timestamp"), o.optBoolean("isMajor", false)))
        }
        val today = currentEpochDay()
        LabState(
            labName = root.optString("labName", ""),
            models = models,
            selectedIndex = root.optInt("selectedIndex", 0),
            tokens = root.optInt("tokens", 0),
            cores = root.optInt("cores", 0),
            streakDays = root.optInt("streakDays", 1),
            maxStreakReached = root.optInt("maxStreakReached", 1),
            startEpochDay = root.optLong("startEpochDay", today),
            lastProcessedEpochDay = root.optLong("lastProcessedEpochDay", today),
            themeIndex = root.optInt("themeIndex", 0),
            logs = logs
        )
    } catch (e: Exception) {
        LabState()
    }
}

@Composable
fun OnboardingScreen(onComplete: (String, String, Int) -> Unit) {
    var labName by remember { mutableStateOf("") }
    var firstModelName by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf(0) }
    val theme = AccentThemes[selectedTheme]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "GRADIENT",
                color = theme.primary,
                fontSize = 11.sp,
                letterSpacing = 2.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Fonde ton laboratoire.",
                color = TextPrimary,
                fontFamily = FontFamily.Serif,
                fontSize = 32.sp,
                lineHeight = 38.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Chaque jour validé génère 1 Token pour faire évoluer tes modèles.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(28.dp))

            Text("Nom de ton entreprise", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = labName,
                onValueChange = { labName = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.primary,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = theme.primary,
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Text("Premier modèle (v1.0)", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = firstModelName,
                onValueChange = { firstModelName = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.primary,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = theme.primary,
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))

            Text("Signature visuelle", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AccentThemes.forEachIndexed { idx, item ->
                    val active = idx == selectedTheme
                    Surface(
                        color = if (active) SurfaceElevated else SurfaceWarm,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (active) item.primary else BorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedTheme = idx }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(item.primary)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.name,
                                color = if (active) TextPrimary else TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        val ready = labName.trim().isNotEmpty() && firstModelName.trim().isNotEmpty()
        Button(
            onClick = { if (ready) onComplete(labName.trim(), firstModelName.trim(), selectedTheme) },
            enabled = ready,
            colors = ButtonDefaults.buttonColors(
                containerColor = theme.primary,
                contentColor = BgWarmDark,
                disabledContainerColor = SurfaceElevated,
                disabledContentColor = TextSecondary
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Initialiser v1.0",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
    }
}
