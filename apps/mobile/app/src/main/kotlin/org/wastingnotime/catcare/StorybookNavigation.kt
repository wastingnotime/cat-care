package org.wastingnotime.catcare

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val paper = Color(0xfffff0d1)
private val plum = Color(0xff87586e)
private val jade = Color(0xff35675c)

internal fun DrawScope.drawWelcome(colors: StoryFur, t: Float) {
    val peek = ease(t, .02f, .32f)
    val lift = ease(t, .49f, .81f)
    val head = Offset(170f, 150f - 44f * peek - 43f * lift)
    clipRect(0f, 0f, 340f, 105f) {
        drawCircle(colors.fur, 41f, head + Offset(0f, 56f))
        scale(1.23f, head) {
            drawStoryHead(colors, head, -9f * lift, eyeHeight = 10f * (1f - accent(t, .84f, .91f, .99f)))
        }
    }
    drawRoundRect(Color(0xffa66050), Offset(54f, 106f), Size(232f, 41f), CornerRadius(8f))
    drawRoundRect(Color(0xffc38368), Offset(47f, 103f), Size(246f, 13f), CornerRadius(5f))
    repeat(2) { side ->
        val grip = ease(t, .29f + .11f * side, .45f + .11f * side)
        val center = Offset(135f + 70f * side, 114f - 12f * grip)
        if (grip > 0f) scale(1.2f * grip, center) { paw(colors, center) }
    }
}

internal fun DrawScope.drawPortrait(colors: StoryFur, t: Float) {
    val turn = ease(t, .06f, .60f)
    val swing = 41f * sin(15f * t) * (1f - t) * (1f - t)
    drawOval(plum, Offset(93f, 6f), Size(154f, 138f))
    val opening = Path().apply { addOval(Rect(99f, 12f, 241f, 138f)) }
    drawPath(opening, paper)
    clipPath(opening) {
        drawOval(colors.fur, Offset(118f, 98f), Size(104f, 77f))
        val collar = Path().apply {
            moveTo(128f, 101f)
            quadraticTo(170f, 121f, 212f, 101f)
        }
        drawPath(collar, jade, style = Stroke(11f))
        rotate(swing, Offset(170f, 111f)) {
            drawLine(plum, Offset(170f, 110f), Offset(170f, 121f), 3f)
            drawCircle(Color(0xffffcd70), 11f, Offset(170f, 124f))
            drawCircle(plum, 4f, Offset(170f, 126f))
            for (toe in -1..1) drawCircle(plum, 1.6f, Offset(170f + 4f * toe, if (toe == 0) 119f else 120f))
        }
    }
    val head = Offset(157f + 13f * turn, 72f - 6f * turn)
    scale(1.48f, head) {
        drawStoryHead(colors, head, -13f * (1f - turn), turn = -1.25f * (1f - turn),
            eyeHeight = 10f * (1f - accent(t, .5f, .61f, .75f)))
    }
}

private fun DrawScope.drawPage(left: Float, top: Float, width: Float, height: Float) {
    drawRoundRect(paper, Offset(left, top), Size(width, height), CornerRadius(3f))
    repeat(3) { row ->
        val y = top + height * (.25f + .23f * row)
        drawLine(plum, Offset(left + width * .17f, y), Offset(left + width * .77f, y), 2f, StrokeCap.Round)
    }
}

internal fun DrawScope.drawNotebook(colors: StoryFur, t: Float) {
    val open = ease(t, .13f, .71f)
    val settle = ease(t, .62f, .9f)
    translate(160f, 125f) { seatedBody(colors, raisedPaw = true) }
    drawStoryHead(colors, Offset(160f, 60f + 3f * settle), 9f - 19f * open, turn = 1f - 2f * open)

    // The cover pivots around the spine. Keep the paw on the same point as it turns.
    val hinge = 176f
    val reach = cos(PI * open).toFloat()
    val lift = sin(PI * open).toFloat()
    drawRoundRect(plum, Offset(hinge - 3f, 89f), Size(77f, 49f), CornerRadius(5f))
    drawPage(hinge + 2f, 92f, 69f, 42f)
    if (abs(reach) > .001f) scale(reach, 1f, Offset(hinge, 89f)) {
        val top = 89f - 18f * lift
        drawRoundRect(plum, Offset(hinge, top), Size(74f, 49f), CornerRadius(4f))
        if (reach > 0f) {
            drawRoundRect(Color(0xffe7ac65), Offset(hinge + 19f, top + 9f), Size(36f, 10f), CornerRadius(2f))
        } else {
            drawPage(hinge + 2f, top + 3f, 69f, 42f)
        }
    }
    val foot = Offset(hinge + 43f * reach, 109f - 18f * lift + 11f * settle)
    drawLine(colors.fur, Offset(173f - 29f * open, 89f), foot, 15f, StrokeCap.Round)
    paw(colors, foot)
}

