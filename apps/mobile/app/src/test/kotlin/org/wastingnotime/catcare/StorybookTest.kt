package org.wastingnotime.catcare

import java.time.*
import org.junit.Assert.*
import org.junit.Test

class StorybookTest {
    private val cats = listOf("A", "B").map { CareStore.Cat(it, it, "", "", "gray") }
    private val day = LocalDate.of(2026, 12, 15)
    private val now = day.atTime(12, 0).toInstant(ZoneOffset.UTC)

    @Test
    fun followsAgendaThenRotates() {
        fun task(cat: String, seconds: Long?) = CareStore.Task(
            cat, cat, cat, "care", seconds?.let { now.plusSeconds(it).toString() }.orEmpty(),
            "planned", 0, 0, 1,
        )
        fun pick(vararg tasks: CareStore.Task) =
            featuredCat(cats, careAgenda(tasks.toList(), now, ZoneOffset.UTC), day).id
        assertEquals("B", pick(task("A", 0), task("B", -50)))
        assertEquals("A", pick(task("B", 0), task("A", 0)))
        assertEquals("B", pick(task("A", 86400), task("B", 40)))
        assertEquals("B", pick(task("A", null), task("B", 86400)))
        assertNotEquals(pick(task("B", null)), featuredCat(cats, emptyMap(), day.plusDays(1)).id)
        assertEquals(cats.first(), featuredCat(cats.take(1), emptyMap(), day))
    }

    @Test
    fun growthCountsDistinctHouseholdDaysAcrossGaps() {
        fun entry(index: Int, type: String, cat: String) =
            CareStore.History(type, "", now.minusSeconds(index * 172800L).toString(), "$cat$index", cat, null)
        for (n in 0..31) {
            val history = mapOf(
                "A" to (0 until n).map { entry(it, if (it % 2 == 0) "completed" else "observation", "A") },
                "B" to listOf(entry(41, "cancelled", "B")) + if (n > 0) listOf(entry(0, "care", "B")) else emptyList(),
            )
            assertEquals(listOf(1, 3, 7, 14, 30).count { n >= it }, plantStage(history, ZoneOffset.UTC))
        }
    }

    @Test
    fun roomFollowsLocalClockAndKeepsCatTraits() {
        fun room(hour: Int, region: String = "BR", offset: Long = 0) =
            storyRoom("A", day.plusDays(offset).atTime(hour, 0).atZone(ZoneOffset.UTC), region)
        assertEquals(Light.entries, listOf(5, 12, 17, 20).map { room(it).light })
        assertEquals(Season.SUMMER, room(9).season)
        assertEquals(Season.WINTER, room(9, "US").season)
        val visits = (0L..5L).map { room(9, offset = it) }
        assertEquals(1, visits.map { it.tilt }.distinct().size)
        assertEquals(2, visits.map { it.pose }.distinct().size)
        assertEquals(visits[0], visits[3])
    }
}
