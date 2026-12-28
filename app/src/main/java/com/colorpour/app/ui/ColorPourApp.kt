package com.colorpour.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorpour.app.BuildConfig
import com.colorpour.app.MainViewModel
import com.colorpour.app.R
import com.colorpour.app.Screen
import com.colorpour.app.GameMode
import com.colorpour.app.ads.AdBanner
import com.colorpour.app.ads.AdsController
import com.colorpour.app.data.ThemeMode
import com.colorpour.app.domain.Board
import com.colorpour.app.domain.GameState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPourApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val animationsEnabled = rememberAnimationsEnabled()

    BackHandler(enabled = viewModel.screen !is Screen.Home) {
        when (viewModel.screen) {
            Screen.Home -> Unit
            Screen.Settings -> viewModel.goHome()
            is Screen.Game -> viewModel.goHome()
        }
    }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val title = when (val screen = viewModel.screen) {
        Screen.Home -> ""
        Screen.Settings -> "Settings"
        is Screen.Game -> when (val mode = screen.mode) {
            is GameMode.Level -> "Level ${mode.level}"
            is GameMode.Extreme -> "Extreme ${mode.level}"
            GameMode.Daily -> "Daily puzzle"
        }
    }

    AppBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            topBar = {
                TopAppBar(
                    title = {
                        if (title.isNotEmpty()) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    navigationIcon = {
                        if (viewModel.screen !is Screen.Home) {
                            IconButton(onClick = viewModel::goHome) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                            }
                        }
                    },
                    actions = {
                        if (viewModel.screen is Screen.Home) {
                            IconButton(onClick = viewModel::openSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent
                    )
                )
            },
            bottomBar = {
                if (viewModel.screen !is Screen.Settings) {
                    AdBanner()
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            when (val screen = viewModel.screen) {
                Screen.Home -> HomeScreen(
                    level = viewModel.progress.currentLevel,
                    extremeLevel = viewModel.progress.extremeLevel,
                    hintBalance = viewModel.progress.hintBalance,
                    dailyStreak = viewModel.progress.dailyStreak,
                    bestStreak = viewModel.progress.bestStreak,
                    dailySolved = viewModel.dailySolvedToday,
                    onPlay = viewModel::openLevel,
                    onExtreme = viewModel::openExtreme,
                    onDaily = viewModel::openDaily,
                    modifier = Modifier.padding(padding)
                )

                Screen.Settings -> SettingsScreen(
                    themeMode = viewModel.progress.themeMode,
                    largeText = viewModel.progress.largeText,
                    haptics = viewModel.progress.haptics,
                    colorblindSymbols = viewModel.progress.colorblindSymbols,
                    privacyOptionsAvailable = AdsController.privacyOptionsRequired,
                    privacyPolicyAvailable = BuildConfig.PRIVACY_POLICY_URL.isNotBlank(),
                    onThemeMode = viewModel::setThemeMode,
                    onLargeText = viewModel::setLargeText,
                    onHaptics = viewModel::setHaptics,
                    onColorblindSymbols = viewModel::setColorblindSymbols,
                    onPrivacyOptions = { activity?.let(AdsController::showPrivacyOptions) },
                    onOpenPolicy = {
                        runCatching {
                            activity?.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                            )
                        }.onFailure { viewModel.showMessage("No app can open the privacy policy link.") }
                    },
                    onFeedback = {
                        val intent = Intent(
                            Intent.ACTION_SENDTO,
                            Uri.parse("mailto:materialmate.app@gmail.com")
                        ).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "ColorPour feedback")
                        }
                        runCatching { context.startActivity(intent) }
                            .onFailure { viewModel.showMessage("No email app is available.") }
                    },
                    onHome = viewModel::goHome,
                    modifier = Modifier.padding(padding)
                )

                is Screen.Game -> {
                    val game = viewModel.gameState
                    when {
                        viewModel.isLoading || game == null -> LoadingScreen(
                            message = when (screen.mode) {
                                is GameMode.Extreme -> "Preparing Extreme ${screen.mode.level}…"
                                is GameMode.Level -> "Preparing Level ${screen.mode.level}…"
                                GameMode.Daily -> "Preparing today's puzzle…"
                            },
                            modifier = Modifier.padding(padding)
                        )

                        else -> {
                            val winLabel = when (screen.mode) {
                                GameMode.Daily -> "Done"
                                else -> if (screen.mode is GameMode.Extreme) "Next Extreme" else "Next level"
                            }
                            GameScreen(
                                game = game,
                                mode = screen.mode,
                                hintMove = viewModel.hintMove,
                                tutorialMove = viewModel.tutorialMove,
                                tutorialJustFinished = viewModel.tutorialJustFinished,
                                findingHint = viewModel.isFindingHint,
                                largeText = viewModel.progress.largeText,
                                colorblindSymbols = viewModel.progress.colorblindSymbols,
                                hintBalance = viewModel.progress.hintBalance,
                                animationsEnabled = animationsEnabled,
                                onTubeTap = { index ->
                                    val oldMoves = viewModel.gameState?.moves ?: 0
                                    viewModel.tapTube(index)
                                    if (viewModel.progress.haptics && (viewModel.gameState?.moves ?: oldMoves) > oldMoves) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                onUndo = {
                                    if (game.undosLeft > 0) {
                                        viewModel.undo()
                                    } else if (game.history.isNotEmpty()) {
                                        reward(activity, viewModel, "No undo reward is available right now.") {
                                            viewModel.addUndos(3)
                                            viewModel.undo()
                                        }
                                    }
                                },
                                onRestart = viewModel::restartPuzzle,
                                onHint = viewModel::requestHint,
                                onAddTube = {
                                    reward(activity, viewModel, "No rewarded video is available right now.") {
                                        viewModel.addTube()
                                    }
                                },
                                onContinue = {
                                    if (screen.mode == GameMode.Daily) {
                                        viewModel.finishDaily()
                                    } else {
                                        viewModel.nextAfterWin {
                                            activity?.let(AdsController::onNaturalBreak)
                                        }
                                    }
                                },
                                winButtonLabel = winLabel,
                                modifier = Modifier.padding(padding)
                            )
                        }
                    }
                }
            }
        }
    }

    if (viewModel.hintOfferVisible) {
        AlertDialog(
            onDismissRequest = viewModel::dismissHintOffer,
            title = { Text("Need a hint?") },
            text = { Text("Watch a short video to add a hint to your balance.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissHintOffer()
                        reward(activity, viewModel, "No rewarded video is available right now.") {
                            viewModel.grantHint()
                        }
                    }
                ) { Text("Watch video") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissHintOffer) { Text("Not now") }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        )
    }

    if (viewModel.isStuck) {
        viewModel.gameState?.let { game ->
            AlertDialog(
                onDismissRequest = { },
                title = { Text("No moves left") },
                text = { Text("Undo a move, earn an extra tube, or restart this puzzle.") },
                confirmButton = {
                    TextButton(onClick = viewModel::restartPuzzle) { Text("Restart") }
                },
                dismissButton = {
                    Row {
                        TextButton(
                            onClick = {
                                if (!viewModel.undo() && game.undosLeft == 0) {
                                    reward(activity, viewModel, "No undo reward is available right now.") {
                                        viewModel.addUndos(3)
                                    }
                                }
                            },
                            enabled = game.history.isNotEmpty() || game.undosLeft == 0
                        ) {
                            Text("Undo")
                        }
                        TextButton(
                            onClick = {
                                reward(activity, viewModel, "No rewarded video is available right now.") {
                                    viewModel.addTube()
                                }
                            },
                            enabled = !game.extraTubeUsed
                        ) {
                            Text("+1 Tube")
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
            )
        }
    }
}

private fun reward(
    activity: Activity?,
    viewModel: MainViewModel,
    unavailableMessage: String,
    onReward: () -> Unit
) {
    if (activity == null) {
        viewModel.showMessage(unavailableMessage)
    } else {
        AdsController.showRewarded(
            activity = activity,
            onReward = onReward,
            onUnavailable = { viewModel.showMessage(unavailableMessage) }
        )
    }
}

@Composable
private fun HomeScreen(
    level: Int,
    extremeLevel: Int,
    hintBalance: Int,
    dailyStreak: Int,
    bestStreak: Int,
    dailySolved: Boolean,
    onPlay: () -> Unit,
    onExtreme: () -> Unit,
    onDaily: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        AmbientBokeh(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val heroShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.71f)
                    .clip(heroShape)
                    .border(1.dp, Color.White.copy(alpha = 0.24f), heroShape)
            ) {
                Image(
                    painter = painterResource(R.drawable.home_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF0B1026).copy(alpha = 0.14f),
                                    Color(0xFF0B1026).copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "ColorPour",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Sort the colors, one pour at a time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            HintBalanceChip(hintBalance)

            GradientActionCard(
                colors = listOf(Color(0xFF14B8A6), Color(0xFF06B6D4)),
                icon = Icons.Default.PlayArrow,
                title = "Play Level $level",
                subtitle = "Continue your color-sorting journey",
                onClick = onPlay
            )
            GradientActionCard(
                colors = listOf(Color(0xFFF43F5E), Color(0xFFD946EF)),
                icon = Icons.Default.AutoAwesome,
                title = "Extreme · Level $extremeLevel",
                subtitle = "Strict pours · one spare tube",
                outlined = true,
                onClick = onExtreme
            )
            GradientActionCard(
                colors = listOf(Color(0xFFF59E0B), Color(0xFFF97316)),
                icon = Icons.Default.DateRange,
                title = "Daily puzzle",
                subtitle = "Streak $dailyStreak · best $bestStreak · one new puzzle each day",
                enabled = !dailySolved,
                trailing = if (dailySolved) "Solved today" else null,
                onClick = onDaily
            )

            Text(
                text = "Your progress is saved on this device.",
                modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HintBalanceChip(balance: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = "$balance hints",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun GradientActionCard(
    colors: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean = true,
    outlined: Boolean = false,
    trailing: String? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (enabled) 8.dp else 2.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .then(
                if (outlined) Modifier.border(
                    BorderStroke(1.5.dp, Color(0xFFFFB4C2)),
                    shape
                ) else Modifier
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.89f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.let {
            Text(
                text = it,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

private data class PourVisual(
    val id: Int,
    val source: Int,
    val target: Int,
    val colorId: Int,
    val previousBoard: Board
)

@Composable
private fun GameScreen(
    game: GameState,
    mode: GameMode,
    hintMove: Pair<Int, Int>?,
    tutorialMove: Pair<Int, Int>?,
    tutorialJustFinished: Boolean,
    findingHint: Boolean,
    largeText: Boolean,
    hintBalance: Int,
    colorblindSymbols: Boolean,
    animationsEnabled: Boolean,
    onTubeTap: (Int) -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onAddTube: () -> Unit,
    onContinue: () -> Unit,
    winButtonLabel: String,
    modifier: Modifier = Modifier
) {
    var previousGame by remember { mutableStateOf(game) }
    var activePour by remember { mutableStateOf<PourVisual?>(null) }
    val oldGame = previousGame
    val detectedPour = if (game.moves > oldGame.moves) {
        detectPour(oldGame.board, game.board)?.let { (source, target) ->
            PourVisual(
                id = game.moves,
                source = source,
                target = target,
                colorId = game.board.tubes[target].last(),
                previousBoard = oldGame.board
            )
        }
    } else {
        null
    }
    val tilt = remember { Animatable(0f) }
    val stream = remember { Animatable(0f) }

    SideEffect {
        if (game.board != previousGame.board || game.moves != previousGame.moves) {
            previousGame = game
            activePour = detectedPour
        }
    }

    LaunchedEffect(activePour?.id, animationsEnabled) {
        val currentPour = activePour
        if (currentPour == null || !animationsEnabled) {
            tilt.snapTo(0f)
            stream.snapTo(0f)
            if (!animationsEnabled && activePour != null) activePour = null
        } else {
            tilt.snapTo(0f)
            stream.snapTo(1f)
            launch {
                tilt.animateTo(20f, tween(105, easing = FastOutSlowInEasing))
                tilt.animateTo(0f, tween(245, easing = FastOutSlowInEasing))
            }
            launch { stream.animateTo(0f, tween(300, easing = FastOutSlowInEasing)) }
            delay(350)
            if (activePour?.id == currentPour.id) activePour = null
        }
    }

    val displayedPour = if (animationsEnabled) detectedPour ?: activePour else null
    val streamAlpha = stream.value
    val stuckLabel = if (mode is GameMode.Extreme) {
        "Extreme: 1 spare tube, colors move only if they all fit"
    } else if (game.board.strict) {
        "Hard: colors move only if they all fit"
    } else {
        null
    }
    val highlightedFrom = hintMove?.first ?: tutorialMove?.first
    val highlightedTo = hintMove?.second ?: tutorialMove?.takeIf { game.selected == it.first }?.second
    val tutorial = if (mode == GameMode.Level(1) && !game.board.isSolved) {
        tutorialStep(tutorialMove, game.selected, tutorialJustFinished)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize()) {
        AmbientBokeh(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp)
                .then(
                    if (game.board.isSolved) {
                        Modifier
                            .clearAndSetSemantics { }
                            .focusProperties { canFocus = false }
                    } else {
                        Modifier
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoChip("${game.moves} moves")
                Spacer(Modifier.width(8.dp))
                InfoChip("${game.board.tubes.size} tubes")
            }
            if (stuckLabel != null) {
                Text(
                    text = stuckLabel,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            GameToolbar(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                game = game,
                hintBalance = hintBalance,
                findingHint = findingHint,
                largeText = largeText,
                actionsEnabled = !game.board.isSolved,
                onUndo = onUndo,
                onRestart = onRestart,
                onHint = onHint,
                onAddTube = onAddTube
            )
            hintMove?.let {
                Text(
                    text = "Hint: pour tube ${it.first + 1} into tube ${it.second + 1}",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 1.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = TextAlign.Center
                )
            }
            tutorial?.let { step ->
                Text(
                    text = step.message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .boardSpotlight()
            ) {
                val metrics = remember(maxWidth, maxHeight, game.board.tubes.size, game.board.capacity) {
                    chooseTubeGrid(maxWidth, maxHeight, game.board.tubes.size, game.board.capacity)
                }
                val scrollState = rememberScrollState()
                val tubeCount = game.board.tubes.size
                val perRow = metrics.perRow
                val rows = (0 until tubeCount step perRow).toList()
                Box(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        rows.forEach { firstIndex ->
                            val endIndex = min(firstIndex + perRow, tubeCount)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(metrics.tubeHeight + 18.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (index in firstIndex until endIndex) {
                                    val pour = displayedPour
                                    val visibleTube = when {
                                        pour != null && index == pour.source -> pour.previousBoard.tubes[index]
                                        else -> game.board.tubes[index]
                                    }
                                    val targetFill = game.board.tubes[index].size.toFloat()
                                    TubeView(
                                        board = game.board,
                                        index = index,
                                        tubeWidth = metrics.tubeWidth,
                                        tubeHeight = metrics.tubeHeight,
                                        selected = game.selected == index,
                                        highlightedFrom = highlightedFrom == index,
                                        highlightedTo = highlightedTo == index,
                                        colorblindSymbols = colorblindSymbols,
                                        displayTube = visibleTube,
                                        fillCountTarget = targetFill,
                                        rotationDegrees = if (pour?.source == index) {
                                            val sourceColumn = pour.source % perRow
                                            val targetColumn = pour.target % perRow
                                            val direction = when {
                                                targetColumn > sourceColumn -> 1f
                                                targetColumn < sourceColumn -> -1f
                                                pour.target > pour.source -> 1f
                                                else -> -1f
                                            }
                                            tilt.value * direction
                                        } else {
                                            0f
                                        },
                                        animationsEnabled = animationsEnabled,
                                        onClick = { if (!game.board.isSolved) onTubeTap(index) }
                                    )
                                }
                            }
                        }
                    }
                    if (displayedPour != null && streamAlpha > 0.01f) {
                        Canvas(Modifier.fillMaxSize()) {
                            val tubeWidth = metrics.tubeWidth.toPx()
                            val rowStride = metrics.tubeHeight.toPx() + 22.dp.toPx()
                            val topInset = 4.dp.toPx()
                            val scrollOffset = scrollState.value.toFloat()
                            val sourceRowStart = displayedPour.source / perRow * perRow
                            val sourceRowCount = min(perRow, tubeCount - sourceRowStart)
                            val sourceColumn = displayedPour.source - sourceRowStart
                            val sourceX = (size.width - sourceRowCount * tubeWidth) / 2f +
                                (sourceColumn + 0.5f) * tubeWidth
                            val targetRowStart = displayedPour.target / perRow * perRow
                            val targetRowCount = min(perRow, tubeCount - targetRowStart)
                            val targetColumn = displayedPour.target - targetRowStart
                            val targetX = (size.width - targetRowCount * tubeWidth) / 2f +
                                (targetColumn + 0.5f) * tubeWidth
                            val sourceY = topInset +
                                (displayedPour.source / perRow) * rowStride +
                                8.dp.toPx() - scrollOffset
                            val targetY = topInset +
                                (displayedPour.target / perRow) * rowStride +
                                8.dp.toPx() - scrollOffset
                            val deltaX = targetX - sourceX
                            val deltaY = targetY - sourceY
                            val distance = kotlin.math.sqrt(deltaX * deltaX + deltaY * deltaY)
                                .coerceAtLeast(1f)
                            val streamLength = min(distance, 72.dp.toPx())
                            val streamFraction = streamLength / distance
                            drawLine(
                                color = liquidColors[displayedPour.colorId % liquidColors.size]
                                    .copy(alpha = streamAlpha * 0.96f),
                                start = Offset(sourceX, sourceY),
                                end = Offset(
                                    sourceX + deltaX * streamFraction,
                                    sourceY + deltaY * streamFraction
                                ),
                                strokeWidth = 6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
            Text(
                text = "Tap a tube, then tap a matching tube or an empty tube.",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 1.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (game.board.isSolved) {
            WinOverlay(
                moves = game.moves,
                buttonLabel = winButtonLabel,
                animationsEnabled = animationsEnabled,
                onContinue = onContinue,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.64f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private data class TubeGridMetrics(
    val perRow: Int,
    val tubeWidth: Dp,
    val tubeHeight: Dp
)

private fun chooseTubeGrid(
    maxWidth: Dp,
    maxHeight: Dp,
    tubeCount: Int,
    capacity: Int
): TubeGridMetrics {
    val safeTubeCount = tubeCount.coerceAtLeast(1)
    val heightScale = 1f + 0.6f * capacity
    if (safeTubeCount <= 5) {
        val width = (maxWidth.value / safeTubeCount).coerceAtMost(80f)
        val height = width * heightScale
        if (width >= 40f && height + 18f <= maxHeight.value) {
            return TubeGridMetrics(safeTubeCount, width.dp, height.dp)
        }
    }
    val maxColumns = min(
        safeTubeCount,
        floor(maxWidth.value / 40f).toInt().coerceAtLeast(1)
    )
    var best: TubeGridMetrics? = null
    for (columns in 1..maxColumns) {
        val width = (maxWidth.value / columns).coerceIn(40f, 80f)
        val height = width * heightScale
        val rowCount = ceil(safeTubeCount.toFloat() / columns).toInt()
        val neededHeight = rowCount * (height + 18f) + (rowCount - 1) * 4f
        if (neededHeight <= maxHeight.value) {
            if (best == null || width > best.tubeWidth.value ||
                (width == best.tubeWidth.value && columns < best.perRow)
            ) {
                best = TubeGridMetrics(columns, width.dp, height.dp)
            }
        }
    }
    if (best != null) return best
    val width = (maxWidth.value / maxColumns).coerceIn(40f, 80f)
    return TubeGridMetrics(maxColumns, width.dp, (width * heightScale).dp)
}

@Composable
private fun GameToolbar(
    modifier: Modifier = Modifier,
    game: GameState,
    hintBalance: Int,
    findingHint: Boolean,
    largeText: Boolean,
    actionsEnabled: Boolean,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onAddTube: () -> Unit
) {
    BoxWithConstraints(modifier) {
        val labelsVisible = !(largeText && maxWidth < 336.dp)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolbarIconAction(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.Undo,
                label = "Undo",
                badge = game.undosLeft,
                enabled = actionsEnabled && game.history.isNotEmpty(),
                labelsVisible = labelsVisible,
                onClick = onUndo
            )
            ToolbarIconAction(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Refresh,
                label = "Restart",
                enabled = actionsEnabled,
                labelsVisible = labelsVisible,
                onClick = onRestart
            )
            ToolbarIconAction(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Lightbulb,
                label = "Hint",
                badge = hintBalance,
                loading = findingHint,
                enabled = actionsEnabled && !findingHint,
                labelsVisible = labelsVisible,
                onClick = onHint
            )
            ToolbarIconAction(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Add,
                label = "+Tube",
                videoMarker = true,
                enabled = actionsEnabled && !game.extraTubeUsed,
                labelsVisible = labelsVisible,
                onClick = onAddTube
            )
        }
    }
}

@Composable
private fun ToolbarIconAction(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    labelsVisible: Boolean,
    badge: Int? = null,
    loading: Boolean = false,
    videoMarker: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = if (enabled) 0.66f else 0.35f))
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).then(
                        if (labelsVisible) Modifier else Modifier.semantics {
                            contentDescription = label
                        }
                    ),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.tertiary
                )
            } else {
                Icon(
                    icon,
                    contentDescription = if (labelsVisible) null else label,
                    modifier = Modifier.size(21.dp),
                    tint = if (enabled) MaterialTheme.colorScheme.onSurface else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f)
                )
            }
            badge?.let {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = it.toString(),
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (videoMarker) {
                Icon(
                    Icons.Default.OndemandVideo,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(1.dp)
                        .size(13.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
        if (labelsVisible) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.88f else 0.48f),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun LoadingScreen(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val phase: Float,
    val width: Float,
    val height: Float,
    val speed: Float,
    val rotation: Float,
    val colorIndex: Int
)

@Composable
private fun WinOverlay(
    moves: Int,
    buttonLabel: String,
    animationsEnabled: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        List(120) { index ->
            ConfettiParticle(
                x = ((index * 73) % 997) / 997f,
                phase = ((index * 137) % 101) / 101f,
                width = 4f + (index % 5) * 1.4f,
                height = 6f + (index % 4) * 1.6f,
                speed = 0.72f + (index % 7) * 0.08f,
                rotation = (index * 37 % 180).toFloat(),
                colorIndex = index % liquidColors.size
            )
        }
    }
    LaunchedEffect(animationsEnabled) {
        if (animationsEnabled) {
            progress.animateTo(1f, tween(2500, easing = LinearEasing))
        } else {
            progress.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .clickable { }
            .background(Color(0x99080C1D)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val current = progress.value
            if (animationsEnabled && current < 1f) {
                particles.forEach { particle ->
                    val normalized = (current * particle.speed + particle.phase).rem(1f)
                    val x = size.width * particle.x +
                        kotlin.math.sin((current * 6f + particle.phase) * 6.283f) * 12.dp.toPx()
                    val y = normalized * (size.height + 40.dp.toPx()) - 20.dp.toPx()
                    val rectSize = Size(particle.width.dp.toPx(), particle.height.dp.toPx())
                    rotate(
                        degrees = particle.rotation + current * 540f,
                        pivot = Offset(x, y)
                    ) {
                        drawRect(
                            color = liquidColors[particle.colorIndex].copy(alpha = 0.84f),
                            topLeft = Offset(x - rectSize.width / 2f, y - rectSize.height / 2f),
                            size = rectSize
                        )
                    }
                }
            }
        }
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 26.dp, vertical = 27.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Sorted!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Completed in $moves moves",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(buttonLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    largeText: Boolean,
    haptics: Boolean,
    colorblindSymbols: Boolean,
    privacyOptionsAvailable: Boolean,
    privacyPolicyAvailable: Boolean,
    onThemeMode: (ThemeMode) -> Unit,
    onLargeText: (Boolean) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onColorblindSymbols: (Boolean) -> Unit,
    onPrivacyOptions: () -> Unit,
    onOpenPolicy: () -> Unit,
    onFeedback: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsGroup(title = "Appearance", icon = Icons.Default.Tune) {
            Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemeChoice(Modifier.weight(1f), "System", ThemeMode.SYSTEM, themeMode, Icons.Default.Settings, onThemeMode)
                ThemeChoice(Modifier.weight(1f), "Light", ThemeMode.LIGHT, themeMode, Icons.Default.LightMode, onThemeMode)
                ThemeChoice(Modifier.weight(1f), "Dark", ThemeMode.DARK, themeMode, Icons.Default.DarkMode, onThemeMode)
            }
            PreferenceSwitch(
                title = "Large text",
                subtitle = "Increase labels and controls",
                checked = largeText,
                onCheckedChange = onLargeText
            )
        }

        SettingsGroup(title = "Gameplay", icon = Icons.Default.Star) {
            PreferenceSwitch(
                title = "Colorblind symbols",
                subtitle = "Add a distinct symbol to every liquid color",
                checked = colorblindSymbols,
                onCheckedChange = onColorblindSymbols
            )
            PreferenceSwitch(
                title = "Haptics",
                subtitle = "Feel a light tick after a successful pour",
                checked = haptics,
                onCheckedChange = onHaptics
            )
        }

        SettingsGroup(title = "Privacy & support", icon = Icons.Default.Today) {
            Text(
                text = "Puzzle progress and preferences stay on this device. ColorPour is designed for a general adult audience.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (privacyOptionsAvailable) {
                TextButton(onClick = onPrivacyOptions) {
                    Text("Privacy choices")
                }
            }
            if (privacyPolicyAvailable) {
                TextButton(onClick = onOpenPolicy) {
                    Text("Privacy policy")
                }
            }
            TextButton(onClick = onFeedback) {
                Text("Send feedback")
            }
            TextButton(onClick = onHome) {
                Text("Back to game")
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp), tint = MaterialTheme.colorScheme.tertiary)
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}

@Composable
private fun ThemeChoice(
    modifier: Modifier,
    label: String,
    mode: ThemeMode,
    selected: ThemeMode,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onSelect: (ThemeMode) -> Unit
) {
    val isSelected = selected == mode
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.28f)
            )
            .border(
                1.dp,
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                RoundedCornerShape(16.dp)
            )
            .clickable { onSelect(mode) }
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
        RadioButton(selected = isSelected, onClick = { onSelect(mode) })
    }
}

@Composable
private fun PreferenceSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
