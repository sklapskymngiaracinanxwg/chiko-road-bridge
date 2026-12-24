package com.vaqdodo1.gudbot.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.AccentHighlight
import com.vaqdodo1.gudbot.core.theme.BoardField
import com.vaqdodo1.gudbot.core.theme.CartCrimson
import com.vaqdodo1.gudbot.core.theme.RailIron
import com.vaqdodo1.gudbot.core.theme.WoodDark
import com.vaqdodo1.gudbot.core.theme.WoodFace
import com.vaqdodo1.gudbot.core.theme.cartColor
import com.vaqdodo1.gudbot.domain.model.BridgeState
import com.vaqdodo1.gudbot.domain.model.Cart
import com.vaqdodo1.gudbot.domain.model.CellKind
import com.vaqdodo1.gudbot.domain.model.Ghost
import com.vaqdodo1.gudbot.domain.model.KickDir
import com.vaqdodo1.gudbot.domain.model.TrackCell

private val GateFill = Color(0xFF121922)

@Composable
fun BoardCanvas(
    cells: List<List<TrackCell>>,
    carts: List<Cart>,
    queue: List<Cart>,
    ghosts: List<Ghost>,
    cellSize: Dp,
    frame: Dp,
    showMarkers: Boolean,
    moveMillis: Int,
    interactive: Boolean,
    onCellTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = cells.size
    val cols = cells.firstOrNull()?.size ?: 0
    if (rows == 0 || cols == 0) return

    val angles = FloatArray(rows * cols)
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val cell = cells[r][c]
            val target = if (cell.kind == CellKind.BRIDGE && cell.bridge == BridgeState.RAISED) {
                38f
            } else {
                0f
            }
            angles[r * cols + c] = animateFloatAsState(
                targetValue = target,
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                label = SPAN_LABEL
            ).value
        }
    }

    val boardLabel = stringResource(R.string.board_desc)
    val barnLabel = stringResource(R.string.barn_desc)
    val shape = RoundedCornerShape(14.dp)
    val spriteSize = cellSize * 0.72f
    val spriteInset = (cellSize - spriteSize) / 2

    Box(
        modifier = modifier
            .size(cellSize * cols + frame * 2, cellSize * rows + frame * 2)
            .clip(shape)
            .background(BoardField)
            .border(2.dp, WoodDark, shape)
            .padding(frame)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cell = cellSize.toPx()
            var grain = 0f
            val grainGap = 9.dp.toPx()
            while (grain < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.03f),
                    start = Offset(0f, grain),
                    end = Offset(size.width, grain),
                    strokeWidth = 1f
                )
                grain += grainGap
            }
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val left = c * cell
                    val top = r * cell
                    val track = cells[r][c]
                    when (track.kind) {
                        CellKind.GATE -> drawGate(left, top, cell)
                        CellKind.RAIL -> drawRail(left, top, cell)
                        CellKind.BRIDGE -> {
                            drawRail(left, top, cell)
                            drawSpan(
                                left,
                                top,
                                cell,
                                angles[r * cols + c],
                                track.kick,
                                showMarkers
                            )
                        }
                        CellKind.BLOCK -> drawBlock(left, top, cell)
                        CellKind.EMPTY -> drawVoid(left, top, cell)
                        CellKind.BARN -> drawBarnPlate(left, top, cell, cartColor(track.barnColor))
                    }
                }
            }
            for (slot in queue.take(3).withIndex()) {
                val cart = slot.value
                val cx = cart.gateCol * cell + cell / 2f
                val cy = cell * 0.30f + slot.index * cell * 0.16f
                drawCircle(
                    color = cartColor(cart.colorIndex),
                    radius = cell * 0.10f,
                    center = Offset(cx, cy)
                )
            }
            for (ghost in ghosts) {
                val cx = ghost.col * cell + cell / 2f
                val cy = ghost.row * cell + cell / 2f
                drawCircle(
                    color = cartColor(ghost.colorIndex).copy(alpha = 0.34f),
                    radius = cell * 0.26f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = cartColor(ghost.colorIndex).copy(alpha = 0.70f),
                    radius = cell * 0.26f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        for (c in 0 until cols) {
            val barn = cells[rows - 1][c]
            if (barn.kind != CellKind.BARN) continue
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = barnLabel,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(
                        x = cellSize * c + (cellSize - cellSize * 0.76f) / 2,
                        y = cellSize * (rows - 1) + (cellSize - cellSize * 0.76f) / 2
                    )
                    .size(cellSize * 0.76f)
            )
        }

        for (cart in carts) {
            key(cart.id) {
                val x = animateDpAsState(
                    targetValue = cellSize * cart.col,
                    animationSpec = tween(moveMillis, easing = LinearEasing),
                    label = CART_LABEL
                ).value
                val y = animateDpAsState(
                    targetValue = cellSize * cart.row,
                    animationSpec = tween(moveMillis, easing = LinearEasing),
                    label = CART_LABEL
                ).value
                CartSprite(
                    colorIndex = cart.colorIndex,
                    express = cart.express,
                    size = spriteSize,
                    modifier = Modifier.offset(x = x + spriteInset, y = y + spriteInset)
                )
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .semantics { contentDescription = boardLabel }
                .pointerInput(interactive, cells) {
                    if (!interactive) return@pointerInput
                    val step = cellSize.toPx()
                    detectTapGestures { offset ->
                        val col = (offset.x / step).toInt().coerceIn(0, cols - 1)
                        val row = (offset.y / step).toInt().coerceIn(0, rows - 1)
                        onCellTap(row, col)
                    }
                }
        )
    }
}