private fun DrawScope.calendarPage(day: Int) {
    drawRoundRect(paper, Offset.Zero, Size(88f, 80f), CornerRadius(6f))
    drawRoundRect(Color(0xffac6358), Offset.Zero, Size(88f, 17f), CornerRadius(4f))
    repeat(10) { slot ->
        val center = Offset(16f + (slot % 5) * 14f, 37f + (slot / 5) * 18f)
        if (slot == day) drawCircle(jade, 6f, center) else drawCircle(Color(0xffdfb494), 3f, center)
    }
}

internal fun DrawScope.drawCalendar(colors: StoryFur, t: Float) {
    val follow = accent(t, .09f, .30f, .48f) + accent(t, .49f, .70f, .9f)
    translate(128f, 129f) { seatedBody(colors) }
    drawStoryHead(colors, Offset(128f + 6f * follow, 65f - 11f * follow),
        angle = 12f - 21f * follow, turn = 1f - .4f * follow, earAngle = 8f * follow)
    translate(190f, 45f) {
        drawRoundRect(plum, Offset(-3f, -3f), Size(94f, 88f), CornerRadius(6f))
        calendarPage(9)
        // Earlier dates fall forward from behind the rings, each covering the previous date.
        repeat(2) { index ->
            val flip = ease(t, .06f + .41f * index, .46f + .41f * index)
            val height = -cos(PI * flip).toFloat()
            if (flip > 0f && abs(height) > .001f) {
                val stretch = if (height < 0f) height * .45f * flip * 2f else height
                scale(1f, stretch, Offset.Zero) { calendarPage(if (index == 0) 5 else 2) }
            }
        }
        for (x in listOf(17f, 71f)) drawLine(plum, Offset(x, -7f), Offset(x, 7f), 6f, StrokeCap.Round)
    }
}

internal fun DrawScope.drawButterflyNote(colors: StoryFur, t: Float) {
    val fly = ease(t, .06f, .86f)
    val arc = sin(PI * fly).toFloat()
    val butterfly = Offset(80f + 169f * fly, 41f - 19f * arc + 48f * ease(fly, .65f, 1f))
    translate(152f, 129f) { seatedBody(colors) }
    drawStoryHead(colors, Offset(146f + 12f * fly, 61f + 9f * fly + 14f * arc), angle = -14f + 29f * fly,
        turn = ((butterfly.x - 152f) / 48f).coerceIn(-1f, 1f),
        earFlick = 19f * accent(t, .09f, .23f, .55f), eyeHeight = 10f + 3f * fly)
    rotate(-9f, Offset(228f, 109f)) { drawPage(192f, 86f, 72f, 46f) }
    translate(butterfly.x, butterfly.y) {
        val wing = 8f + 4f * sin(t * 39f) * (1f - fly)
        for (side in listOf(-1f, 1f)) rotate(side * 34f, Offset.Zero) {
            drawOval(jade, Offset(side * wing * .7f - wing, -18f), Size(2f * wing, 22f))
            drawCircle(Color(0xfff9cb74), 3f, Offset(side * wing * .8f, -9f))
            drawCircle(jade, 5f, Offset(side * 4f, 4f))
        }
        drawLine(Color(0xff412739), Offset(0f, -8f), Offset(0f, 6f), 3f, StrokeCap.Round)
    }
}

internal fun DrawScope.drawGallery(coats: List<String>, t: Float, dark: Boolean) {
    val count = minOf(4, coats.size)
    val width = minOf(164f, 328f / count)
    val trim = if (dark) Color(0xffae8493) else Color(0xffcc8e79)
    drawLine(trim, Offset(-500f, 130f), Offset(840f, 130f), 3f)
    repeat(count) { i ->
        val x = 170f + (i - (count - 1) / 2f) * width
        val y = if (count < 3) 75f else if (i % 2 == 0) 68f else 82f
        val center = Offset(x, y)
        val size = width / 164f
        drawLine(trim, Offset(x, 0f), center, 2f)
        drawCircle(trim, 4f, Offset(x, y - 69f * size))
        val turn = ease(t, i * .065f, 1f)
        rotate((if (i % 2 == 0) -5f else 5f) * (1f - turn), center) {
            translate(x - 170f, y - 75f) {
                scale(size, Offset(170f, 75f)) {
                    if (i < 3) {
                        drawPortrait(StoryFur(CatCoat.fromId(coats[i])), turn)
                    } else {
                        drawOval(plum, Offset(93f, 6f), Size(154f, 138f))
                        drawOval(paper, Offset(99f, 12f), Size(142f, 126f))
                        val label = "+${coats.size - 3}"
                        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            textAlign = android.graphics.Paint.Align.CENTER
                            color = 0xff65394d.toInt()
                            textSize = 52f
                            textSize *= minOf(1f, 116f / measureText(label))
                        }
                        drawContext.canvas.nativeCanvas.drawText(label, 170f, 75f - (paint.ascent() + paint.descent()) / 2, paint)
                    }
                }
            }
        }
    }
}
