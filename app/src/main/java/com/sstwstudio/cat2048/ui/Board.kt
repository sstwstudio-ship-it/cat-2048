package com.sstwstudio.cat2048.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.sstwstudio.cat2048.R
import com.sstwstudio.cat2048.domain.Direction
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameBoard(
    tiles: List<RenderTile>,
    onSwipe: (Direction) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CatPalette.board),
    ) {
        val gap = maxWidth * 0.022f
        val pad = maxWidth * 0.028f
        val cell = (maxWidth - pad * 2 - gap * 3) / 4
        val density = LocalDensity.current
        val cellPx = with(density) { cell.toPx() }
        val gapPx = with(density) { gap.toPx() }
        Box(Modifier.fillMaxSize().padding(pad)) {
            repeat(4) { row ->
                repeat(4) { col ->
                    Box(
                        Modifier
                            .offset {
                                IntOffset(
                                    ((cellPx + gapPx) * col).roundToInt(),
                                    ((cellPx + gapPx) * row).roundToInt(),
                                )
                            }
                            .size(cell)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CatPalette.emptyCell),
                    )
                }
            }
            tiles.forEach { tile ->
                key(tile.id) {
                    MovingTile(
                        tile = tile,
                        cellPx = cellPx,
                        gapPx = gapPx,
                        cell = cell,
                    )
                }
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(onSwipe) {
                        var accumulated = Offset.Zero
                        var fired = false
                        val threshold = 24.dp.toPx()
                        detectDragGestures(
                            onDragStart = {
                                accumulated = Offset.Zero
                                fired = false
                            },
                            onDragCancel = { fired = true },
                            onDrag = { change, amount ->
                                change.consume()
                                if (fired) return@detectDragGestures
                                accumulated += amount
                                val dx = accumulated.x
                                val dy = accumulated.y
                                if (abs(dx) < threshold && abs(dy) < threshold) return@detectDragGestures
                                fired = true
                                val direction = if (abs(dx) > abs(dy)) {
                                    if (dx > 0f) Direction.RIGHT else Direction.LEFT
                                } else {
                                    if (dy > 0f) Direction.DOWN else Direction.UP
                                }
                                onSwipe(direction)
                            },
                        )
                    },
            )
        }
    }
}

@Composable
private fun MovingTile(
    tile: RenderTile,
    cellPx: Float,
    gapPx: Float,
    cell: Dp,
) {
    val targetX = (cellPx + gapPx) * tile.col
    val targetY = (cellPx + gapPx) * tile.row
    val x = remember(tile.id) { Animatable(targetX) }
    val y = remember(tile.id) { Animatable(targetY) }
    LaunchedEffect(targetX, targetY, tile.spawned) {
        if (tile.spawned) {
            x.snapTo(targetX)
            y.snapTo(targetY)
        } else {
            coroutineScope {
                launch { x.animateTo(targetX, tween(140, easing = FastOutSlowInEasing)) }
                launch { y.animateTo(targetY, tween(140, easing = FastOutSlowInEasing)) }
            }
        }
    }
    val scale = remember(tile.id) { Animatable(1f) }
    val alpha = remember(tile.id) { Animatable(if (tile.spawned) 0f else 1f) }
    LaunchedEffect(tile.pulse, tile.spawned, tile.merged, tile.consumed) {
        when {
            tile.consumed -> {
                scale.snapTo(1f)
                alpha.snapTo(1f)
                delay(90)
                alpha.animateTo(0f, tween(80))
            }
            tile.spawned -> {
                alpha.snapTo(1f)
                scale.snapTo(0.18f)
                delay(60)
                scale.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = 380f))
            }
            tile.merged -> {
                alpha.snapTo(1f)
                scale.snapTo(1f)
                delay(120)
                scale.animateTo(1.16f, tween(80, easing = FastOutSlowInEasing))
                scale.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 480f))
            }
            else -> {
                alpha.snapTo(1f)
                scale.snapTo(1f)
            }
        }
    }
    CatTile(
        value = tile.value,
        modifier = Modifier
            .zIndex(if (tile.merged || tile.spawned) 2f else if (tile.consumed) 0f else 1f)
            .offset { IntOffset(x.value.roundToInt(), y.value.roundToInt()) }
            .size(cell)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            },
    )
}

@Composable
fun CatTile(
    value: Int,
    modifier: Modifier = Modifier,
) {
    val tier = CatTiers.styleFor(value)
    val shape = RoundedCornerShape(12.dp)
    val inner = RoundedCornerShape(9.dp)
    val frame = if (value >= 2048) 4.dp else 3.dp
    BoxWithConstraints(
        modifier
            .then(
                if (value >= 2048) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = Color(0xFFFFD56A),
                        spotColor = Color(0xFFFFB300),
                    )
                } else {
                    Modifier.shadow(elevation = 1.dp, shape = shape)
                },
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(tier.frameStart, tier.frameEnd)))
            .padding(frame),
    ) {
        val tileSize = maxWidth
        Box(
            Modifier
                .fillMaxSize()
                .clip(inner)
                .border(
                    width = if (value >= 2048) 1.5.dp else 0.dp,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFFF8DC), Color(0xFFFFC107), Color(0xFFFFF8DC)),
                    ),
                    shape = inner,
                ),
        ) {
            Image(
                painter = painterResource(tier.drawableRes),
                contentDescription = stringResource(R.string.tile_cd, value, tier.name),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.52f to Color.Transparent,
                            0.82f to tier.edge.copy(alpha = 0.22f),
                            1f to tier.edge.copy(alpha = 0.62f),
                        ),
                        center = center,
                        radius = size.maxDimension * 0.72f,
                    ),
                )
            }
            val digits = value.toString().length
            val fontSize = (tileSize.value * when (digits) {
                1 -> 0.30f
                2 -> 0.26f
                3 -> 0.22f
                else -> 0.175f
            }).coerceIn(11f, 28f).sp
            val badgeShape = RoundedCornerShape(8.dp)
            Box(
                Modifier
                    .padding(start = tileSize * 0.04f, top = tileSize * 0.04f)
                    .shadow(2.dp, badgeShape)
                    .clip(badgeShape)
                    .background(Brush.linearGradient(listOf(tier.badgeStart, tier.badgeEnd)))
                    .border(1.dp, Color.White.copy(alpha = 0.72f), badgeShape)
                    .padding(horizontal = tileSize * if (digits >= 4) 0.045f else 0.06f, vertical = tileSize * 0.012f),
            ) {
                androidx.compose.material3.Text(
                    text = value.toString(),
                    color = tier.badgeText,
                    fontWeight = FontWeight.Black,
                    fontSize = fontSize,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(
                        fontFeatureSettings = "tnum",
                        letterSpacing = if (digits >= 4) (-0.6).sp else 0.sp,
                        shadow = Shadow(
                            color = if (value >= 128 && value < 2048) Color(0x66000000) else Color(0x33FFFFFF),
                            offset = Offset(0f, 1f),
                            blurRadius = 1.5f,
                        ),
                    ),
                )
            }
        }
    }
}
