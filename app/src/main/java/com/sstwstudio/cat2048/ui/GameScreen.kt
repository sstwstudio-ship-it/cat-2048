package com.sstwstudio.cat2048.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.sstwstudio.cat2048.R

@Composable
fun Cat2048App(viewModel: GameViewModel) {
    val ui = viewModel.ui
    Box(Modifier.fillMaxSize()) {
    Box(
        Modifier
            .fillMaxSize()
            .background(CatPalette.background)
            .systemBarsPadding(),
    ) {
        if (ui.showEncyclopedia) {
            EncyclopediaScreen(
                unlocked = ui.unlocked,
                onBack = viewModel::closeEncyclopedia,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            GameScreen(
                ui = ui,
                tiles = viewModel.renderTiles(),
                onSwipe = viewModel::onSwipe,
                onUndo = viewModel::onUndo,
                onRestart = viewModel::onRestartClicked,
                onToggleMute = viewModel::toggleMute,
                onOpenEncyclopedia = viewModel::openEncyclopedia,
            )
        }
    }
    if (!ui.showEncyclopedia && ui.state.winCelebrationPending) {
        WinDialog(
            score = ui.state.score,
            onContinue = viewModel::continueAfterWin,
            onNewGame = viewModel::startNewGame,
        )
    } else if (!ui.showEncyclopedia && ui.state.isGameOver) {
        val bestValue = ui.state.tiles.maxOfOrNull { it.value } ?: 2
        val named = CatTiers.all.firstOrNull { it.value == bestValue }
        val highest = if (named != null) {
            stringResource(R.string.highest_cat_named, named.name, named.value)
        } else {
            bestValue.toString()
        }
        GameOverDialog(
            score = ui.state.score,
            best = ui.state.bestScore,
            highestCat = highest,
            onPlayAgain = viewModel::startNewGame,
        )
    }
    if (ui.showRestartConfirm) {
        RestartDialog(
            onConfirm = viewModel::startNewGame,
            onDismiss = viewModel::dismissRestart,
        )
    }
    }
}

@Composable
private fun GameScreen(
    ui: UiState,
    tiles: List<RenderTile>,
    onSwipe: (com.sstwstudio.cat2048.domain.Direction) -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 720.dp
        val horizontal = if (maxWidth < 360.dp) 12.dp else 16.dp
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = horizontal),
        ) {
            Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
            Header(
                muted = ui.muted,
                titleSize = if (compact) 22 else 28,
                onToggleMute = onToggleMute,
                onOpenEncyclopedia = onOpenEncyclopedia,
            )
            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScorePill(
                    label = stringResource(R.string.score_label),
                    value = ui.state.score,
                    compact = compact,
                    modifier = Modifier.weight(1f),
                )
                ScorePill(
                    label = stringResource(R.string.best_label),
                    value = ui.state.bestScore,
                    compact = compact,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = ui.state.canUndo,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CatPalette.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CatPalette.ink,
                        disabledContentColor = CatPalette.inkSoft.copy(alpha = 0.4f),
                    ),
                ) {
                    Text(stringResource(R.string.undo), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onRestart,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CatPalette.button,
                        contentColor = CatPalette.buttonText,
                    ),
                ) {
                    Text(stringResource(R.string.restart), fontWeight = FontWeight.Bold)
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = if (compact) 6.dp else 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val side = minOf(maxWidth, maxHeight)
                    GameBoard(
                        tiles = tiles,
                        onSwipe = onSwipe,
                        modifier = Modifier
                            .size(side)
                            .align(Alignment.Center),
                    )
                }
            }
            Text(
                text = stringResource(R.string.hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (compact) 6.dp else 10.dp),
                textAlign = TextAlign.Center,
                color = CatPalette.inkSoft,
                fontSize = if (compact) 12.sp else 14.sp,
            )
        }
    }
}

