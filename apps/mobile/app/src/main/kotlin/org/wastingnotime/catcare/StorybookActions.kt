package org.wastingnotime.catcare

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

internal fun DrawScope.paw(colors: StoryFur, center: Offset) {
    translate(center.x, center.y) {
        drawOval(colors.patch, Offset(-12f, -8f), Size(24f, 16f))
        for (x in listOf(-4f, 4f)) {
            drawLine(colors.shadow, Offset(x, 4f), Offset(x, 8f), 1.3f, StrokeCap.Round)
        }
    }
}

internal fun DrawScope.drawMorningStretch(colors: StoryFur, dark: Boolean, t: Float) {
    val bow = ease(t, .05f, .66f)
    val wake = ease(t, .68f, .98f)
    val yawn = accent(t, .14f, .47f, .79f)
    val beam = Path().apply {
        moveTo(24f, 58f)
        lineTo(107f, 58f)
        lineTo(232f, 138f)
        lineTo(90f, 138f)
        close()
    }
    val light = if (dark) Color(0xffaaa9ef) else Color(0xffffefac)
    drawPath(beam, light.copy(alpha = .06f + (if (dark) .16f else .42f) * bow))

    val hips = Offset(132f, 98f - 18f * bow)
    val tail = Path().apply {
        moveTo(hips.x, hips.y)
        cubicTo(87f, hips.y, 93f, 71f - 50f * bow, 113f, 77f - 50f * bow)
    }
    drawPath(tail, colors.shadow, style = Stroke(11f, cap = StrokeCap.Round))
    drawOval(colors.fur, hips - Offset(32f, 27f + 8f * bow), Size(64f, 54f + 16f * bow))
    drawLine(colors.fur, hips, Offset(176f + 17f * bow, 97f + 8f * bow), 44f, StrokeCap.Round)
    drawLine(colors.fur, hips, Offset(125f, 118f), 19f, StrokeCap.Round)
    if (colors.coat == CatCoat.CALICO) {
        drawCircle(Color(0xffbd7949), 16f, hips - Offset(10f, 2f))
        drawCircle(Color(0xff55414a), 10f, hips + Offset(15f, -9f))
    }
    paw(colors, Offset(125f, 121f))
    repeat(2) { side ->
        val foot = Offset(189f + 51f * bow + 10f * side, 118f + 6f * side)
        drawLine(if (side == 0) colors.shadow else colors.fur,
            Offset(172f, 103f + 6f * side), foot, 14f, StrokeCap.Round)
        paw(colors, foot)
    }
    drawStoryHead(colors, Offset(177f + 22f * bow, 87f + 10f * bow - 14f * wake),
        angle = 6f * bow, eyeHeight = 10f * wake, mouth = 1.45f * yawn)
}

// Local origin is the floor between the front paws.
internal fun DrawScope.seatedBody(colors: StoryFur, raisedPaw: Boolean = false) {
    val tail = Path().apply {
        moveTo(-9f, -14f)
        cubicTo(-76f, -1f, -79f, -21f, -65f, -36f)
    }
    drawPath(tail, colors.shadow, style = Stroke(12f, cap = StrokeCap.Round))
    drawCircle(colors.fur, 33f, Offset(-10f, -30f))
    drawOval(colors.fur, Offset(-26f, -73f), Size(52f, 66f))
    if (colors.coat == CatCoat.CALICO) {
        drawCircle(Color(0xffbd7949), 13f, Offset(-26f, -29f))
        drawCircle(Color(0xff55414a), 9f, Offset(-16f, -15f))
    }
    drawOval(colors.patch, Offset(-17f, -53f), Size(34f, 48f))
    drawOval(colors.shadow, Offset(-47f, -13f), Size(36f, 14f))
    paw(colors, Offset(-10f, -5f))
    if (!raisedPaw) paw(colors, Offset(12f, -5f))
}

