package org.wastingnotime.catcare

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertFalse
import org.junit.Test

class StorybookFrameTest {
    private val scenes = StorybookMoment.entries

    @Test
    fun actionsAndReducedMotionFramesStayDistinct() {
        for (coat in CatCoat.entries) {
            for (dark in listOf(false, true)) {
                // Compare at the same scale so different panel heights cannot mask a reused frame.
                val actions = scenes.map { render(it, coat, dark, .45f) }
                val resting = scenes.map { render(it, coat, dark, 1f) }
                try {
                    scenes.forEachIndexed { index, scene ->
                        val context = "$coat, dark=$dark"
                        assertFalse("$scene is static for $context", actions[index].sameAs(resting[index]))
                        for (other in 0 until index) {
                            val pair = "$scene and ${scenes[other]} for $context"
                            assertFalse("Identical action frames in $pair", actions[index].sameAs(actions[other]))
                            assertFalse("Identical endings in $pair", resting[index].sameAs(resting[other]))
                        }
                    }
                } finally {
                    actions.forEach { it.recycle() }
                    resting.forEach { it.recycle() }
                }
            }
        }
    }

    @Test
    fun galleryAndPlantStagesHaveDistinctRestingFrames() {
        for (dark in listOf(false, true)) {
            val frames = (0..5).map {
                render(StorybookMoment.TODAY, CatCoat.GRAY, dark, 1f, stage = it)
            } + (1..5).map {
                render(StorybookMoment.CATS, CatCoat.GRAY, dark, 1f, CatCoat.entries.take(it).map { coat -> coat.id })
            }
            try {
                frames.zipWithNext().forEach { (a, b) -> assertFalse(a.sameAs(b)) }
            } finally {
                frames.forEach { it.recycle() }
            }
        }
    }

    @Test
    fun roomVariationsStayVisibleWithMotionDisabled() {
        val base = Room(Light.MORNING, Season.SPRING, Pose.STRETCH, 9f)
        for (dark in listOf(false, true)) {
            val variations = listOf(
                Pose.entries.map { base.copy(pose = it) },
                Season.entries.map { base.copy(season = it) },
                Light.entries.map { base.copy(light = it) },
            )
            for (rooms in variations) {
                val frames = rooms.map {
                    render(StorybookMoment.TODAY, CatCoat.CALICO, dark, 1f, stage = 5, room = it)
                }
                try {
                    frames.zipWithNext().forEach { (a, b) -> assertFalse(a.sameAs(b)) }
                } finally {
                    frames.forEach { it.recycle() }
                }
            }
        }
    }

    private fun render(scene: StorybookMoment, coat: CatCoat, dark: Boolean, progress: Float,
                       portraits: List<String> = emptyList(), stage: Int = 0, room: Room? = null): Bitmap {
        val frame = Bitmap.createBitmap(340, 150, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(android.graphics.Canvas(frame))
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(340f, 150f)) {
            drawStoryFrame(scene, coat, dark, progress, portraits, stage, room = room)
        }
        return frame
    }
}
