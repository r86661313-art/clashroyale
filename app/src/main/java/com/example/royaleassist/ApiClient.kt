package com.example.royaleassist

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class AiRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double = 0.3,
    val max_tokens: Int = 500
)

data class Message(val role: String, val content: String)

data class AiResponse(
    val choices: List<Choice>
) {
    data class Choice(val message: Message)
}

interface AiService {
    @POST("v1/chat/completions")
    suspend fun chat(@Body request: AiRequest): Response<AiResponse>
}

object ApiClient {
    private const val BASE_URL = "https://api.openai.com/"

    private val gson = GsonBuilder().setLenient().create()

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val service: AiService = retrofit.create(AiService::class.java)

    fun setBaseUrl(url: String) {
        // Пересоздание с новым базовым URL можно добавить при необходимости
    }
}