internal fun DrawScope.drawCheekRub(colors: StoryFur, t: Float) {
    val approach = ease(t, 0f, .47f)
    val nuzzle = ease(t, .12f, .62f)
    val rub = accent(t, .46f, .71f, .96f)
    translate(154f, 128f) { seatedBody(colors, raisedPaw = false) }
    drawStoryHead(colors, Offset(154f + 16f * nuzzle, 60f + 9f * nuzzle - 7f * rub),
        angle = 17f * nuzzle + 8f * rub, turn = 1f - nuzzle, eyeHeight = 10f * (1f - ease(t, .34f, .54f)))

    translate(234f - 37f * approach, 72f) {
        val hand = Path().apply {
            moveTo(60f, 40f)
            quadraticTo(24f, 41f, 9f, 20f)
            quadraticTo(-11f, 3f, 0f, -27f)
            quadraticTo(4f, -34f, 8f, -28f)
            quadraticTo(15f, -32f, 16f, -24f)
            quadraticTo(23f, -25f, 22f, -16f)
            lineTo(20f, 1f)
            lineTo(26f, -8f)
            quadraticTo(35f, -14f, 34f, -4f)
            lineTo(30f, 9f)
            lineTo(60f, 15f)
            close()
        }
        val outline = Color(0xffa66254)
        drawPath(hand, outline, style = Stroke(3f))
        drawPath(hand, Color(0xfff4af8a))
        drawLine(outline, Offset(8f, -28f), Offset(6f, -10f), 1.2f)
        drawLine(outline, Offset(16f, -24f), Offset(14f, -8f), 1.2f)
        rotate(10f, Offset(50f, 28f)) {
            val plum = Color(0xff87586e)
            val sleeve = Brush.horizontalGradient(listOf(plum, plum.copy(alpha = 0f)), 66f, 100f)
            drawLine(sleeve, Offset(48f, 28f), Offset(100f, 28f), 37f)
            drawLine(Color(0xffbf8594), Offset(53f, 11f), Offset(53f, 45f), 3f)
        }
    }
    if (nuzzle > 0f) translate(119f, 36f - 9f * nuzzle) {
        scale(nuzzle, Offset.Zero) {
            val heart = Path().apply {
                moveTo(0f, 10f)
                cubicTo(-25f, -6f, -3f, -14f, 0f, -4f)
                cubicTo(6f, -14f, 23f, -5f, 0f, 10f)
            }
            drawPath(heart, Color(0xffba495b))
        }
    }
}

internal fun DrawScope.drawPawStamp(colors: StoryFur, t: Float) {
    val press = ease(t, .05f, .37f)
    val lift = ease(t, .44f, .79f)
    val impact = accent(t, .30f, .43f, .59f)
    translate(141f, 126f) { seatedBody(colors, raisedPaw = true) }
    drawStoryHead(colors, Offset(141f + 6f * (press - lift), 58f + 5f * impact), angle = -8f + 12f * press, turn = press,
        eyeHeight = 10f * (1f - accent(t, .22f, .37f, .60f)))

    val ink = Color(0xff35675c)
    val stamp = Offset(204f, 101f)
    scale(1f - .18f * impact, stamp) {
        drawCircle(ink, 32f, stamp)
        drawCircle(Color(0xfffff0d1), 27f, stamp)
        val down = ease(t, .39f, .49f)
        val up = ease(t, .49f, .69f)
        val start = stamp + Offset(-15f, 0f)
        val corner = stamp + Offset(-4f, 10f)
        if (down > 0f) drawLine(ink, start, start + (corner - start) * down, 7f, StrokeCap.Round)
        if (up > 0f) drawLine(ink, corner, corner + Offset(22f, -24f) * up, 7f, StrokeCap.Round)
    }
    if (impact > 0f) for (angle in listOf(-53f, 0f, 53f)) {
        rotate(angle, stamp) {
            drawLine(ink, Offset(204f, 68f), Offset(204f, 68f - 13f * impact), 4f, StrokeCap.Round)
        }
    }
    val foot = Offset(174f + 30f * press - 33f * lift, 64f + 37f * press - 28f * lift)
    drawLine(colors.fur, Offset(154f, 96f), foot, 19f, StrokeCap.Round)
    scale(1.4f, foot) { paw(colors, foot) }
}
