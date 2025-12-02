package com.lucasbonggio.constantapp.data.remote

import android.os.Message
import com.lucasbonggio.constantapp.domain.model.AuthResponse
import com.lucasbonggio.constantapp.domain.model.CreateHabitRequest
import com.lucasbonggio.constantapp.domain.model.MessageResponse
import com.lucasbonggio.constantapp.domain.model.HabitDTO
import com.lucasbonggio.constantapp.domain.model.LoginRequest
import com.lucasbonggio.constantapp.domain.model.PaginatedResponse
import com.lucasbonggio.constantapp.domain.model.RecordDTO
import com.lucasbonggio.constantapp.domain.model.RegisterRequest
import com.lucasbonggio.constantapp.domain.model.RegisterResponse
import com.lucasbonggio.constantapp.domain.model.StatsResponse
import com.lucasbonggio.constantapp.domain.model.TimeDTO
import com.lucasbonggio.constantapp.domain.model.UserDTO
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.time.LocalTime

interface ApiService {
    @POST("/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    @POST("/user/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
    @GET("/habits")
    suspend fun getHabits(@Header("Authorization") token: String): Response<List<HabitDTO>>
    @DELETE("/habits/{habitId}")
    suspend fun deleteHabit(@Header("Authorization") token: String, @Path("habitId") habitId: Long): Response<MessageResponse>
    @POST("/habits")
    suspend fun createHabit(@Header("Authorization") token: String, @Body request: CreateHabitRequest): Response<HabitDTO>
    @PUT("/habits/{habitId}")
    suspend fun updateHabit(@Header("Authorization") token: String, @Body request: HabitDTO, @Path("habitId") habitId: Long): Response<MessageResponse>
    @POST("/records/{habitId}/habit")
    suspend fun saveRecord(@Header("Authorization") token: String, @Path("habitId") habitId: Long, @Body request: TimeDTO): Response<RecordDTO>
    @GET("/records/all-records")
    suspend fun getAllRecords(@Header("Authorization") token: String, @Query("page") page: Int, @Query("size") size: Int): Response<PaginatedResponse<RecordDTO>>
    @GET("/auth/me")
    suspend fun getUserData(@Header("Authorization") token: String): Response<UserDTO>
    @GET("/records/stats")
    suspend fun getUserStats(@Header("Authorization") token: String): Response<StatsResponse>
}

object ApiClient {
    private const val BASE_URL = "https://constant-app-backend-1.onrender.com"

    val okHttpClient = OkHttpClient.Builder()
        .cache(null)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val api: ApiService by lazy {
        retrofit2.Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }


}