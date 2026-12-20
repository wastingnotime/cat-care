package org.wastingnotime.catcare

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.exp

private val paper = Color(0xfffff0d1)
private val plum = Color(0xff87586e)
private val jade = Color(0xff35675c)
private val clay = Color(0xffac6358)

internal fun DrawScope.drawMeal(colors: StoryFur, t: Float) {
    val lean = ease(t, .06f, .33f) * (1f - ease(t, .66f, .86f))
    val bite = accent(t, .31f, .39f, .48f) + accent(t, .50f, .58f, .67f)
    val lick = accent(t, .83f, .91f, .995f)
    val tail = Path().apply {
        moveTo(130f, 105f)
        quadraticTo(71f, 114f, 85f, 76f - 12f * lick)
    }
    drawPath(tail, colors.shadow, style = Stroke(12f, cap = StrokeCap.Round))
    drawOval(colors.fur, Offset(98f, 66f), Size(104f, 58f))
    drawLine(colors.fur, Offset(164f, 93f), Offset(186f + 24f * lean, 93f), 54f, StrokeCap.Round)
    if (colors.coat == CatCoat.CALICO) {
        drawCircle(Color(0xffbd7949), 16f, Offset(123f, 97f))
        drawCircle(Color(0xff55414a), 12f, Offset(145f, 82f))
    }
    paw(colors, Offset(155f, 120f))
    paw(colors, Offset(180f, 122f))
    drawStoryHead(colors, Offset(190f + 43f * lean, 72f + 20f * lean + 7f * bite),
        angle = 12f * lean, eyeHeight = 10f * (1f - maxOf(lean, lick)), mouth = bite, lick = lick)

    translate(231f, 114f) {
        drawOval(Color(0xff9f675f), Offset(-26f, 11f), Size(52f, 8f))
        val bowl = Path().apply {
            moveTo(-26f, 0f)
            quadraticTo(-23f, 21f, 0f, 19f)
            quadraticTo(20f, 20f, 26f, 0f)
            close()
        }
        drawPath(bowl, plum)
        drawOval(Color(0xffd6a9ba), Offset(-27f, -6f), Size(54f, 13f))
        drawOval(Color(0xff704b60), Offset(-20f, -3f), Size(40f, 8f))
        val first = 1f - ease(t, .38f, .45f)
        val second = 1f - ease(t, .57f, .64f)
        repeat(5) { i ->
            val amount = when (i) {
                0 -> 1f
                1, 4 -> second
                else -> first
            }
            if (amount > 0f) drawCircle(Color(0xffe6a546), 3.6f * amount, Offset(-14f + 7f * i, 1f - 3f * bite))
        }
    }
}

internal fun DrawScope.drawGrooming(colors: StoryFur, t: Float) {
    val raise = ease(t, .08f, .31f)
    val wash = ease(t, .39f, .65f)
    val lower = ease(t, .70f, .94f)
    translate(164f, 129f) { seatedBody(colors, raisedPaw = true) }
    drawStoryHead(colors, Offset(164f, 61f), angle = -12f * raise + 28f * wash - 15f * lower,
        eyeHeight = 10f * (1f - ease(t, .18f, .36f) + .75f * lower), lick = accent(t, .21f, .32f, .41f))
    val foot = Offset(176f - 8f * raise + 18f * wash + 7f * lower, 124f - 40f * raise - 36f * wash + 45f * lower)
    drawLine(colors.fur, Offset(176f, 101f), foot, 17f, StrokeCap.Round)
    paw(colors, foot)
    drawRoundRect(plum, Offset(221f, 112f), Size(55f, 17f), CornerRadius(5f))
    drawRoundRect(Color(0xffcc99a6), Offset(218f, 101f), Size(55f, 14f), CornerRadius(5f))
    drawLine(paper, Offset(225f, 108f), Offset(264f, 108f), 1.5f)
    if (wash > 0f) {
        val sparkle = Path().apply {
            moveTo(0f, -10f)
            quadraticTo(1f, -1f, 8f, 0f)
            quadraticTo(1f, 1f, 0f, 10f)
            quadraticTo(-1f, 1f, -8f, 0f)
            quadraticTo(-1f, -1f, 0f, -10f)
        }
        translate(218f, 41f) { scale(wash, Offset.Zero) { drawPath(sparkle, paper) } }
        translate(234f, 63f) { scale(.7f * wash, Offset.Zero) { drawPath(sparkle, paper) } }
    }
}

