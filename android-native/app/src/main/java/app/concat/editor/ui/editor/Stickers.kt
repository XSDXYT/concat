// SPDX-License-Identifier: AGPL-3.0-or-later
// SPDX-FileCopyrightText: 2026 Jareer Abdullah

package app.concat.editor.ui.editor

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.concat.editor.R
import app.concat.editor.api.ShapeCard
import app.concat.editor.ui.components.PanelLabel
import app.concat.editor.ui.components.ToolPanel
import app.concat.editor.ui.theme.ConcatColors
import app.concat.editor.ui.theme.ConcatType
import app.concat.editor.ui.theme.Radii
import app.concat.editor.ui.theme.Spacing

/** How a card is named and drawn: the window's Stickers page, line for line (media-pane.slint). */
private class CardLook(@StringRes val label: Int, val path: String)

private val LOOKS = mapOf(
    "square" to CardLook(R.string.square, "M4 4h16v16H4z"),
    "rounded" to CardLook(R.string.rounded_square, "M4 9a5 5 0 0 1 5-5h6a5 5 0 0 1 5 5v6a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5z"),
    "circle" to CardLook(R.string.circle, "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0"),
    "ring" to CardLook(R.string.ring, "M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0 M7 12a5 5 0 1 0 10 0a5 5 0 1 0 -10 0"),
    "triangle" to CardLook(R.string.triangle, "M12 4l9 16H3z"),
    "pentagon" to CardLook(R.string.pentagon, "M12 2.5l9.5 6.9-3.6 11.1H6.1L2.5 9.4z"),
    "polygon" to CardLook(R.string.hexagon, "M12 2l8.66 5v10L12 22l-8.66-5V7z"),
    "star" to CardLook(R.string.star, "M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01z"),
    "heart" to CardLook(R.string.heart, "M12 20s-8-4.5-8-11a4.5 4.5 0 0 1 8-2.8A4.5 4.5 0 0 1 20 9c0 6.5-8 11-8 11z"),
    "pill" to CardLook(R.string.pill, "M8 8h8a4 4 0 0 1 0 8H8a4 4 0 0 1 0-8z"),
    "parallelogram" to CardLook(R.string.parallelogram, "M8 5h13l-5 14H3z"),
    "trapezoid" to CardLook(R.string.trapezoid, "M8 5h8l5 14H3z"),
    "line" to CardLook(R.string.line, "M3 12h18"),
    "arrow" to CardLook(R.string.arrow, "M3 12h18 M15 6l6 6-6 6"),
    "double-arrow" to CardLook(R.string.double_arrow, "M3 12h18 M9 6l-6 6 6 6 M15 6l6 6-6 6"),
)

/** What the lane calls a card: its name here, or its id for one this build has no name for. */
@Composable
private fun stickerName(card: ShapeCard): String = LOOKS[card.id]?.let { stringResource(it.label) } ?: card.id

/**
 * The Stickers page: every card the engine offers (`shapes.list`), in its
 * order. A tap lays the figure at the playhead over the picture, on the
 * first free lane above it, and selects it.
 */
@Composable
fun StickersPanel(cards: List<ShapeCard>, onPick: (ShapeCard, String) -> Unit, onClose: () -> Unit) {
    ToolPanel(stringResource(R.string.stickers), onClose = onClose, onConfirm = onClose) {
        if (cards.isEmpty()) {
            PanelLabel(stringResource(R.string.stickers_loading))
            return@ToolPanel
        }
        LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(cards, key = { it.id }) { card ->
                val name = stickerName(card)
                StickerCard(card, name) { onPick(card, name) }
            }
        }
    }
}

@Composable
private fun StickerCard(card: ShapeCard, name: String, onClick: () -> Unit) {
    val look = LOOKS[card.id]
    val path = remember(card.id) { look?.let { PathParser().parsePathString(it.path).toPath() } }
    val tint = ConcatColors.fg
    Column(
        Modifier.width(64.dp).clip(RoundedCornerShape(Radii.md)).clickable(onClickLabel = stringResource(R.string.add_sticker, name), onClick = onClick)
            .padding(Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(Radii.sm)).background(ConcatColors.raised),
            contentAlignment = Alignment.Center,
        ) {
            if (path != null) {
                Canvas(Modifier.size(30.dp)) {
                    // The paths are drawn on a 24-unit square, as an icon is.
                    scale(size.width / 24f, size.height / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                        drawPath(path, tint, style = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }
        Text(
            name,
            style = ConcatType.caption,
            color = ConcatColors.fg,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
