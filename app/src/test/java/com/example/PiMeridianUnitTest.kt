package com.example

import com.example.data.PiDigitsProvider
import com.example.data.PrecisionCatalog
import com.example.game.DailyChallengeScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PiMeridianUnitTest {

    @Test
    fun piDigits_are1000VerifiedWithKnownLandmarks() {
        assertEquals(1000, PiDigitsProvider.DECIMALS.length)
        assertEquals(100, PiDigitsProvider.blocks.size)
        assertTrue(PiDigitsProvider.DECIMALS.all { it in '0'..'9' })
        assertEquals("1415926535", PiDigitsProvider.blockAt(0).digits)
        assertEquals("8979323846", PiDigitsProvider.blockAt(1).digits)
        // Feynman point starts at 762nd decimal (0-based 761)
        assertEquals("999999", PiDigitsProvider.DECIMALS.substring(761, 767))
        // 991st..1000th decimals
        assertEquals("2164201989", PiDigitsProvider.blockAt(99).digits)
    }

    @Test
    fun precisionCatalog_mapsNasaAndCosmicMilestones() {
        assertEquals("raw_integer", PrecisionCatalog.tierForDigits(0).id)
        assertEquals("nasa_iss", PrecisionCatalog.tierForDigits(9).id)
        assertEquals("nasa_artemis", PrecisionCatalog.tierForDigits(11).id)
        assertEquals("nasa_jwst", PrecisionCatalog.tierForDigits(13).id)
        assertEquals("nasa_voyager", PrecisionCatalog.tierForDigits(15).id)
        assertEquals("observable_universe", PrecisionCatalog.tierForDigits(39).id)
        assertEquals("planck_limit", PrecisionCatalog.tierForDigits(62).id)
        assertEquals("pure_mathematics", PrecisionCatalog.tierForDigits(120).id)
    }

    @Test
    fun dailyScheduler_isDeterministicPerDate() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 14, 9, 0, 0)
        }
        val first = DailyChallengeScheduler.specForDate(cal)
        val second = DailyChallengeScheduler.specForDate(cal)
        assertEquals(first.dateKey, second.dateKey)
        assertEquals(first.mode, second.mode)
        assertEquals(first.targetScore, second.targetScore)
    }
}
