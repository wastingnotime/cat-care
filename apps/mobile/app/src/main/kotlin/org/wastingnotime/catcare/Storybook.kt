package org.wastingnotime.catcare

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlin.coroutines.coroutineContext

internal fun storybookColors(dark: Boolean, standard: ColorScheme): ColorScheme = if (dark) {
    standard.copy(
        primary = Color(0xfff4b8a4), onPrimary = Color(0xff542c2c),
        primaryContainer = Color(0xff573941), onPrimaryContainer = Color(0xfffbd9ce),
        secondary = Color(0xffdfbad6), onSecondary = Color(0xff45273f),
        secondaryContainer = Color(0xff50384a), onSecondaryContainer = Color(0xfff5def0),
        tertiary = Color(0xffffcb9b), onTertiary = Color(0xff4e3020),
        tertiaryContainer = Color(0xff5a3d2c), onTertiaryContainer = Color(0xffffe2c6),
        background = Color(0xff211920), onBackground = Color(0xfff8e9e8),
        surface = Color(0xff271d25), onSurface = Color(0xfff8e9e8),
        surfaceVariant = Color(0xff43323d), onSurfaceVariant = Color(0xffdfc4ce),
        surfaceContainerLowest = Color(0xff271d25), surfaceContainerLow = Color(0xff2a2028),
        surfaceContainer = Color(0xff31252e), surfaceContainerHigh = Color(0xff392b35),
        surfaceContainerHighest = Color(0xff43323d), surfaceBright = Color(0xff473643),
        surfaceDim = Color(0xff211920), surfaceTint = Color(0xfff4b8a4),
        outline = Color(0xffac8d9b), outlineVariant = Color(0xff624b58),
        inverseSurface = Color(0xfff5e1dd), inverseOnSurface = Color(0xff442e39),
        inversePrimary = Color(0xff85463f),
    )
} else {
    standard.copy(
        primary = Color(0xff85463f), onPrimary = Color.White,
        primaryContainer = Color(0xfff6d9ce), onPrimaryContainer = Color(0xff542e31),
        secondary = Color(0xff744f6c), onSecondary = Color.White,
        secondaryContainer = Color(0xffefddeb), onSecondaryContainer = Color(0xff4a3145),
        tertiary = Color(0xff745032), onTertiary = Color.White,
        tertiaryContainer = Color(0xfffae0c4), onTertiaryContainer = Color(0xff503420),
        background = Color(0xfffff7ef), onBackground = Color(0xff392730),
        surface = Color(0xfffff7ef), onSurface = Color(0xff392730),
        surfaceVariant = Color(0xfff1dfd8), onSurfaceVariant = Color(0xff66515a),
        surfaceContainerLowest = Color(0xfffffbf7), surfaceContainerLow = Color(0xfffff3e8),
        surfaceContainer = Color(0xfff8ebe3), surfaceContainerHigh = Color(0xfff4e4da),
        surfaceContainerHighest = Color(0xffecdacf), surfaceBright = Color(0xfffff7ef),
        surfaceDim = Color(0xffe8d8cf), surfaceTint = Color(0xff85463f),
        outline = Color(0xff876d78), outlineVariant = Color(0xffddc7ce),
        inverseSurface = Color(0xff45323c), inverseOnSurface = Color(0xfffff0ea),
        inversePrimary = Color(0xfff4b8a4),
    )
}

