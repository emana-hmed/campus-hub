package com.example.campushub.data.remote

data class AnnouncementDto(
    val id: Int,
    val title: String,
    val body: String,
    val author_id: Int,
    val course_id: Int? = null,
    val faculty: String? = null,
    val created_at: String? = null,
    val is_read: Int? = null
)

data class CreateAnnouncementRequest(
    val title: String,
    val body: String,
    val course_id: Int? = null,
    val faculty: String? = null
)

data class UnreadCountResponse(val count: Int)