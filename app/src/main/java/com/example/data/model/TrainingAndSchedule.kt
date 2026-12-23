package com.example.data.model

data class WorkScheduleItem(
    val dayOfWeek: String,
    val dateLabel: String,
    val shiftTime: String,
    val stationArea: String,
    val isOff: Boolean = false
)

data class WebinarSlide(
    val title: String,
    val durationSeconds: Int,
    val keyPoints: List<String>,
    val narration: String,
    val calloutTip: String
)

data class WebinarQuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class WebinarTraining(
    val id: String,
    val title: String,
    val accreditingBody: String,
    val durationMinutes: Int,
    val ceuCredits: Double,
    val category: String, // "Food Safety", "Infection Control", "Dysphagia & IDDSI", "Chemical & Dish Room Safety"
    val description: String,
    val keyTopics: List<String>,
    val dueDate: String,
    val isCompleted: Boolean = false,
    val completionDate: String? = null,
    val certificateNumber: String? = null,
    val slides: List<WebinarSlide> = emptyList(),
    val quizQuestions: List<WebinarQuizQuestion> = emptyList(),
    val isWatched: Boolean = false,
    val quizScorePercent: Int? = null,
    val quizPassed: Boolean = false
)
