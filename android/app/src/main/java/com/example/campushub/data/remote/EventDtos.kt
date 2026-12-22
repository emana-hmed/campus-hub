package com.example.campushub.data.remote

data class EventDto(
    val id: Int,
    val title: String,
    val description: String? = null,
    val location: String? = null,
    val event_date: String,
    val created_by: Int? = null,
    val going_count: Int? = null,
    val my_status: String? = null
)

data class TimetableSlotDto(
    val id: Int,
    val course_id: Int,
    val day_of_week: Int,
    val start_time: String,
    val end_time: String,
    val room: String? = null,
    val course_title: String? = null,
    val course_code: String? = null
)