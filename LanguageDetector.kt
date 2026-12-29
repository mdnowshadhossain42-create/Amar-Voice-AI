package com.amarvoice.ai.utils

enum class DetectedLanguage(val bcp47: String, val displayName: String) {
    BANGLA("bn-BD", "বাংলা (Bangla)"),
    ENGLISH("en-US", "English")
}

object LanguageDetector {
    private val banglaCharRange = '\u0980'..'\u09FF'
    private val banglishKeywords = setOf(
        "ami", "tumi", "apni", "kemon", "acho", "ki", "koro", "amar",
        "dhaka", "chattogram", "bangla", "bhai", "dosto", "shono", "bolo"
    )

    fun detect(text: String): DetectedLanguage {
        if (text.isBlank()) return DetectedLanguage.ENGLISH

        val banglaCount = text.count { it in banglaCharRange }
        val letterCount = text.count { it.isLetter() }.coerceAtLeast(1)

        if (banglaCount.toFloat() / letterCount >= 0.2f) {
            return DetectedLanguage.BANGLA
        }

        val words = text.lowercase()
            .split(Regex("[^a-zA-Z0-9]+"))
            .filter { it.isNotBlank() }

        val banglishHits = words.count { it in banglishKeywords }
        return if (banglishHits >= 2) DetectedLanguage.BANGLA else DetectedLanguage.ENGLISH
    }
}