@Composable
private fun Header(
    muted: Boolean,
    titleSize: Int,
    onToggleMute: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
) {
    val muteCd = stringResource(if (muted) R.string.cd_unmute else R.string.cd_mute)
    val bookCd = stringResource(R.string.cd_encyclopedia)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.app_name),
            color = CatPalette.ink,
            fontWeight = FontWeight.Black,
            fontSize = titleSize.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier.semantics { contentDescription = muteCd },
        ) {
            VolumeGlyph(muted = muted)
        }
        TextButton(
            onClick = onOpenEncyclopedia,
            modifier = Modifier.semantics { contentDescription = bookCd },
        ) {
            Text(
                text = stringResource(R.string.encyclopedia),
                color = CatPalette.ink,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ScorePill(
    label: String,
    value: Int,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF6E7D4))
            .padding(horizontal = 12.dp, vertical = if (compact) 4.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = CatPalette.inkSoft, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(
            text = value.toString(),
            color = CatPalette.ink,
            fontWeight = FontWeight.Black,
            fontSize = if (compact) 20.sp else 24.sp,
            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
fun EncyclopediaScreen(
    unlocked: Set<Int>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backCd = stringResource(R.string.cd_back)
    Column(modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.semantics { contentDescription = backCd },
            ) {
                BackGlyph()
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.encyclopedia_title),
                    color = CatPalette.ink,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                )
                Text(
                    text = stringResource(
                        R.string.encyclopedia_progress,
                        CatTiers.all.count { it.value in unlocked },
                        CatTiers.all.size,
                    ),
                    color = CatPalette.inkSoft,
                    fontSize = 13.sp,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(CatTiers.all, key = { it.value }) { tier ->
                EncyclopediaCard(tier = tier, unlocked = tier.value in unlocked)
            }
        }
    }
}

@Composable
private fun EncyclopediaCard(tier: CatTier, unlocked: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (unlocked) {
            CatTile(
                value = tier.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tier.name,
                color = CatPalette.ink,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        } else {
            val lockedCd = stringResource(R.string.locked_cd)
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .semantics { contentDescription = lockedCd }
                    .clip(RoundedCornerShape(12.dp))
                    .background(CatPalette.locked)
                    .border(2.dp, CatPalette.lockedInk.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                LockedCatSilhouette(Modifier.fillMaxSize().padding(12.dp))
                Text(
                    text = stringResource(R.string.locked_name),
                    color = CatPalette.inkSoft,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.locked_name),
                color = CatPalette.inkSoft,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun LockedCatSilhouette(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val color = CatPalette.lockedInk
        val w = size.width
        val h = size.height
        drawCircle(color, radius = w * 0.16f, center = Offset(w * 0.38f, h * 0.22f))
        drawCircle(color, radius = w * 0.16f, center = Offset(w * 0.62f, h * 0.22f))
        drawCircle(color, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.38f))
        drawOval(color, topLeft = Offset(w * 0.18f, h * 0.48f), size = Size(w * 0.64f, h * 0.40f))
    }
}

@Composable
private fun WinDialog(score: Int, onContinue: () -> Unit, onNewGame: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        containerColor = CatPalette.card,
        titleContentColor = CatPalette.ink,
        textContentColor = CatPalette.ink,
        shape = RoundedCornerShape(28.dp),
        title = { Text(stringResource(R.string.win_title), fontWeight = FontWeight.Black) },
        text = { Text(stringResource(R.string.win_body, score)) },
        confirmButton = {
            TextButton(onClick = onContinue) {
                Text(stringResource(R.string.continue_game), fontWeight = FontWeight.Bold, color = CatPalette.button)
            }
        },
        dismissButton = {
            TextButton(onClick = onNewGame) {
                Text(stringResource(R.string.new_game), color = CatPalette.inkSoft)
            }
        },
    )
}

@Composable
private fun GameOverDialog(
    score: Int,
    best: Int,
    highestCat: String,
    onPlayAgain: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        containerColor = CatPalette.card,
        titleContentColor = CatPalette.ink,
        textContentColor = CatPalette.ink,
        shape = RoundedCornerShape(28.dp),
        title = { Text(stringResource(R.string.game_over_title), fontWeight = FontWeight.Black) },
        text = { Text(stringResource(R.string.game_over_body, score, best, highestCat)) },
        confirmButton = {
            TextButton(onClick = onPlayAgain) {
                Text(stringResource(R.string.play_again), fontWeight = FontWeight.Bold, color = CatPalette.button)
            }
        },
    )
}

@Composable
private fun RestartDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CatPalette.card,
        titleContentColor = CatPalette.ink,
        textContentColor = CatPalette.ink,
        shape = RoundedCornerShape(28.dp),
        title = { Text(stringResource(R.string.restart_title), fontWeight = FontWeight.Black) },
        text = { Text(stringResource(R.string.restart_body)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.restart), fontWeight = FontWeight.Bold, color = CatPalette.button)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = CatPalette.inkSoft)
            }
        },
    )
}

@Composable
private fun VolumeGlyph(muted: Boolean) {
    Canvas(Modifier.size(24.dp)) {
        val color = CatPalette.ink
        val body = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.38f)
            lineTo(size.width * 0.32f, size.height * 0.38f)
            lineTo(size.width * 0.50f, size.height * 0.20f)
            lineTo(size.width * 0.50f, size.height * 0.80f)
            lineTo(size.width * 0.32f, size.height * 0.62f)
            lineTo(size.width * 0.12f, size.height * 0.62f)
            close()
        }
        drawPath(body, color)
        if (muted) {
            val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color, Offset(size.width * 0.62f, size.height * 0.34f), Offset(size.width * 0.90f, size.height * 0.66f), stroke.width, cap = StrokeCap.Round)
            drawLine(color, Offset(size.width * 0.90f, size.height * 0.34f), Offset(size.width * 0.62f, size.height * 0.66f), stroke.width, cap = StrokeCap.Round)
        } else {
            drawArc(
                color = color,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(size.width * 0.40f, size.height * 0.30f),
                size = Size(size.width * 0.30f, size.height * 0.40f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(size.width * 0.32f, size.height * 0.16f),
                size = Size(size.width * 0.52f, size.height * 0.68f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
private fun BackGlyph() {
    Canvas(Modifier.size(24.dp)) {
        val color = CatPalette.ink
        val stroke = 2.4.dp.toPx()
        drawLine(color, Offset(size.width * 0.62f, size.height * 0.22f), Offset(size.width * 0.32f, size.height * 0.50f), stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.32f, size.height * 0.50f), Offset(size.width * 0.62f, size.height * 0.78f), stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.32f, size.height * 0.50f), Offset(size.width * 0.78f, size.height * 0.50f), stroke, cap = StrokeCap.Round)
    }
}
