package com.example.data.model

import java.util.Calendar

data class DailyFunFact(
    val id: Int,
    val factText: String,
    val category: String,
    val emoji: String = "💡"
)

object DailyFunFactRepository {
    val funFacts: List<DailyFunFact> = DailyFunFactsCatalogA.facts + DailyFunFactsCatalogB.facts

    fun getTodayFunFactIndex(calendar: Calendar = Calendar.getInstance()): Int {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return (dayOfYear - 1).coerceAtLeast(0) % funFacts.size
    }

    fun getTodayFunFact(calendar: Calendar = Calendar.getInstance()): DailyFunFact {
        return funFacts[getTodayFunFactIndex(calendar)]
    }
}
