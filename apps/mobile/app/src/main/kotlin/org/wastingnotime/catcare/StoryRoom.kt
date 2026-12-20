package org.wastingnotime.catcare

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import java.time.ZonedDateTime

internal enum class Light { MORNING, AFTERNOON, DUSK, NIGHT }
internal enum class Season { WINTER, SPRING, SUMMER, AUTUMN }
internal enum class Pose { STRETCH, DOZE, WATCH, WAVE }
internal data class Room(val light: Light, val season: Season, val pose: Pose, val tilt: Float)

private val southernRegions = setOf(
    "BR", "AR", "CL", "UY", "PY", "BO", "PE", "AU", "NZ", "ZA", "NA", "BW", "LS", "SZ",
    "MG", "MZ", "AO", "ZM", "ZW", "MW", "TZ", "RW", "BI", "ID", "PG", "FJ", "WS", "TO", "MU",
)

internal fun storyRoom(id: String, time: ZonedDateTime, country: String): Room {
    val light = when (time.hour) {
        in 5..11 -> Light.MORNING
        in 12..16 -> Light.AFTERNOON
        in 17..19 -> Light.DUSK
        else -> Light.NIGHT
    }
    val shift = if (country in southernRegions) 2 else 0
    val season = Season.entries[((time.monthValue % 12) / 3 + shift) % 4]
    val seed = id.hashCode()
    val playful = seed and 1 == 0
    val special = (time.toLocalDate().toEpochDay() + seed) % 3L == 0L
    val pose = when {
        light == Light.NIGHT -> Pose.DOZE
        special -> if (playful) Pose.WAVE else Pose.WATCH
        light == Light.MORNING -> Pose.STRETCH
        light == Light.AFTERNOON -> if (playful) Pose.WATCH else Pose.DOZE
        else -> if (playful) Pose.WAVE else Pose.STRETCH
    }
    return Room(light, season, pose, if (seed and 2 == 0) 9f else -9f)
}

internal fun DrawScope.drawRoomDetails(room: Room, stage: Int, dark: Boolean) {
    val sky = when (room.light) {
        Light.MORNING -> Color(0xffffbd94)
        Light.AFTERNOON -> Color(0xff91c9cd)
        Light.DUSK -> Color(0xffca7890)
        Light.NIGHT -> Color(0xff41416b)
    }
    drawRect(sky.copy(alpha = if (dark) .14f else .26f), Offset(-1000f, 0f), Size(2340f, 150f))
    val gold = Color(0xffffdf91)
    val trim = if (dark) Color(0xff9f7588) else Color(0xffffe7cc)
    drawRoundRect(sky, Offset(23f,16f), Size(85f,80f), CornerRadius(23f))
    drawCircle(gold, 12f, Offset(84f,39f))
    if (room.light == Light.NIGHT) {
        drawCircle(sky, 11f, Offset(89f,35f))
        for (x in listOf(37f, 47f, 55f)) drawCircle(Color.White, 1.4f, Offset(x, 28f + x % 13f))
    }
    for (i in 0..3) {
        val at = Offset(37f + i * 18f, 74f + (i % 2) * 8f)
        when (room.season) {
            Season.WINTER -> drawCircle(Color.White, 2.5f, at)
            Season.SPRING -> {
                repeat(5) { rotate(it * 72f, at) { drawCircle(Color(0xffffdde1), 3f, at - Offset(0f,4f)) } }
                drawCircle(gold, 2f, at)
            }
            Season.SUMMER -> drawArc(Color(0xff32665c), 180f, 180f, true, at - Offset(12f,0f), Size(26f,28f))
            Season.AUTUMN -> rotate(30f + i * 38f, at) {
                drawOval(Color(0xffac4f32), at - Offset(4f,8f), Size(8f,16f))
                drawLine(gold, at, at + Offset(0f,8f), 1f)
            }
        }
    }
    drawLine(trim, Offset(65f,17f), Offset(65f,96f), 3f)
    drawLine(trim, Offset(23f,58f), Offset(107f,58f), 3f)
    if (stage >= 2) {
        val yarn = Offset(58f,124f)
        drawLine(Color(0xff994961), yarn, Offset(29f,136f), 2f)
        drawCircle(Color(0xff994961), 13f, yarn)
        repeat(3) { rotate(it * 57f, yarn) {
            drawOval(Color(0xffeea9a4), yarn - Offset(6f,11f), Size(12f,22f), style = Stroke(1.4f))
        } }
    }
    if (stage >= 3) {
        drawRoundRect(Color(0xff42716c), Offset(25f,84f), Size(56f,14f), CornerRadius(7f))
        repeat(5) { drawCircle(gold, 1.6f, Offset(33f + it * 10f,91f)) }
    }
    if (stage >= 4) {
        drawRoundRect(Color(0xff835066), Offset(226f,23f), Size(34f,37f), CornerRadius(4f))
        drawRect(trim, Offset(230f,27f), Size(26f,29f))
        drawCircle(Color(0xff925369), 6f, Offset(243f,46f))
        repeat(3) { drawCircle(Color(0xff925369), 2.4f, Offset(237f + it * 6f,36f - (it%2)*2f)) }
    }
    if (stage >= 5) {
        drawArc(Color(0xff835066), 0f, 180f, false, Offset(116f,-12f), Size(148f,28f), style = Stroke(1.5f))
        repeat(7) {
            val angle = (it + 1) * Math.PI / 8
            val bulb = Offset(190f + 74f*kotlin.math.cos(angle).toFloat(), 3f + 14f*kotlin.math.sin(angle).toFloat())
            drawCircle(gold.copy(alpha=.22f), 7f, bulb)
            drawCircle(gold, 3f, bulb)
        }
    }
}

internal fun DrawScope.drawRoomCat(c: StoryFur, room: Room, t: Float) {
    val settle = ease(t, .05f, .85f)
    val peek = accent(t, .1f, .45f, .95f)
    when (room.pose) {
        Pose.STRETCH -> drawMorningStretch(c, room.light == Light.DUSK, t)
        Pose.DOZE -> {
            drawOval(c.shadow, Offset(112f,70f), Size(120f,61f))
            drawOval(c.fur, Offset(115f,68f - peek*3f), Size(110f,57f))
            paw(c, Offset(207f,123f))
            drawStoryHead(c, Offset(201f,84f + 12f*settle), room.tilt, eyeHeight = 8f*(1f-settle))
            drawArc(c.shadow, 10f, 160f, false, Offset(116f,86f), Size(68f,38f), style = Stroke(12f, cap = StrokeCap.Round))
        }
        Pose.WATCH, Pose.WAVE -> {
            val wave = room.pose == Pose.WAVE
            translate(170f,133f) { seatedBody(c, wave) }
            drawStoryHead(c, Offset(170f - 7f*settle,66f), room.tilt * settle,
                turn = if (wave) peek else -settle, earFlick = peek*18f)
            if (wave) {
                val tip = Offset(194f + 24f*peek, 123f - 52f*peek)
                drawLine(c.fur, Offset(182f,98f), tip, 16f, StrokeCap.Round)
                paw(c, tip)
            }
        }
    }
}