private fun DrawScope.drawGate(left: Float, top: Float, cell: Float) {
    val inset = 3f
    drawRoundRect(
        color = GateFill,
        topLeft = Offset(left + inset, top + inset),
        size = Size(cell - inset * 2, cell - inset * 2),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    drawRoundRect(
        color = WoodDark,
        topLeft = Offset(left + inset, top + inset),
        size = Size(cell - inset * 2, cell - inset * 2),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(width = 1.5.dp.toPx())
    )
}

private fun DrawScope.drawRail(left: Float, top: Float, cell: Float) {
    val inset = cell * 0.27f
    val width = 3.dp.toPx()
    drawLine(RailIron, Offset(left + inset, top), Offset(left + inset, top + cell), width)
    drawLine(
        RailIron,
        Offset(left + cell - inset, top),
        Offset(left + cell - inset, top + cell),
        width
    )
    var y = top + cell * 0.18f
    while (y < top + cell) {
        drawLine(
            RailIron.copy(alpha = 0.55f),
            Offset(left + inset * 0.6f, y),
            Offset(left + cell - inset * 0.6f, y),
            2.dp.toPx()
        )
        y += cell * 0.3f
    }
}

private fun DrawScope.drawSpan(
    left: Float,
    top: Float,
    cell: Float,
    angle: Float,
    kick: KickDir,
    showMarkers: Boolean
) {
    val cx = left + cell / 2f
    val cy = top + cell / 2f
    val plankWidth = cell * 0.80f
    val plankHeight = cell * 0.26f
    val direction = if (kick == KickDir.LEFT) -1f else 1f
    rotate(degrees = angle * direction, pivot = Offset(cx, cy)) {
        drawRoundRect(
            color = WoodFace,
            topLeft = Offset(cx - plankWidth / 2f, cy - plankHeight / 2f),
            size = Size(plankWidth, plankHeight),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        drawRoundRect(
            color = AccentHighlight.copy(alpha = 0.30f),
            topLeft = Offset(cx - plankWidth / 2f, cy - plankHeight / 2f),
            size = Size(plankWidth, plankHeight * 0.34f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawCircle(
            color = AccentGold,
            radius = 2.4.dp.toPx(),
            center = Offset(cx - plankWidth / 2f + 5.dp.toPx(), cy)
        )
        drawCircle(
            color = AccentGold,
            radius = 2.4.dp.toPx(),
            center = Offset(cx + plankWidth / 2f - 5.dp.toPx(), cy)
        )
    }
    if (showMarkers && angle > 12f) {
        val tipX = cx + direction * cell * 0.42f
        val path = Path()
        path.moveTo(tipX, cy)
        path.lineTo(tipX - direction * cell * 0.17f, cy - cell * 0.13f)
        path.lineTo(tipX - direction * cell * 0.17f, cy + cell * 0.13f)
        path.close()
        drawPath(path = path, color = AccentGold.copy(alpha = 0.88f))
    }
}

private fun DrawScope.drawBlock(left: Float, top: Float, cell: Float) {
    val center = Offset(left + cell / 2f, top + cell / 2f)
    drawCircle(color = WoodDark, radius = cell * 0.30f, center = center)
    drawCircle(
        color = CartCrimson.copy(alpha = 0.40f),
        radius = cell * 0.34f,
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )
}

private fun DrawScope.drawVoid(left: Float, top: Float, cell: Float) {
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(left + 4f, top + 4f),
        size = Size(cell - 8f, cell - 8f),
        cornerRadius = CornerRadius(6.dp.toPx())
    )
}

private fun DrawScope.drawBarnPlate(left: Float, top: Float, cell: Float, color: Color) {
    drawRoundRect(
        color = color.copy(alpha = 0.22f),
        topLeft = Offset(left + 2f, top + 2f),
        size = Size(cell - 4f, cell - 4f),
        cornerRadius = CornerRadius(7.dp.toPx())
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(left + 2f, top + 2f),
        size = Size(cell - 4f, cell - 4f),
        cornerRadius = CornerRadius(7.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )
}

private const val SPAN_LABEL = "span-angle"
private const val CART_LABEL = "cart-move"
