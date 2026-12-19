package com.example.data.model

data class WorkScheduleItem(
    val dayOfWeek: String,
    val dateLabel: String,
    val shiftTime: String,
    val stationArea: String,
    val isOff: Boolean = false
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
    val certificateNumber: String? = null
)
