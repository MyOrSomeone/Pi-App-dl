package com.example.data

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow

enum class ScaleCategory(val label: String) {
    ENGINEERING("Engineering"),
    NASA_MISSION("NASA Mission"),
    COSMIC("Cosmic Scale"),
    QUANTUM("Quantum Limit"),
}

data class PrecisionTier(
    val id: String,
    val requiredDigits: Int,
    val title: String,
    val shortTitle: String,
    val category: ScaleCategory,
    val diameterLabel: String,
    val errorSummary: String,
    val description: String,
    val missionYear: String? = null,
    val orbitScaleFraction: Float, // 0f..1f for visual canvas ring styling
)

/**
 * Maps decimal counts of π to real-world engineering margins of error,
 * NASA/JPL spacecraft missions, and cosmic-to-quantum scales.
 */
object PrecisionCatalog {

    val tiers: List<PrecisionTier> = listOf(
        PrecisionTier(
            id = "raw_integer",
            requiredDigits = 0,
            title = "Rough Carpenter (π = 3)",
            shortTitle = "Raw 3",
            category = ScaleCategory.ENGINEERING,
            diameterLabel = "1 m tabletop",
            errorSummary = "±14.1 cm off",
            description = "Using π = 3 misses a 1-meter round table's rim by more than a hand's width — about 4.5% too short.",
            orbitScaleFraction = 0.08f,
        ),
        PrecisionTier(
            id = "bicycle_wheel",
            requiredDigits = 2,
            title = "Bicycle Wheel (3.14)",
            shortTitle = "Wheel 3.14",
            category = ScaleCategory.ENGINEERING,
            diameterLabel = "70 cm wheel",
            errorSummary = "±1.1 mm off",
            description = "Good enough for school geometry and bike tires — a 1 mm gap on a spinning wheel goes unnoticed.",
            orbitScaleFraction = 0.14f,
        ),
        PrecisionTier(
            id = "precision_gear",
            requiredDigits = 4,
            title = "Swiss Chronometer Gear",
            shortTitle = "Chronometer",
            category = ScaleCategory.ENGINEERING,
            diameterLabel = "25 mm gear",
            errorSummary = "±0.8 μm off",
            description = "Accurate to less than a micron on a mechanical watch gear — finer than a single speck of dust.",
            orbitScaleFraction = 0.21f,
        ),
        PrecisionTier(
            id = "suspension_bridge",
            requiredDigits = 6,
            title = "Golden Gate Span",
            shortTitle = "Bridge Span",
            category = ScaleCategory.ENGINEERING,
            diameterLabel = "1.28 km span",
            errorSummary = "±1.2 mm off",
            description = "Across a kilometer-wide steel arch, 6 decimals keep the structural error smaller than a coin edge.",
            orbitScaleFraction = 0.28f,
        ),
        PrecisionTier(
            id = "earth_equator",
            requiredDigits = 7,
            title = "Earth's Equator",
            shortTitle = "Earth",
            category = ScaleCategory.COSMIC,
            diameterLabel = "12,742 km",
            errorSummary = "±3.8 m off",
            description = "Wrapping a tape around the whole planet at 7 decimals lands within the length of a parked sedan.",
            orbitScaleFraction = 0.35f,
        ),
        PrecisionTier(
            id = "nasa_iss",
            requiredDigits = 9,
            title = "NASA ISS Orbital Ring",
            shortTitle = "ISS Orbit",
            category = ScaleCategory.NASA_MISSION,
            diameterLabel = "13,560 km orbit",
            errorSummary = "±1.8 cm off",
            description = "Tracks the International Space Station's 408 km-high loop around Earth to under two centimeters.",
            missionYear = "1998–Present",
            orbitScaleFraction = 0.42f,
        ),
        PrecisionTier(
            id = "nasa_artemis",
            requiredDigits = 11,
            title = "NASA Artemis Lunar Loop",
            shortTitle = "Artemis",
            category = ScaleCategory.NASA_MISSION,
            diameterLabel = "768,800 km orbit",
            errorSummary = "±2.1 cm off",
            description = "Holds a full Earth-to-Moon orbital track tighter than a golf ball's diameter.",
            missionYear = "2022–Present",
            orbitScaleFraction = 0.49f,
        ),
        PrecisionTier(
            id = "nasa_jwst",
            requiredDigits = 13,
            title = "NASA James Webb (L2)",
            shortTitle = "JWST L2",
            category = ScaleCategory.NASA_MISSION,
            diameterLabel = "3.0M km ring",
            errorSummary = "±0.8 mm off",
            description = "Out at the Sun-Earth L2 point, 13 decimals pin the telescope's orbit closer than a grain of rice.",
            missionYear = "2021–Present",
            orbitScaleFraction = 0.56f,
        ),
        PrecisionTier(
            id = "nasa_voyager",
            requiredDigits = 15,
            title = "NASA JPL Voyager 1",
            shortTitle = "Voyager 1",
            category = ScaleCategory.NASA_MISSION,
            diameterLabel = "48B km span",
            errorSummary = "±3.8 cm off",
            description = "NASA's Jet Propulsion Laboratory famously uses 15 decimals (3.141592653589793). Across Voyager 1's entire orbit, the error is just 1.5 inches.",
            missionYear = "1977–Present",
            orbitScaleFraction = 0.64f,
        ),
        PrecisionTier(
            id = "nasa_new_horizons",
            requiredDigits = 18,
            title = "NASA New Horizons Kuiper",
            shortTitle = "New Horizons",
            category = ScaleCategory.NASA_MISSION,
            diameterLabel = "16B km sweep",
            errorSummary = "±12 μm off",
            description = "Beyond Pluto in the Kuiper Belt, 18 decimals narrow the circumference error below the width of a red blood cell.",
            missionYear = "2006–Present",
            orbitScaleFraction = 0.71f,
        ),
        PrecisionTier(
            id = "alpha_centauri",
            requiredDigits = 23,
            title = "Alpha Centauri System",
            shortTitle = "Centauri",
            category = ScaleCategory.COSMIC,
            diameterLabel = "8.7 light-years",
            errorSummary = "±82 nm off",
            description = "A circle reaching our nearest neighboring star system would be off by less than a single wavelength of violet light.",
            orbitScaleFraction = 0.78f,
        ),
        PrecisionTier(
            id = "milky_way",
            requiredDigits = 30,
            title = "Milky Way Galaxy",
            shortTitle = "Milky Way",
            category = ScaleCategory.COSMIC,
            diameterLabel = "105,700 ly",
            errorSummary = "±1 nm off",
            description = "Across our entire spiral galaxy, 30 decimals constrain the error to roughly ten water molecules side by side.",
            orbitScaleFraction = 0.85f,
        ),
        PrecisionTier(
            id = "observable_universe",
            requiredDigits = 39,
            title = "Observable Universe",
            shortTitle = "H-Atom Limit",
            category = ScaleCategory.COSMIC,
            diameterLabel = "93B light-years",
            errorSummary = "±1 hydrogen atom",
            description = "The classic cosmological benchmark: 39–40 digits compute the circumference of the entire observable universe to the width of a single hydrogen atom.",
            orbitScaleFraction = 0.91f,
        ),
        PrecisionTier(
            id = "proton_radius",
            requiredDigits = 48,
            title = "Universe to Proton Width",
            shortTitle = "Proton Limit",
            category = ScaleCategory.QUANTUM,
            diameterLabel = "93B ly / 10⁻¹⁵ m",
            errorSummary = "±0.8 femtometers",
            description = "Sharper than a subatomic nucleus across the whole cosmos — far beyond what any physical telescope can ever measure.",
            orbitScaleFraction = 0.95f,
        ),
        PrecisionTier(
            id = "planck_limit",
            requiredDigits = 62,
            title = "Cosmic Planck Limit",
            shortTitle = "Planck Scale",
            category = ScaleCategory.QUANTUM,
            diameterLabel = "93B ly / ℓₚ",
            errorSummary = "±1 Planck length",
            description = "At ~62 decimals, truncating π across the entire universe introduces less error than the smallest unit of space physics permits.",
            orbitScaleFraction = 0.985f,
        ),
        PrecisionTier(
            id = "pure_mathematics",
            requiredDigits = 100,
            title = "Pure Mathematical Realm",
            shortTitle = "Centurion π",
            category = ScaleCategory.QUANTUM,
            diameterLabel = "Beyond spacetime",
            errorSummary = "10⁻¹⁰⁰ relative",
            description = "Past 100 decimals, precision transcends physical reality entirely — you are exploring pure number theory and memory artistry.",
            orbitScaleFraction = 1.0f,
        ),
    )

