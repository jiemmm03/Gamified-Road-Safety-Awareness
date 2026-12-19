package com.example.gamifiedroadsafetyawareness.idverification

/**
 * Photo checks done on the phone before upload, so the learner can retake a bad photo straight away.
 * The server measures the same things again (functions/src/index.ts) and never trusts these numbers.
 */
object ImageQuality {

    enum class Issue(val message: String) {
        TOO_SMALL("The photo is too small. Move closer so the ID fills the frame."),
        VERY_BLURRY("The photo is too blurry to read. Hold the phone steady and retake it."),
        BLURRY("The photo looks a little blurry. You can retake it for a faster review."),
        TOO_DARK("The photo is dark. Retake it in better light."),
        TOO_BRIGHT("The photo is too bright or has glare. Avoid direct light on the ID.")
    }

    data class Report(
        val width: Int,
        val height: Int,
        val blurVariance: Double,
        val meanBrightness: Double,
        /** Must be fixed before the photo can be sent. */
        val blocking: List<Issue>,
        /** Worth fixing, but the photo can still be sent. */
        val warnings: List<Issue>
    ) {
        val canSubmit: Boolean get() = blocking.isEmpty()
    }

    /** Variance of the 4-neighbour Laplacian over 8-bit greyscale values; low means blurry. Same formula as the server. */
    fun laplacianVariance(gray: IntArray, width: Int, height: Int): Double {
        if (width < 3 || height < 3) return 0.0
        var sum = 0.0
        var sumSq = 0.0
        var n = 0
        for (y in 1 until height - 1) {
            val row = y * width
            for (x in 1 until width - 1) {
                val i = row + x
                val lap = (gray[i - width] + gray[i + width] + gray[i - 1] + gray[i + 1] - 4 * gray[i]).toDouble()
                sum += lap
                sumSq += lap * lap
                n++
            }
        }
        val mean = sum / n
        return sumSq / n - mean * mean
    }

    fun mean(gray: IntArray): Double = if (gray.isEmpty()) 0.0 else gray.sumOf { it.toLong() }.toDouble() / gray.size

    /** Luma (ITU-R BT.601) from packed ARGB pixels. */
    fun toGray(argb: IntArray): IntArray = IntArray(argb.size) { i ->
        val p = argb[i]
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        (r * 299 + g * 587 + b * 114) / 1000
    }

    /**
     * @param width full photo width, @param height full photo height,
     * @param gray greyscale pixels of a copy scaled to [grayWidth]×[grayHeight] (about 800 px wide, as on the server).
     */
    fun assess(width: Int, height: Int, gray: IntArray, grayWidth: Int, grayHeight: Int): Report {
        val blur = laplacianVariance(gray, grayWidth, grayHeight)
        val brightness = mean(gray)
        val blocking = mutableListOf<Issue>()
        val warnings = mutableListOf<Issue>()
        if (maxOf(width, height) < IdVerificationPolicy.MIN_LONG_EDGE || minOf(width, height) < IdVerificationPolicy.MIN_SHORT_EDGE) {
            blocking += Issue.TOO_SMALL
        }
        when {
            blur < IdVerificationPolicy.BLUR_BLOCK -> blocking += Issue.VERY_BLURRY
            blur < IdVerificationPolicy.BLUR_WARNING -> warnings += Issue.BLURRY
        }
        if (brightness < IdVerificationPolicy.DARK) warnings += Issue.TOO_DARK
        if (brightness > IdVerificationPolicy.BRIGHT) warnings += Issue.TOO_BRIGHT
        return Report(width, height, blur, brightness, blocking, warnings)
    }
}
