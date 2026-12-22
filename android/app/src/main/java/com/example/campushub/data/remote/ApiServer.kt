package com.example.campushub.data.remote
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.DELETE
import okhttp3.RequestBody
import okhttp3.MultipartBody
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val role: String,
    val name: String
)
data class RegisterRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val role: String,
    val faculty: String
)
data class UserDto(
    val id: Int,
    val full_name: String,
    val email: String,
    val role: String,
    val faculty: String? = null,
    val phone: String? = null
)

data class UpdateProfileRequest(
    val full_name: String,
    val phone: String? = null,
    val faculty: String? = null
)
data class CourseDto(
    val id: Int,
    val code: String,
    val title: String,
    val description: String? = null,
    val faculty: String? = null,
    val instructor_id: Int? = null
)

data class MaterialDto(
    val id: Int,
    val course_id: Int,
    val title: String,
    val type: String,
    val file_path: String? = null,
    val url: String? = null,
    val uploaded_by: Int? = null
)

data class AddLinkMaterialRequest(
    val title: String,
    val url: String
)
interface ApiServer {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginResponse>>
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<Any>>
    @GET("users/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @PUT("users/me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): Response<ApiResponse<UserDto>>
    @GET("courses")
    suspend fun getCourses(@Query("q") q: String? = null): Response<ApiResponse<List<CourseDto>>>

    @GET("courses/mine")
    suspend fun getMyCourses(): Response<ApiResponse<List<CourseDto>>>

    @GET("courses/{id}")
    suspend fun getCourseById(@Path("id") id: Int): Response<ApiResponse<CourseDto>>

    @GET("courses/{id}/materials")
    suspend fun getMaterials(
        @Path("id") courseId: Int,
        @Query("q") q: String? = null
    ): Response<ApiResponse<List<MaterialDto>>>

    @Multipart
    @POST("courses/{id}/materials")
    suspend fun uploadMaterialFile(
        @Path("id") courseId: Int,
        @Part("title") title: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<ApiResponse<Any>>

    @POST("courses/{id}/materials")
    suspend fun addMaterialLink(
        @Path("id") courseId: Int,
        @Body body: AddLinkMaterialRequest
    ): Response<ApiResponse<Any>>

    @DELETE("materials/{id}")
    suspend fun deleteMaterial(@Path("id") id: Int): Response<ApiResponse<Any>>
    @GET("announcements")
    suspend fun getAnnouncements(
        @Query("courseId") courseId: Int? = null,
        @Query("faculty") faculty: String? = null,
        @Query("q") q: String? = null
    ): Response<ApiResponse<List<AnnouncementDto>>>

    @GET("announcements/{id}")
    suspend fun getAnnouncementById(@Path("id") id: Int): Response<ApiResponse<AnnouncementDto>>

    @POST("announcements")
    suspend fun createAnnouncement(@Body body: CreateAnnouncementRequest): Response<ApiResponse<Any>>

    @POST("announcements/{id}/read")
    suspend fun markAnnouncementRead(@Path("id") id: Int): Response<ApiResponse<Any>>

    @GET("announcements/unread-count")
    suspend fun getUnreadCount(@Query("since") since: String? = null): Response<ApiResponse<UnreadCountResponse>>
    @GET("timetable")
    suspend fun getTimetable(): Response<ApiResponse<List<TimetableSlotDto>>>

    @GET("events")
    suspend fun getEvents(): Response<ApiResponse<List<EventDto>>>

    @GET("events/{id}")
    suspend fun getEventById(@Path("id") id: Int): Response<ApiResponse<EventDto>>

    @POST("events/{id}/rsvp")
    suspend fun rsvp(@Path("id") id: Int, @Body body: Map<String,String>): Response<ApiResponse<Any>>
    @GET("grades")
    suspend fun getMyGrades(): Response<ApiResponse<List<GradeDto>>>

    @GET("admin/stats")
    suspend fun getAdminStats(): Response<ApiResponse<AdminStatsDto>>
}