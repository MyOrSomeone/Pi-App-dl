package com.example.data

/**
 * Provides the first 1,000 mathematically verified fractional digits of π
 * (computed via the Gauss–Legendre algorithm), indexed 0-based internally
 * and 1-based for user display (#001 = '1', #002 = '4', ..., #1000 = '9').
 */
object PiDigitsProvider {

    val DECIMALS: String = buildString(1000) {
        append("14159265358979323846264338327950288419716939937510")
        append("58209749445923078164062862089986280348253421170679")
        append("82148086513282306647093844609550582231725359408128")
        append("48111745028410270193852110555964462294895493038196")
        append("44288109756659334461284756482337867831652712019091")
        append("45648566923460348610454326648213393607260249141273")
        append("72458700660631558817488152092096282925409171536436")
        append("78925903600113305305488204665213841469519415116094")
        append("33057270365759591953092186117381932611793105118548")
        append("07446237996274956735188575272489122793818301194912")
        append("98336733624406566430860213949463952247371907021798")
        append("60943702770539217176293176752384674818467669405132")
        append("00056812714526356082778577134275778960917363717872")
        append("14684409012249534301465495853710507922796892589235")
        append("42019956112129021960864034418159813629774771309960")
        append("51870721134999999837297804995105973173281609631859")
        append("50244594553469083026425223082533446850352619311881")
        append("71010003137838752886587533208381420617177669147303")
        append("59825349042875546873115956286388235378759375195778")
        append("18577805321712268066130019278766111959092164201989")
    }

    const val TOTAL_DIGITS = 1000
    const val BLOCK_SIZE = 10
    const val TOTAL_BLOCKS = TOTAL_DIGITS / BLOCK_SIZE

    data class PiBlock(
        val blockIndex: Int, // 0..99
        val startPosition: Int, // 1-based, e.g. 1, 11, 21
        val endPosition: Int, // 1-based, e.g. 10, 20, 30
        val digits: String, // exactly 10 chars
        val landmarkNote: String? = null,
    ) {
        val firstHalf: String get() = digits.substring(0, 5)
        val secondHalf: String get() = digits.substring(5, 10)
        val rangeLabel: String get() = "#${startPosition.toString().padStart(3, '0')}–${endPosition.toString().padStart(3, '0')}"
    }

    private val landmarkNotes = mapOf(
        0 to "Opening decade — Mars & everyday engineering starts here",
        1 to "Contains NASA JPL Voyager 1 precision (#015)",
        3 to "Observable Universe to a hydrogen atom (#039–040)",
        6 to "Observable Universe down to Planck length (#062)",
        59 to "Starts with three zeros: 000",
        76 to "Feynman Point — six consecutive 9s (#762–767)",
        99 to "Millennial decade ending in 2164201989",
    )

    val blocks: List<PiBlock> = List(TOTAL_BLOCKS) { idx ->
        val start = idx * BLOCK_SIZE
        PiBlock(
            blockIndex = idx,
            startPosition = start + 1,
            endPosition = start + BLOCK_SIZE,
            digits = DECIMALS.substring(start, start + BLOCK_SIZE),
            landmarkNote = landmarkNotes[idx],
        )
    }

    fun digitAt(zeroBasedIndex: Int): Char = DECIMALS[zeroBasedIndex]

    fun digitIntAt(zeroBasedIndex: Int): Int = DECIMALS[zeroBasedIndex] - '0'

    fun blockAt(blockIndex: Int): PiBlock = blocks[blockIndex.coerceIn(0, TOTAL_BLOCKS - 1)]

    fun blockForPosition(oneBasedPosition: Int): PiBlock {
        val idx = ((oneBasedPosition - 1) / BLOCK_SIZE).coerceIn(0, TOTAL_BLOCKS - 1)
        return blocks[idx]
    }
}
