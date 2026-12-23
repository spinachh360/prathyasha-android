package com.prathyasha.prayer

import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.ui.buildRosarySteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RosaryStepsTest {

    @Test
    fun totalStepCount_matchesFullFiveDecadeRosary() {
        val steps = buildRosarySteps()
        // Opening (7): Sign of Cross, Creed, Our Father, 3 Hail Marys, Glory Be
        // 5 Decades (5 * 13 = 65): Our Father, 10 Hail Marys, Glory Be, Fatima
        // Closing (2): Hail Holy Queen, Sign of Cross
        assertEquals(74, steps.size)
    }

    @Test
    fun openingAndClosing_followTraditionalSequence() {
        val steps = buildRosarySteps()
        val openingIds = steps.take(7).map { it.prayerId }
        assertEquals(
            listOf(
                "sign_of_cross",
                "creed",
                "our_father",
                "hail_mary",
                "hail_mary",
                "hail_mary",
                "glory_be"
            ),
            openingIds
        )

        val closingIds = steps.takeLast(2).map { it.prayerId }
        assertEquals(listOf("hail_holy_queen", "sign_of_cross"), closingIds)
    }

    @Test
    fun eachDecade_hasOneOurFatherTenHailMarysGloryBeAndFatima() {
        val steps = buildRosarySteps()
        for (decade in 1..5) {
            val decadeSteps = steps.filter { it.decadeNumber == decade }
            assertEquals("Decade $decade should have 13 steps", 13, decadeSteps.size)
            assertEquals("our_father", decadeSteps.first().prayerId)
            val hailMarys = decadeSteps.subList(1, 11)
            assertEquals((1..10).toList(), hailMarys.map { it.beadInDecade })
            assertEquals(List(10) { "hail_mary" }, hailMarys.map { it.prayerId })
            assertEquals("glory_be", decadeSteps[11].prayerId)
            assertEquals("fatima_prayer", decadeSteps[12].prayerId)
        }
    }

    @Test
    fun everyStepPrayerId_existsInPrathyashaContent() {
        val steps = buildRosarySteps()
        steps.forEach { step ->
            assertNotNull(
                "Missing prayer for id=${step.prayerId}",
                PrathyashaContent.getPrayerById(step.prayerId)
            )
        }
    }
}
