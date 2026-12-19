package com.example.data.model

import java.util.Calendar

enum class ModernPattern(
    val displayName: String,
    val emoji: String,
    val description: String
) {
    PLAID("Plaid", "👔", "Classic dark tartan plaid weave with teal and salmon accent stripes"),
    CRIMSON_PLAID("Crimson Plaid", "🟥", "Rich scarlet crimson & charcoal woven tartan plaid"),
    FOREST_PLAID("Forest Plaid", "🌲", "Deep emerald pine, slate & soft gold tartan plaid"),
    NAVY_PLAID("Navy Plaid", "🔷", "Midnight navy blue, sky & silver woven plaid"),
    SUNSET_PLAID("Sunset Plaid", "🌅", "Warm amber terracotta, rose & dark espresso plaid"),
    LAVENDER_PLAID("Lavender Plaid", "💜", "Muted plum, lavender mist & charcoal tartan plaid"),
    GINGHAM("Kitchen Gingham", "🧺", "Fresh culinary gingham checkered pattern"),
    CONFETTI("Confetti & Dots", "🎉", "Joyful celebration confetti and floating dots"),
    HONEYCOMB("Teamwork Honeycomb", "🐝", "Interlocking hexagonal resilience lattice"),
    WAVES("Healing Waves", "🌊", "Gentle calming geometric flowing waves"),
    CHEVRONS("Forward Chevrons", "📐", "Dynamic uplifting arrows of progress"),
    TERRAZZO("Modern Terrazzo", "✨", "Playful modern confetti terrazzo shapes")
}

data class DailyQuote(
    val id: Int,
    val quoteText: String,
    val author: String,
    val roleOrContext: String,
    val themeTag: String,
    val defaultPattern: ModernPattern,
    val dailyAffirmation: String
)

object DailyInspirationRepository {

    val quotes: List<DailyQuote> = DailyQuotesCatalogA.quotes + DailyQuotesCatalogB.quotes

    fun getTodayQuoteIndex(calendar: Calendar = Calendar.getInstance()): Int {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return (dayOfYear - 1).coerceAtLeast(0) % quotes.size
    }

    fun getTodayQuote(calendar: Calendar = Calendar.getInstance()): DailyQuote {
        return quotes[getTodayQuoteIndex(calendar)]
    }

    fun getTodayPattern(): ModernPattern {
        // Starts with PLAID for Day 1
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val patterns = ModernPattern.values()
        val index = (dayOfYear - 1).coerceAtLeast(0) % patterns.size
        return patterns[index]
    }
}