    fun tierForDigits(digitCount: Int): PrecisionTier {
        var matched = tiers.first()
        for (tier in tiers) {
            if (digitCount >= tier.requiredDigits) {
                matched = tier
            } else {
                break
            }
        }
        return matched
    }

    fun nextTierForDigits(digitCount: Int): PrecisionTier? =
        tiers.firstOrNull { it.requiredDigits > digitCount }

    /**
     * Computes actual relative truncation error |π - π_n| / π using the verified digits string,
     * falling back to 10^-n scale for large n so display stays smooth and exact.
     */
    fun relativeErrorExponent(digitCount: Int): Int {
        if (digitCount <= 0) return -1
        if (digitCount <= 14) {
            val truncatedStr = "3." + PiDigitsProvider.DECIMALS.substring(0, digitCount)
            val truncated = truncatedStr.toDoubleOrNull() ?: 3.0
            val diff = abs(Math.PI - truncated) / Math.PI
            return if (diff > 0.0) log10(diff).toInt() else -digitCount
        }
        return -(digitCount + 1)
    }

    /**
     * Returns formatted margin of error on Earth's equator (40,075 km) or the Observable Universe
     * (8.8 × 10^26 m) for dynamic scrubbing inside Precision Lab.
     */
    fun earthErrorLabel(digitCount: Int): String {
        val circumferenceMeters = 40_075_017.0
        val relError = 0.5 * 10.0.pow(-(digitCount + 1).toDouble())
        val err = circumferenceMeters * relError
        return when {
            err >= 1_000 -> "%.1f km".format(err / 1_000)
            err >= 1 -> "%.2f m".format(err)
            err >= 1e-2 -> "%.2f cm".format(err * 100)
            err >= 1e-3 -> "%.2f mm".format(err * 1_000)
            err >= 1e-6 -> "%.2f μm".format(err * 1e6)
            err >= 1e-9 -> "%.2f nm".format(err * 1e9)
            err >= 1e-12 -> "%.2f pm".format(err * 1e12)
            else -> "10^%.0f m".format(log10(err))
        }
    }

    fun progressToNextTier(digitCount: Int): Float {
        val current = tierForDigits(digitCount)
        val next = nextTierForDigits(digitCount) ?: return 1f
        val span = (next.requiredDigits - current.requiredDigits).coerceAtLeast(1)
        return ((digitCount - current.requiredDigits).toFloat() / span).coerceIn(0f, 1f)
    }
}
