package com.colorpour.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorpour.app.BuildConfig
import com.colorpour.app.GameMode
import com.colorpour.app.MainViewModel
import com.colorpour.app.Screen
import com.colorpour.app.ads.AdBanner
import com.colorpour.app.ads.AdsController
import com.colorpour.app.data.ThemeMode
import com.colorpour.app.domain.GameState

private val liquidColors = listOf(
    Color(0xFFE53935),
    Color(0xFFFF8F00),
    Color(0xFFFFD600),
    Color(0xFF43A047),
    Color(0xFF00ACC1),
    Color(0xFF1E88E5),
    Color(0xFF3949AB),
    Color(0xFF8E24AA),
    Color(0xFFD81B60),
    Color(0xFF6D4C41),
    Color(0xFF78909C),
    Color(0xFF7CB342)
)

private val colorSymbols = listOf("●", "▲", "■", "◆", "★", "♥", "♣", "♠", "✚", "✖", "⬟", "☾")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPourApp(viewModel: MainViewModel) {
    val activity = LocalActivity.current
    val haptics = LocalHapticFeedback.current
    val snackbarHost = remember { SnackbarHostState() }
    val screen = viewModel.screen

    BackHandler(enabled = screen !is Screen.Home) { viewModel.goHome() }
    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbarHost.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    fun showRewarded(onReward: () -> Unit) {
        if (activity == null) {
            viewModel.showMessage("A video is not available right now.")
        } else {
            AdsController.showRewarded(
                activity = activity,
                onReward = onReward,
                onUnavailable = { viewModel.showMessage("A video is not available right now.") }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (val current = screen) {
                            Screen.Home -> "ColorPour"
                            Screen.Settings -> "Settings"
                            is Screen.Game -> when (val mode = current.mode) {
                                is GameMode.Level -> "Level ${mode.level}"
                                is GameMode.Extreme -> "Extreme ${mode.level}"
                                GameMode.Daily -> "Daily Challenge"
                            }
                        }
                    )
                },
                navigationIcon = {
                    if (screen !is Screen.Home) {
                        IconButton(onClick = viewModel::goHome) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (screen == Screen.Home) {
                        IconButton(onClick = viewModel::openSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (screen !is Screen.Settings) AdBanner()
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        when (val current = screen) {
            Screen.Home -> HomeScreen(
                level = viewModel.progress.currentLevel,
                extremeLevel = viewModel.progress.extremeLevel,
                hints = viewModel.progress.hintBalance,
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
                onThemeChange = viewModel::setThemeMode,
                onLargeTextChange = viewModel::setLargeText,
                onHapticsChange = viewModel::setHaptics,
                onColorblindSymbolsChange = viewModel::setColorblindSymbols,
                onPrivacyOptions = {
                    activity?.let(AdsController::showPrivacyOptions)
                },
                onOpenPolicy = {
                    runCatching {
                        activity?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)))
                    }.onFailure { viewModel.showMessage("No app can open the privacy policy link.") }
                },
                onFeedback = {
                    runCatching {
                        activity?.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:materialmate.app@gmail.com?subject=ColorPour%20feedback")))
                    }.onFailure { viewModel.showMessage("No email app is available.") }
                },
                modifier = Modifier.padding(padding)
            )
            is Screen.Game -> {
                val game = viewModel.gameState
                if (viewModel.isLoading || game == null) {
                    Box(
                        modifier = Modifier.padding(padding).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Preparing puzzle…", style = MaterialTheme.typography.titleMedium)
                    }
                } else {
                    GameScreen(
                        game = game,
                        hintBalance = viewModel.progress.hintBalance,
                        largeText = viewModel.progress.largeText,
                        isExtreme = current.mode is GameMode.Extreme,
                        colorblindSymbols = viewModel.progress.colorblindSymbols,
                        hintMove = viewModel.hintMove,
                        isFindingHint = viewModel.isFindingHint,
                        onUndo = {
                            if (!viewModel.undo() && game.undosLeft == 0) {
                                showRewarded { viewModel.addUndos(3) }
                            }
                        },
                        onRestart = viewModel::restartPuzzle,
                        onHint = viewModel::requestHint,
                        onAddTube = { showRewarded(viewModel::addTube) },
                        onTapTube = { index ->
                            val oldMoves = game.moves
                            viewModel.tapTube(index)
                            if (viewModel.progress.haptics && (viewModel.gameState?.moves ?: oldMoves) > oldMoves) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        modifier = Modifier.padding(padding)
                    )
                    if (viewModel.hintOfferVisible) {
                        AlertDialog(
                            onDismissRequest = viewModel::dismissHintOffer,
                            title = { Text("Need a hint?") },
                            text = { Text("Watch a short video for +1 hint.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    viewModel.dismissHintOffer()
                                    showRewarded(viewModel::grantHint)
                                }) {
                                    Text("Watch video")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = viewModel::dismissHintOffer) { Text("Not now") }
                            }
                        )
                    }
                    if (viewModel.isStuck) {
                        AlertDialog(
                            onDismissRequest = {},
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
                                                showRewarded { viewModel.addUndos(3) }
                                            }
                                        },
                                        enabled = game.history.isNotEmpty() || game.undosLeft == 0
                                    ) {
                                        Text("Undo")
                                    }
                                    TextButton(
                                        onClick = { showRewarded(viewModel::addTube) },
                                        enabled = !game.extraTubeUsed
                                    ) {
                                        Text("+1 Tube")
                                    }
                                }
                            }
                        )
                    }
                    if (game.board.isSolved) {
                        AlertDialog(
                            onDismissRequest = {},
                            title = { Text("Puzzle sorted!") },
                            text = { Text("Completed in ${game.moves} moves.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    if (current.mode == GameMode.Daily) {
                                        viewModel.finishDaily()
                                    } else {
                                        viewModel.nextAfterWin {
                                            activity?.let(AdsController::onNaturalBreak)
                                        }
                                    }
                                }) {
                                    Text(
                                        when (current.mode) {
                                            GameMode.Daily -> "Done"
                                            is GameMode.Extreme -> "Next Extreme"
                                            is GameMode.Level -> "Next level"
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    level: Int,
    extremeLevel: Int,
    hints: Int,
    dailyStreak: Int,
    bestStreak: Int,
    dailySolved: Boolean,
    onPlay: () -> Unit,
    onExtreme: () -> Unit,
    onDaily: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Sort the colors", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Pour each color into its own tube. Plan ahead, make space, and enjoy a calm logic puzzle.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(64.dp)) {
            Text("Play Level $level", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onExtreme,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("Extreme · Level $extremeLevel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Card(
            onClick = onDaily,
            enabled = !dailySolved,
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Daily ColorPour", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(if (dailySolved) "Solved today — come back tomorrow" else "One fresh color puzzle every day")
                Text("🔥 $dailyStreak day streak     Best $bestStreak")
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$hints hints available", fontWeight = FontWeight.SemiBold)
                Text("Progress saves on your device. No account needed.")
            }
        }
    }
}

@Composable
private fun GameScreen(
    game: GameState,
    hintBalance: Int,
    largeText: Boolean,
    isExtreme: Boolean = false,
    colorblindSymbols: Boolean,
    hintMove: Pair<Int, Int>?,
    isFindingHint: Boolean,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onAddTube: () -> Unit,
    onTapTube: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${game.moves} moves", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("${game.board.tubes.size} tubes", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (game.board.strict) {
            Text(
                if (isExtreme) {
                    "Extreme: 1 spare tube, colors move only if they all fit"
                } else {
                    "Hard mode: a color moves only if it all fits"
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        GameToolbar(
            game = game,
            hintBalance = hintBalance,
            largeText = largeText,
            isFindingHint = isFindingHint,
            onUndo = onUndo,
            onRestart = onRestart,
            onHint = onHint,
            onAddTube = onAddTube
        )
        if (hintMove != null) {
            Text(
                "Try tube ${hintMove.first + 1} → ${hintMove.second + 1}",
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val perRow = (maxWidth / 49.dp).toInt().coerceIn(1, 7)
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                game.board.tubes.chunked(perRow).forEachIndexed { rowIndex, rowTubes ->
                    val firstTubeIndex = rowIndex * perRow
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowTubes.forEachIndexed { tubeIndex, _ ->
                            val index = firstTubeIndex + tubeIndex
                            TubeView(
                                board = game.board,
                                index = index,
                                selected = game.selected == index,
                                highlightedFrom = hintMove?.first == index,
                                highlightedTo = hintMove?.second == index,
                                colorblindSymbols = colorblindSymbols,
                                onClick = { onTapTube(index) },
                                modifier = Modifier.padding(horizontal = 3.dp)
                            )
                        }
                    }
                }
            }
        }
        Text(
            if (game.selected == null) "Tap a tube to select it."
            else "Choose a tube with a matching color or empty space.",
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GameToolbar(
    game: GameState,
    hintBalance: Int,
    largeText: Boolean,
    isFindingHint: Boolean,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onAddTube: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (largeText || maxWidth < 400.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    UndoToolbarButton(
                        undosLeft = game.undosLeft,
                        enabled = game.history.isNotEmpty() || game.undosLeft == 0,
                        onClick = onUndo,
                        modifier = Modifier.weight(1f)
                    )
                    RestartToolbarButton(onClick = onRestart, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HintToolbarButton(
                        hintBalance = hintBalance,
                        isFindingHint = isFindingHint,
                        onClick = onHint,
                        modifier = Modifier.weight(1f)
                    )
                    AddTubeToolbarButton(
                        enabled = !game.extraTubeUsed,
                        onClick = onAddTube,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                UndoToolbarButton(
                    undosLeft = game.undosLeft,
                    enabled = game.history.isNotEmpty() || game.undosLeft == 0,
                    onClick = onUndo,
                    modifier = Modifier.weight(1f)
                )
                RestartToolbarButton(onClick = onRestart, modifier = Modifier.weight(1f))
                HintToolbarButton(
                    hintBalance = hintBalance,
                    isFindingHint = isFindingHint,
                    onClick = onHint,
                    modifier = Modifier.weight(1f)
                )
                AddTubeToolbarButton(
                    enabled = !game.extraTubeUsed,
                    onClick = onAddTube,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun UndoToolbarButton(
    undosLeft: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text("Undo $undosLeft", maxLines = 1, overflow = TextOverflow.Clip)
    }
}

@Composable
private fun RestartToolbarButton(onClick: () -> Unit, modifier: Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text("Restart", maxLines = 1, overflow = TextOverflow.Clip)
    }
}

@Composable
private fun HintToolbarButton(
    hintBalance: Int,
    isFindingHint: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isFindingHint,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(if (isFindingHint) "..." else "Hint $hintBalance", maxLines = 1, overflow = TextOverflow.Clip)
    }
}

@Composable
private fun AddTubeToolbarButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text("+Tube", maxLines = 1, overflow = TextOverflow.Clip)
    }
}

@Composable
private fun TubeView(
    board: com.colorpour.app.domain.Board,
    index: Int,
    selected: Boolean,
    highlightedFrom: Boolean,
    highlightedTo: Boolean,
    colorblindSymbols: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lift by animateDpAsState(if (selected) (-10).dp else 0.dp, label = "tubeLift")
    val borderColor = when {
        selected -> MaterialTheme.colorScheme.primary
        highlightedFrom -> MaterialTheme.colorScheme.secondary
        highlightedTo -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }
    val tube = board.tubes[index]
    val completed = tube.size == board.capacity && tube.all { it == tube.first() }
    val tubeShape = RoundedCornerShape(
        topStart = 6.dp,
        topEnd = 6.dp,
        bottomStart = 20.dp,
        bottomEnd = 20.dp
    )
    val blocksBottomToTop = buildList<Pair<Int?, Int>> {
        var position = 0
        while (position < tube.size) {
            val colorId = tube[position]
            var count = 1
            while (position + count < tube.size && tube[position + count] == colorId) {
                count++
            }
            add(colorId to count)
            position += count
        }
        if (tube.size < board.capacity) add(null to board.capacity - tube.size)
    }
    Column(
        modifier = modifier.offset(y = lift).width(43.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(168.dp)
                .clip(tubeShape)
                .border(if (selected || highlightedFrom || highlightedTo) 3.dp else 2.dp, borderColor, tubeShape)
        ) {
            Column(Modifier.fillMaxSize()) {
                blocksBottomToTop.asReversed().forEach { (colorId, count) ->
                    val liquid = colorId?.let { liquidColors[it % liquidColors.size] } ?: Color.Transparent
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(count.toFloat()).background(liquid),
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorblindSymbols && colorId != null) {
                            Text(
                                colorSymbols[colorId % colorSymbols.size],
                                color = if (colorId == 2 || colorId == 11) Color(0xFF182033) else Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = if (completed) "✓" else "${index + 1}",
            style = MaterialTheme.typography.labelSmall,
            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    largeText: Boolean,
    haptics: Boolean,
    colorblindSymbols: Boolean,
    onThemeChange: (ThemeMode) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onColorblindSymbolsChange: (Boolean) -> Unit,
    onPrivacyOptions: () -> Unit,
    onOpenPolicy: () -> Unit,
    onFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Appearance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        ThemeMode.entries.forEach { mode ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onThemeChange(mode) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = themeMode == mode, onClick = { onThemeChange(mode) })
                Text(mode.name.lowercase().replaceFirstChar { it.uppercase() })
            }
        }
        HorizontalDivider()
        PreferenceSwitch("Large text", largeText, onLargeTextChange)
        PreferenceSwitch("Haptics", haptics, onHapticsChange)
        PreferenceSwitch("Colorblind symbols", colorblindSymbols, onColorblindSymbolsChange)
        HorizontalDivider()
        if (AdsController.privacyOptionsRequired) {
            OutlinedButton(onClick = onPrivacyOptions, modifier = Modifier.fillMaxWidth()) {
                Text("Privacy options")
            }
        }
        if (BuildConfig.PRIVACY_POLICY_URL.isNotBlank()) {
            OutlinedButton(onClick = onOpenPolicy, modifier = Modifier.fillMaxWidth()) {
                Text("Privacy policy")
            }
        }
        OutlinedButton(onClick = onFeedback, modifier = Modifier.fillMaxWidth()) {
            Text("Send feedback")
        }
        Spacer(Modifier.height(4.dp))
        Text("ColorPour ${BuildConfig.VERSION_NAME}", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PreferenceSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
