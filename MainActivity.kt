package com.example.emptycomp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgWarmDark,
                    surface = SurfaceWarm,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = BgWarmDark) {
                    GradientLabApp()
                }
            }
        }
    }
}

@Composable
fun GradientLabApp() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var state by remember { mutableStateOf(loadLabState(context)) }

    var isCinemaDeploying by remember { mutableStateOf(false) }
    var isMajorTrailer by remember { mutableStateOf(false) }
    var isCreatingModel by remember { mutableStateOf(false) }

    var showNewModelDialog by remember { mutableStateOf(false) }
    var newModelInput by remember { mutableStateOf("") }

    var showDayOverlay by remember { mutableStateOf(false) }
    var dayRollValue by remember { mutableStateOf(1) }
    var dayRewardText by remember { mutableStateOf("+1 TOKEN") }
    var countdownText by remember { mutableStateOf("") }

    val chromeAlpha = remember { Animatable(1f) }
    val sceneZoom = remember { Animatable(1f) }
    val whaleProg = remember { Animatable(0f) }
    val spaceProg = remember { Animatable(0f) }

    val minorOldOffset = remember { Animatable(0f) }
    val minorOldAlpha = remember { Animatable(1f) }
    val minorNewOffset = remember { Animatable(0f) }
    val minorNewAlpha = remember { Animatable(1f) }

    val majorOldOffset = remember { Animatable(0f) }
    val majorOldAlpha = remember { Animatable(1f) }
    val majorNewOffset = remember { Animatable(0f) }
    val majorNewAlpha = remember { Animatable(1f) }

    val dropTitleOffsetY = remember { Animatable(-800f) }
    val dropTitleAlpha = remember { Animatable(0f) }
    val digitCompressY = remember { Animatable(0f) }
    val titleAlignBias = remember { Animatable(0f) }
    val titleColorMix = remember { Animatable(1f) }

    val birthNameOffsetY = remember { Animatable(-800f) }
    val birthNameAlpha = remember { Animatable(0f) }
    val birthVerOffsetY = remember { Animatable(520f) }
    val birthVerAlpha = remember { Animatable(0f) }
    val birthAccentMix = remember { Animatable(1f) }

    val stampScale = remember { Animatable(2.6f) }
    val stampAlpha = remember { Animatable(0f) }
    val stampTilt = remember { Animatable(-12f) }

    var animOldMajor by remember { mutableStateOf(1) }
    var animOldMinor by remember { mutableStateOf(0) }
    var animNewMajor by remember { mutableStateOf(1) }
    var animNewMinor by remember { mutableStateOf(0) }
    var createdModelName by remember { mutableStateOf("") }

    fun updateState(newState: LabState) {
        state = newState
        saveLabState(context, newState)
    }

    LaunchedEffect(state.tokens, state.labName) {
        if (state.labName.isNotEmpty() && state.tokens == 0) {
            while (true) {
                val now = ZonedDateTime.now(ZoneId.systemDefault())
                val midnight = now.toLocalDate().plusDays(1).atStartOfDay(ZoneId.systemDefault())
                val sec = ChronoUnit.SECONDS.between(now, midnight).coerceAtLeast(0L)
                val h = sec / 3600
                val m = (sec % 3600) / 60
                val s = sec % 60
                countdownText = String.format(Locale.FRENCH, "%02dh %02dm %02ds", h, m, s)
                delay(1000L)
            }
        }
    }

    fun triggerDayRollOverlay(targetDay: Int, gainedTokens: Int, gainedCores: Int) {
        scope.launch {
            showDayOverlay = true
            dayRollValue = 0
            dayRewardText = if (gainedCores > 0) "+$gainedTokens TOKEN • +$gainedCores CORE" else "+$gainedTokens TOKEN"
            stampAlpha.snapTo(0f)
            stampScale.snapTo(2.6f)
            stampTilt.snapTo(-12f)

            val steps = targetDay.coerceIn(1, 45)
            val stepDelay = (1400L / steps).coerceIn(28L, 160L)
            for (i in 1..steps) {
                dayRollValue = if (steps == targetDay) i else ((i.toFloat() / steps) * targetDay).toInt().coerceAtLeast(1)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(stepDelay)
            }
            dayRollValue = targetDay
            delay(220)

            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            launch { stampAlpha.animateTo(1f, tween(140)) }
            launch { stampTilt.animateTo(-5f, tween(200, easing = FastOutLinearInEasing)) }
            stampScale.animateTo(1f, tween(210, easing = FastOutLinearInEasing))

            delay(1650)
            showDayOverlay = false
        }
    }

    LaunchedEffect(state.labName) {
        if (state.labName.isNotEmpty()) {
            val today = currentEpochDay()
            if (today > state.lastProcessedEpochDay) {
                val elapsed = (today - state.lastProcessedEpochDay).toInt().coerceAtLeast(1)
                var curStreak = state.streakDays
                var maxStreak = state.maxStreakReached
                var gainedTokens = 0
                var gainedCores = 0
                val newLogs = state.logs.toMutableList()

                for (step in 1..elapsed) {
                    curStreak += 1
                    if (curStreak > maxStreak) {
                        maxStreak = curStreak
                        gainedTokens += 1
                        val hitCore = CoreMilestones.contains(curStreak)
                        if (hitCore) gainedCores += 1
                        newLogs.add(
                            0,
                            ReleaseLog(
                                title = "Jour $curStreak atteint",
                                detail = if (hitCore) "+1 Token et +1 Core débloqué" else "+1 Token d'entraînement crédité",
                                timestamp = formatTimestamp(),
                                isMajor = hitCore
                            )
                        )
                    }
                }

                updateState(
                    state.copy(
                        streakDays = curStreak,
                        maxStreakReached = maxStreak,
                        lastProcessedEpochDay = today,
                        tokens = state.tokens + gainedTokens,
                        cores = state.cores + gainedCores,
                        logs = newLogs
                    )
                )

                if (gainedTokens > 0) {
                    delay(450)
                    triggerDayRollOverlay(curStreak, gainedTokens, gainedCores)
                }
            }
        }
    }

    if (state.labName.isEmpty() || state.models.isEmpty()) {
        OnboardingScreen { lab, model, themeIdx ->
            val today = currentEpochDay()
            val initial = LabState(
                labName = lab,
                models = listOf(AiModel(UUID.randomUUID().toString(), model, 1, 0)),
                selectedIndex = 0,
                tokens = 1,
                cores = 0,
                streakDays = 1,
                maxStreakReached = 1,
                startEpochDay = today,
                lastProcessedEpochDay = today,
                themeIndex = themeIdx,
                logs = listOf(
                    ReleaseLog(
                        title = "$model 1.0",
                        detail = "Initialisation du laboratoire • +1 Token offert",
                        timestamp = formatTimestamp(),
                        isMajor = true
                    )
                )
            )
            updateState(initial)
        }
        return
    }

    val theme = AccentThemes[state.themeIndex % AccentThemes.size]
    val pagerState = rememberPagerState(
        initialPage = state.selectedIndex.coerceIn(0, state.models.lastIndex),
        pageCount = { state.models.size }
    )

    LaunchedEffect(pagerState.settledPage) {
        if (!isCreatingModel && !isCinemaDeploying && pagerState.settledPage != state.selectedIndex) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            updateState(state.copy(selectedIndex = pagerState.settledPage))
        }
    }

    val safeIndex = pagerState.currentPage.coerceIn(0, state.models.lastIndex)
    val activeModel = state.models[safeIndex]

    fun triggerDeployment(targetIndex: Int) {
        val m = state.models.getOrNull(targetIndex) ?: return
        if (isCinemaDeploying || isCreatingModel || state.tokens <= 0) return

        val willBeMajor = m.minor == 9
        val nextMajor = if (willBeMajor) m.major + 1 else m.major
        val nextMinor = if (willBeMajor) 0 else m.minor + 1

        animOldMajor = m.major
        animOldMinor = m.minor
        animNewMajor = nextMajor
        animNewMinor = nextMinor

        val updatedModel = m.copy(major = nextMajor, minor = nextMinor)
        val updatedList = state.models.toMutableList().apply { set(targetIndex, updatedModel) }
        val logEntry = ReleaseLog(
            title = "${m.name} $nextMajor.$nextMinor",
            detail = if (willBeMajor) "Passage à la génération $nextMajor.0" else "Mise à jour mineure (+0.1)",
            timestamp = formatTimestamp(),
            isMajor = willBeMajor
        )
        updateState(
            state.copy(
                models = updatedList,
                tokens = (state.tokens - 1).coerceAtLeast(0),
                logs = listOf(logEntry) + state.logs
            )
        )

        scope.launch {
            isCinemaDeploying = true
            isMajorTrailer = willBeMajor

            titleAlignBias.snapTo(if (willBeMajor) 1f else -1f)
            titleColorMix.snapTo(1f)
            dropTitleOffsetY.snapTo(-800f)
            dropTitleAlpha.snapTo(0f)
            digitCompressY.snapTo(0f)

            minorOldOffset.snapTo(0f); minorOldAlpha.snapTo(1f)
            minorNewOffset.snapTo(-110f); minorNewAlpha.snapTo(0f)
            majorOldOffset.snapTo(0f); majorOldAlpha.snapTo(1f)
            majorNewOffset.snapTo(-110f); majorNewAlpha.snapTo(0f)

            launch { chromeAlpha.animateTo(0f, tween(900, easing = FastOutSlowInEasing)) }
            launch { sceneZoom.animateTo(if (willBeMajor) 1.24f else 1.18f, tween(1600, easing = FastOutSlowInEasing)) }

            if (willBeMajor) {
                spaceProg.snapTo(0f)
                launch { spaceProg.animateTo(1f, tween(7600, easing = LinearEasing)) }
                delay(2400)
            } else {
                whaleProg.snapTo(0f)
                launch { whaleProg.animateTo(1f, tween(6800, easing = LinearEasing)) }
                delay(1600)
            }

            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val rollDur = if (willBeMajor) 1650 else 1350
            if (willBeMajor) {
                launch { majorOldOffset.animateTo(115f, tween(rollDur, easing = FastOutSlowInEasing)) }
                launch { majorOldAlpha.animateTo(0f, tween((rollDur * 0.65).toInt())) }
                launch { minorOldOffset.animateTo(115f, tween(rollDur, easing = FastOutSlowInEasing)) }
                launch { minorOldAlpha.animateTo(0f, tween((rollDur * 0.65).toInt())) }

                delay(320)
                launch { majorNewAlpha.animateTo(1f, tween(550)) }
                launch { majorNewOffset.animateTo(0f, tween(rollDur, easing = FastOutSlowInEasing)) }
                launch { minorNewAlpha.animateTo(1f, tween(550)) }
                minorNewOffset.animateTo(0f, tween(rollDur, easing = FastOutSlowInEasing))
            } else {
                launch { minorOldOffset.animateTo(115f, tween(rollDur, easing = FastOutSlowInEasing)) }
                launch { minorOldAlpha.animateTo(0f, tween((rollDur * 0.65).toInt())) }

                delay(280)
                launch { minorNewAlpha.animateTo(1f, tween(500)) }
                minorNewOffset.animateTo(0f, tween(rollDur, easing = FastOutSlowInEasing))
            }

            delay(450)

            dropTitleAlpha.snapTo(1f)
            dropTitleOffsetY.animateTo(0f, tween(460, easing = FastOutLinearInEasing))

            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            digitCompressY.animateTo(11f, tween(85, easing = FastOutLinearInEasing))
            digitCompressY.animateTo(0f, tween(460, easing = FastOutSlowInEasing))

            delay(1750)

            launch { titleAlignBias.animateTo(0f, tween(1150, easing = FastOutSlowInEasing)) }
            launch { titleColorMix.animateTo(0f, tween(1150, easing = FastOutSlowInEasing)) }
            launch { sceneZoom.animateTo(1f, tween(1250, easing = FastOutSlowInEasing)) }
            chromeAlpha.animateTo(1f, tween(1250, easing = FastOutSlowInEasing))

            isCinemaDeploying = false
            isMajorTrailer = false
            whaleProg.snapTo(0f)
            spaceProg.snapTo(0f)
        }
    }

    fun triggerNewModelCreation(name: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || state.cores <= 0 || isCreatingModel || isCinemaDeploying) return

        val created = AiModel(UUID.randomUUID().toString(), cleanName, 1, 0)
        val newList = state.models + created
        val newIndex = newList.lastIndex
        val logEntry = ReleaseLog(
            title = "$cleanName 1.0",
            detail = "Nouveau modèle créé (-1 Core)",
            timestamp = formatTimestamp(),
            isMajor = true
        )

        updateState(
            state.copy(
                models = newList,
                selectedIndex = newIndex,
                cores = (state.cores - 1).coerceAtLeast(0),
                logs = listOf(logEntry) + state.logs
            )
        )

        scope.launch {
            isCreatingModel = true
            createdModelName = cleanName

            birthNameOffsetY.snapTo(-800f)
            birthNameAlpha.snapTo(0f)
            birthVerOffsetY.snapTo(520f)
            birthVerAlpha.snapTo(0f)
            birthAccentMix.snapTo(1f)

            launch { chromeAlpha.animateTo(0f, tween(800, easing = FastOutSlowInEasing)) }
            launch { sceneZoom.animateTo(1.14f, tween(1100, easing = FastOutSlowInEasing)) }
            pagerState.animateScrollToPage(
                page = newIndex,
                animationSpec = tween(1100, easing = FastOutSlowInEasing)
            )
            delay(320)

            birthNameAlpha.snapTo(1f)
            birthNameOffsetY.animateTo(72f, tween(460, easing = FastOutLinearInEasing))
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(500)

            birthVerAlpha.snapTo(1f)
            launch {
                birthVerOffsetY.animateTo(0f, tween(820, easing = FastOutSlowInEasing))
            }
            delay(410)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            birthNameOffsetY.animateTo(0f, tween(410, easing = FastOutSlowInEasing))

            delay(1450)

            launch { birthAccentMix.animateTo(0f, tween(1200, easing = FastOutSlowInEasing)) }
            launch { sceneZoom.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
            chromeAlpha.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))

            isCreatingModel = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CinematicTrailerBackdrop(
            accent = theme.primary,
            isWhaleScene = isCinemaDeploying && !isMajorTrailer,
            isSpaceScene = isCinemaDeploying && isMajorTrailer,
            whaleProg = whaleProg.value,
            spaceProg = spaceProg.value
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. HEADER ÉPURÉ
            Surface(
                color = SurfaceWarm.copy(alpha = 0.86f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = chromeAlpha.value }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.labName.uppercase(),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Série de ${state.streakDays} jour${if (state.streakDays > 1) "s" else ""}",
                            color = theme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatBadge(label = "TOKENS", value = "${state.tokens}", accent = theme.primary)
                        StatBadge(label = "CORES", value = "${state.cores}", accent = TextPrimary)

                        val canCreate = state.cores > 0 && !isCinemaDeploying && !isCreatingModel
                        val pulseInf = rememberInfiniteTransition(label = "plusGlow")
                        val glowAlpha by pulseInf.animateFloat(
                            initialValue = 0.35f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1100, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "glow"
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canCreate) theme.primary.copy(alpha = 0.18f + 0.16f * glowAlpha)
                                    else SurfaceElevated.copy(alpha = 0.45f)
                                )
                                .border(
                                    width = if (canCreate) 1.5.dp else 1.dp,
                                    color = if (canCreate) theme.primary.copy(alpha = 0.4f + 0.6f * glowAlpha) else BorderSubtle,
                                    shape = CircleShape
                                )
                                .clickable(enabled = canCreate) {
                                    newModelInput = ""
                                    showNewModelDialog = true
                                }
                        ) {
                            Text(
                                text = "+",
                                color = if (canCreate) theme.primary else TextSecondary.copy(alpha = 0.4f),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 2. CARROUSEL MAGNÉTIQUE & SCÈNE CENTRALE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = sceneZoom.value
                        scaleY = sceneZoom.value
                    },
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCreatingModel -> {
                        val settledNameColor = lerp(TextPrimary, theme.primary, birthAccentMix.value)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(IntrinsicSize.Max)
                        ) {
                            Text(
                                text = createdModelName,
                                color = settledNameColor,
                                fontFamily = FontFamily.Serif,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .offset(y = 26.dp)
                                    .graphicsLayer {
                                        translationY = birthNameOffsetY.value
                                        alpha = birthNameAlpha.value
                                    }
                            )
                            Text(
                                text = "1.0",
                                color = TextPrimary,
                                fontFamily = FontFamily.Serif,
                                fontSize = 112.sp,
                                fontWeight = FontWeight.Normal,
                                letterSpacing = (-3).sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.graphicsLayer {
                                    translationY = birthVerOffsetY.value
                                    alpha = birthVerAlpha.value
                                }
                            )
                        }
                    }

                    isCinemaDeploying -> {
                        val settledTitleColor = lerp(TextPrimary, theme.primary, titleColorMix.value)
                        val bias = titleAlignBias.value
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(IntrinsicSize.Max)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset(y = 26.dp)
                                    .graphicsLayer {
                                        translationY = dropTitleOffsetY.value
                                        alpha = dropTitleAlpha.value
                                    }
                            ) {
                                Text(
                                    text = activeModel.name,
                                    color = settledTitleColor,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.align(BiasAlignment(bias, 0f))
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.graphicsLayer {
                                    translationY = digitCompressY.value
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$animOldMajor",
                                        color = TextPrimary,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 112.sp,
                                        letterSpacing = (-3).sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.graphicsLayer {
                                            translationY = majorOldOffset.value
                                            alpha = majorOldAlpha.value
                                        }
                                    )
                                    if (isMajorTrailer) {
                                        Text(
                                            text = "$animNewMajor",
                                            color = theme.primary,
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 112.sp,
                                            letterSpacing = (-3).sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.graphicsLayer {
                                                translationY = majorNewOffset.value
                                                alpha = majorNewAlpha.value
                                            }
                                        )
                                    }
                                }

                                Text(
                                    text = ".",
                                    color = theme.primary,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 112.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )

                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$animOldMinor",
                                        color = TextPrimary,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 112.sp,
                                        letterSpacing = (-3).sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.graphicsLayer {
                                            translationY = minorOldOffset.value
                                            alpha = minorOldAlpha.value
                                        }
                                    )
                                    Text(
                                        text = "$animNewMinor",
                                        color = if (isMajorTrailer) theme.primary else TextPrimary,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 112.sp,
                                        letterSpacing = (-3).sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.graphicsLayer {
                                            translationY = minorNewOffset.value
                                            alpha = minorNewAlpha.value
                                        }
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 44.dp),
                                pageSpacing = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val model = state.models[page]
                                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                                val scale = 1f - 0.16f * abs(pageOffset)
                                val pageAlpha = 1f - 0.55f * abs(pageOffset)

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            alpha = pageAlpha
                                        }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(IntrinsicSize.Max)
                                    ) {
                                        Text(
                                            text = model.name,
                                            color = TextPrimary,
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.offset(y = 26.dp)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${model.major}",
                                                color = TextPrimary,
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 112.sp,
                                                letterSpacing = (-3).sp,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Text(
                                                text = ".",
                                                color = theme.primary,
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 112.sp,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Text(
                                                text = "${model.minor}",
                                                color = TextPrimary,
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 112.sp,
                                                letterSpacing = (-3).sp,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            if (state.models.size > 1) {
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.models.forEachIndexed { idx, _ ->
                                        val selected = idx == safeIndex
                                        Box(
                                            modifier = Modifier
                                                .height(5.dp)
                                                .width(if (selected) 18.dp else 5.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) theme.primary else BorderSubtle)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. JOURNAL LISIBLE + BOUTON PRINCIPAL
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = chromeAlpha.value }
            ) {
                Surface(
                    color = SurfaceWarm.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "JOURNAL DE DÉPLOIEMENT",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.6.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 116.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.logs) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceElevated.copy(alpha = 0.65f))
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            color = if (item.isMajor) theme.primary else TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = item.detail,
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = item.timestamp,
                                        color = TextSecondary.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                val canDeploy = state.tokens > 0 && !isCinemaDeploying && !isCreatingModel
                Button(
                    onClick = { triggerDeployment(safeIndex) },
                    enabled = canDeploy,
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
                        text = if (state.tokens > 0) "Déployer (+1 Token)" else "Prochain Token dans $countdownText",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // OVERLAY PLEIN ÉCRAN DU LENDEMAIN
        if (showDayOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgWarmDark.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "JOUR",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$dayRollValue",
                        color = TextPrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = 118.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-3).sp
                    )
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = stampScale.value
                                scaleY = stampScale.value
                                alpha = stampAlpha.value
                                rotationZ = stampTilt.value
                            }
                            .border(2.5.dp, theme.primary, RoundedCornerShape(12.dp))
                            .background(theme.primary.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = dayRewardText,
                            color = theme.primary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }
        }
    }

    // DIALOGUE DE CRÉATION D'UN NOUVEAU MODÈLE
    if (showNewModelDialog) {
        AlertDialog(
            onDismissRequest = { showNewModelDialog = false },
            containerColor = SurfaceWarm,
            title = {
                Text(
                    text = "Nouveau modèle (v1.0)",
                    color = TextPrimary,
                    fontFamily = FontFamily.Serif
                )
            },
            text = {
                Column {
                    Text(
                        text = "Dépense 1 Core pour créer un modèle indépendant dans ton carrousel.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = newModelInput,
                        onValueChange = { newModelInput = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = theme.primary,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = theme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newModelInput.trim()
                        if (name.isNotEmpty()) {
                            showNewModelDialog = false
                            triggerNewModelCreation(name)
                        }
                    }
                ) {
                    Text("Créer (-1 Core)", color = theme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewModelDialog = false }) {
                    Text("Annuler", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun StatBadge(label: String, value: String, accent: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(
            text = value,
            color = accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 9.sp,
            letterSpacing = 1.sp
        )
    }
}
