package com.example.ucp2pam_0180.data.remote

import com.example.ucp2pam_0180.data.model.BaseResponse
import com.example.ucp2pam_0180.data.model.Hewan
import com.example.ucp2pam_0180.data.model.HewanRequest
import com.example.ucp2pam_0180.data.model.LoginRequest
import com.example.ucp2pam_0180.data.model.LoginResponse
import com.example.ucp2pam_0180.data.model.MessageResponse
import com.example.ucp2pam_0180.data.model.RegisterRequest
import com.example.ucp2pam_0180.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ---------- AUTH (tanpa token) ----------
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    // ---------- HEWAN (wajib token, ditambahkan oleh AuthInterceptor) ----------
    @GET("hewan")
    suspend fun getHewan(@Query("q") query: String? = null): BaseResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): BaseResponse<Hewan>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): BaseResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body request: HewanRequest): BaseResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}