internal fun DrawScope.drawWeighIn(colors: StoryFur, t: Float) {
    val crouch = accent(t, .01f, .12f, .24f)
    val step = ease(t, .14f, .51f)
    val hop = accent(t, .12f, .32f, .51f)
    val landing = accent(t, .49f, .55f, .68f)
    drawRoundRect(plum, Offset(119f, 108f), Size(133f, 27f), CornerRadius(7f))
    drawRoundRect(jade, Offset(119f, 104f + 3f * landing), Size(133f, 13f), CornerRadius(6f))
    val floor = 127f - 24f * step + 3f * landing
    val tuck = 9f * crouch + 11f * hop + 7f * landing
    translate(93f + 87f * step, floor - 21f * hop) {
        scale(.91f, Offset.Zero) {
            rotate(13f * hop, Offset.Zero) {
                seatedBody(colors, raisedPaw = true)
                val foot = Offset(12f + 18f * hop, -5f - 9f * hop)
                drawLine(colors.fur, Offset(9f, -26f), foot, 14f, StrokeCap.Round)
                paw(colors, foot)
            }
            drawStoryHead(colors, Offset(7f * crouch + 17f * hop, -65f + tuck), angle = 6f * hop,
                turn = crouch + hop, earAngle = 12f * landing)
        }
    }
    drawOval(plum, Offset(160f, 102f), Size(52f, 38f))
    drawOval(paper, Offset(164f, 105f), Size(44f, 32f))
    val pivot = Offset(186f, 124f)
    for (tick in -2..2) rotate(tick * 32f, pivot) {
        drawLine(plum, Offset(186f, 110f), Offset(186f, 113f), 2f, StrokeCap.Round)
    }
    // The dial reacts only after contact. The illustration never displays a fabricated weight.
    val elapsed = (t - .49f).coerceAtLeast(0f)
    val angle = 22f - 82f * cos(22f * elapsed) * exp(-7f * elapsed)
    rotate(angle, pivot) { drawLine(clay, pivot, Offset(186f, 112f), 3f, StrokeCap.Round) }
    drawCircle(plum, 3f, pivot)
}

internal fun DrawScope.drawDoseLog(colors: StoryFur, t: Float) {
    val notice = ease(t, .14f, .36f)
    val nod = accent(t, .55f, .76f, .96f)
    translate(124f, 130f) { seatedBody(colors) }
    drawStoryHead(colors, Offset(120f + 12f * notice, 62f + 9f * nod), angle = 7f * notice - 11f * nod, turn = notice,
        earFlick = 32f * accent(t, .32f, .47f, .74f), eyeHeight = 10f * (1f - accent(t, .68f, .78f, .93f)))

    drawRoundRect(paper, Offset(218f, 46f), Size(61f, 79f), CornerRadius(6f))
    drawRoundRect(jade, Offset(230f, 41f), Size(36f, 11f), CornerRadius(4f))
    for (y in listOf(65f, 75f)) drawLine(plum, Offset(231f, y), Offset(265f, y), 2f, StrokeCap.Round)
    val down = ease(t, .25f, .35f)
    val up = ease(t, .35f, .54f)
    val start = Offset(242f, 98f)
    val corner = Offset(250f, 106f)
    if (down > 0f) drawLine(jade, start, start + (corner - start) * down, 5f, StrokeCap.Round)
    if (up > 0f) drawLine(jade, corner, corner + Offset(17f, -18f) * up, 5f, StrokeCap.Round)

    drawRoundRect(plum, Offset(179f, 76f), Size(53f, 53f), CornerRadius(8f))
    drawRoundRect(clay, Offset(177f, 67f), Size(57f, 15f), CornerRadius(4f))
    drawRoundRect(paper, Offset(185f, 87f), Size(41f, 27f), CornerRadius(3f))
    rotate(-35f, Offset(205f, 101f)) {
        drawRoundRect(Color(0xffda8f82), Offset(192f, 96f), Size(26f, 10f), CornerRadius(5f))
        drawLine(plum, Offset(205f, 96f), Offset(205f, 106f), 2f)
    }
}