@Composable
internal fun StorybookPanel(content: @Composable ColumnScope.() -> Unit) {
    val dark = Paper.luminance() < .3f
    Surface(
        color = if (dark) Color(0xff30242e) else Color(0xfffff1e3),
        contentColor = Ink,
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
internal fun StorybookScene(
    moment: StorybookMoment,
    coatId: String,
    key: String,
    portraits: List<String> = emptyList(),
    stage: Int = 0,
    room: Room? = null,
    takeBloom: (Int) -> Boolean = { false },
    takePlayback: () -> Boolean,
) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val foreground = lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    val progress = remember(moment, key) { Animatable(1f) }
    LaunchedEffect(moment, key, foreground) {
        progress.snapTo(1f)
        if (foreground && takePlayback() && coroutineContext[MotionDurationScale]?.scaleFactor != 0f) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(moment.durationMillis, easing = LinearEasing))
        }
    }

    val bloom = remember(stage) { Animatable(1f) }
    LaunchedEffect(stage, foreground) {
        bloom.snapTo(1f)
        if (foreground && takeBloom(stage) && coroutineContext[MotionDurationScale]?.scaleFactor != 0f) {
            bloom.snapTo(0f)
            bloom.animateTo(1f, tween(950))
        }
    }
    val coat = CatCoat.fromId(coatId)
    val dark = Paper.luminance() < .3f
    val height = when (moment) {
        StorybookMoment.TODAY -> 124.dp
        StorybookMoment.CATS, StorybookMoment.NOTES, StorybookMoment.HISTORY -> 104.dp
        StorybookMoment.COMPLETION -> 82.dp
        else -> 158.dp
    }
    Surface(shape = RoundedCornerShape(18.dp), color = if (dark) Color(0xff493241) else Color(0xffedc5ae)) {
        Canvas(
            Modifier.fillMaxWidth().height(height).testTag("storybook-${moment.name.lowercase(java.util.Locale.ROOT)}")
        ) {
            val scale = minOf(size.width / 340f, size.height / 150f)
            clipRect {
                withTransform({
                    translate((size.width - 340f * scale) / 2, (size.height - 150f * scale) / 2)
                    scale(scale, scale, Offset.Zero)
                }) {
                    drawStoryFrame(moment, coat, dark, progress.value, portraits, stage, bloom.value, room)
                }
            }
        }
    }
}

internal val StorybookMoment.durationMillis: Int
    get() = when (this) {
        StorybookMoment.WELCOME -> 1500
        StorybookMoment.TODAY -> 1650
        StorybookMoment.CATS -> 1250
        StorybookMoment.NOTES -> 1350
        StorybookMoment.HISTORY -> 1400
        StorybookMoment.FEEDING -> 2200
        StorybookMoment.HYGIENE -> 2050
        StorybookMoment.MEASUREMENT -> 1800
        StorybookMoment.MEDICATION -> 1500
        StorybookMoment.CARE -> 1850
        StorybookMoment.OBSERVATION -> 1650
        StorybookMoment.COMPLETION -> 780
    }

internal fun DrawScope.drawStoryFrame(moment: StorybookMoment, coat: CatCoat, dark: Boolean, t: Float,
    portraits: List<String> = emptyList(), stage: Int = 0, bloom: Float = 1f, room: Room? = null,
) {
    if (moment != StorybookMoment.CATS) drawNook(dark)
    if (room != null) drawRoomDetails(room, stage, dark)
    if (moment == StorybookMoment.TODAY) drawGrowth(stage, bloom)
    val colors = StoryFur(coat)
    when (moment) {
        StorybookMoment.WELCOME -> drawWelcome(colors, t)
        StorybookMoment.TODAY -> if (room == null) drawMorningStretch(colors, dark, t) else drawRoomCat(colors, room, t)
        StorybookMoment.CATS -> drawGallery(portraits.ifEmpty { listOf(coat.id) }, t, dark)
        StorybookMoment.NOTES -> drawNotebook(colors, t)
        StorybookMoment.HISTORY -> drawCalendar(colors, t)
        StorybookMoment.FEEDING -> drawMeal(colors, t)
        StorybookMoment.HYGIENE -> drawGrooming(colors, t)
        StorybookMoment.MEASUREMENT -> drawWeighIn(colors, t)
        StorybookMoment.MEDICATION -> drawDoseLog(colors, t)
        StorybookMoment.CARE -> drawCheekRub(colors, t)
        StorybookMoment.OBSERVATION -> drawButterflyNote(colors, t)
        StorybookMoment.COMPLETION -> drawPawStamp(colors, t)
    }
}

