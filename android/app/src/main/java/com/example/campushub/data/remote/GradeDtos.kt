package com.example.campushub.data.remote

data class GradeDto(
    val id: Int,
    val student_id: Int,
    val course_id: Int,
    val title: String,
    val score: Double,
    val max_score: Double,
    val course_title: String? = null,
    val course_code: String? = null
)

data class AdminStatsDto(
    val users: Int,
    val courses: Int,
    val enrollments: Int,
    val announcements: Int,
    val events: Int
)