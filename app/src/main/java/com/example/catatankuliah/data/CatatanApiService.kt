package com.example.catatankuliah.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/**
 * Interface Retrofit API Service untuk Supabase REST API & PostgREST Endpoints.
 */
interface CatatanApiService {
    @GET("catatan")
    suspend fun getCatatan(
        @Header("apikey") apiKey: String = SupabaseConfig.SUPABASE_ANON_KEY,
        @Header("Authorization") bearerToken: String = "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}",
        @Query("select") select: String = "*",
        @Query("order") order: String = "dibuat_pada.desc"
    ): List<CatatanDto>

    @POST("catatan")
    @Headers("Prefer: return=representation")
    suspend fun createCatatan(
        @Body request: CreateCatatanRequest,
        @Header("apikey") apiKey: String = SupabaseConfig.SUPABASE_ANON_KEY,
        @Header("Authorization") bearerToken: String = "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}"
    ): List<CatatanDto>

    @PUT("catatan")
    @Headers("Prefer: return=representation")
    suspend fun updateCatatan(
        @Query("id") idFilter: String,
        @Body request: UpdateCatatanRequest,
        @Header("apikey") apiKey: String = SupabaseConfig.SUPABASE_ANON_KEY,
        @Header("Authorization") bearerToken: String = "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}"
    ): List<CatatanDto>

    @DELETE("catatan")
    suspend fun deleteCatatan(
        @Query("id") idFilter: String,
        @Header("apikey") apiKey: String = SupabaseConfig.SUPABASE_ANON_KEY,
        @Header("Authorization") bearerToken: String = "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}"
    ): Response<ResponseBody>
}