internal fun accent(value: Float, from: Float, peak: Float, to: Float): Float =
    ease(value, from, peak) * (1f - ease(value, peak, to))

internal fun ease(value: Float, from: Float, to: Float): Float {
    val t = ((value - from) / (to - from)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun DrawScope.drawNook(dark: Boolean) {
    val frame = if (dark) Color(0xff9f7588) else Color(0xffffe7cc)
    drawRoundRect(frame, Offset(17f, 10f), Size(97f, 92f), CornerRadius(28f, 28f))
    drawRoundRect(if (dark) Color(0xff3c3e65) else Color(0xfff5ad91),
        Offset(23f, 16f), Size(85f, 80f), CornerRadius(23f, 23f))
    drawCircle(if (dark) Color(0xfff6dac4) else Color(0xffffe2a4), 12f, Offset(81f, 40f))
    drawOval(if (dark) Color(0xff666382) else Color(0xfff5c5a6), Offset(27f, 64f), Size(79f, 24f))
    drawLine(frame, Offset(65f, 17f), Offset(65f, 96f), 3f)
    drawLine(frame, Offset(23f, 58f), Offset(107f, 58f), 3f)
    drawRoundRect(frame, Offset(12f, 94f), Size(108f, 7f), CornerRadius(3f))
    drawOval(if (dark) Color(0xff68485c) else Color(0xffd99484), Offset(64f, 114f), Size(237f, 31f))
    drawOval(if (dark) Color(0xff80586b) else Color(0xfff3ad99), Offset(70f, 116f), Size(225f, 24f),
        style = Stroke(1.5f))
    drawLine(Color(0xff7a785b), Offset(300f, 105f), Offset(295f, 58f), 3f, StrokeCap.Round)
    rotate(-34f, Offset(286f, 74f)) {
        drawOval(Color(0xff969575), Offset(279f, 61f), Size(14f, 25f))
    }
    rotate(38f, Offset(304f, 73f)) {
        drawOval(Color(0xff75846a), Offset(297f, 60f), Size(15f, 25f))
    }
    drawRoundRect(Color(0xffae6d60), Offset(285f, 97f), Size(31f, 26f), CornerRadius(7f))
    drawLine(Color(0xffdc9b82), Offset(285f, 101f), Offset(316f, 101f), 4f, StrokeCap.Round)
}

internal class StoryFur(val coat: CatCoat) {
    val fur = Color(coat.color)
    val shadow = androidx.compose.ui.graphics.lerp(fur, Color(0xff3d283a), .24f)
    val patch = when (coat) {
        CatCoat.SIAMESE -> Color(0xff604a50)
        CatCoat.TUXEDO, CatCoat.CALICO -> Color(0xfff9ead9)
        else -> androidx.compose.ui.graphics.lerp(fur, Color(0xfffce3cb), .45f)
    }
    val eyes = if (coat == CatCoat.BLACK || coat == CatCoat.TUXEDO) Color(0xffedc690) else Color(0xff362635)
}

internal fun DrawScope.drawStoryHead(
    colors: StoryFur,
    center: Offset,
    angle: Float,
    earAngle: Float = 0f,
    turn: Float = 0f,
    mouth: Float = 0f,
    lick: Float = 0f,
    earFlick: Float = 0f,
    eyeHeight: Float = 10f,
) {
    val coat = colors.coat
    val fur = colors.fur
    val patch = colors.patch
    val shadow = colors.shadow
    val eyes = colors.eyes
    translate(center.x, center.y) {
        rotate(angle, Offset.Zero) {
            val ear = if (coat == CatCoat.SIAMESE) patch else fur
            for (side in listOf(-1f, 1f)) {
                rotate(side * earAngle + if (side > 0) earFlick else 0f, Offset(side * 19f, -17f)) {
                    val shape = Path().apply {
                        moveTo(side * 10f, -19f)
                        quadraticTo(side * 24f, -49f, side * 29f, -30f)
                        lineTo(side * 31f, -12f)
                        close()
                    }
                    drawPath(shape, ear)
                    drawOval(Color(0xffcd9090), Offset(side * 22f - 4f, -30f), Size(8f, 13f))
                }
            }
            drawOval(fur, Offset(-34f, -25f), Size(68f, 52f))
            when (coat) {
                CatCoat.CALICO -> {
                    drawOval(Color(0xff55414a), Offset(-28f, -20f), Size(23f, 23f))
                    drawOval(Color(0xffc27f49), Offset(9f, -22f), Size(20f, 28f))
                }
                CatCoat.ORANGE_TABBY, CatCoat.BROWN_TABBY -> {
                    for (stripe in -1..1) {
                        drawLine(shadow, Offset(stripe * 8f, -21f), Offset(stripe * 6f, -11f), 3f, StrokeCap.Round)
                    }
                }
                else -> Unit
            }
            drawOval(patch, Offset(-17f, 1f), Size(34f, 22f))
            for (side in listOf(-1f, 1f)) {
                val x = side * 13f + 4f * turn
                if (eyeHeight < 1.5f) {
                    drawArc(eyes, 0f, 180f, false, Offset(x - 5f, -3f), Size(10f, 6f), style = Stroke(2f))
                } else {
                    drawOval(eyes, Offset(x - 3f, -5f - eyeHeight / 2f), Size(6f, eyeHeight))
                }
                drawLine(shadow, Offset(side * 23f, 9f), Offset(side * 33f, 7f), 1.3f)
                drawLine(shadow, Offset(side * 23f, 13f), Offset(side * 34f, 15f), 1.3f)
            }
            drawOval(Color(0xffb46777), Offset(-4f, 6f), Size(8f, 5f))
            drawOval(Color(0xff63404f), Offset(-3f, 14f), Size(6f, 2f + 5f * mouth))
            if (lick > 0f) {
                val tip = Offset(5f * lick, 15f - 6f * lick)
                drawLine(Color(0xffdc7183), Offset(0f, 16f), tip, 6f * lick, StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawGrowth(stage: Int, bloom: Float) {
    val stem = Color(0xff657653)
    fun addition(level: Int, x: Float, y: Float, draw: DrawScope.() -> Unit) {
        if (stage < level) return
        val amount = if (stage == level) bloom else 1f
        if (amount > 0f) scale(amount, Offset(x, y), draw)
    }
    addition(1, 295f, 60f) {
        rotate(38f, Offset(295f, 60f)) {
            drawOval(Color(0xffacb87c), Offset(288f, 35f), Size(14f, 26f))
        }
    }
    addition(2, 295f, 60f) {
        drawLine(stem, Offset(295f, 60f), Offset(291f, 34f), 3f)
        rotate(-48f, Offset(293f, 50f)) {
            drawOval(stem, Offset(286f, 25f), Size(14f, 26f))
        }
    }
    fun flower(center: Offset, radius: Float) {
        repeat(6) {
            rotate(it * 60f, center) {
                drawCircle(Color(0xffbe5262), radius, center - Offset(0f, radius * 1.35f))
            }
        }
        drawCircle(Color(0xffffda83), radius, center)
    }
    addition(3, 291f, 34f) { drawCircle(Color(0xffbe5262), 6f, Offset(291f, 30f)) }
    addition(4, 291f, 30f) { flower(Offset(291f, 30f), 6f) }
    addition(5, 295f, 64f) {
        for (x in listOf(269f, 318f)) {
            drawLine(stem, Offset(295f, 64f), Offset(x, 47f), 2f)
            flower(Offset(x, 47f), 4.5f)
        }
    }
}
