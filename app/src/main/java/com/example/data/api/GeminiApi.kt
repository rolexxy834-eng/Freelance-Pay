package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini API Request Models ---

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

// --- Gemini API Response Models ---

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)

// --- Retrofit Interface ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// --- Retrofit Client ---

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Call Gemini API to generate content with a pre-configured system instruction.
     */
    suspend fun chatWithGemini(prompt: String, chatHistory: List<GeminiContent> = emptyList()): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Hello! I am FreelancerPay's AI Assistant. Note: The GEMINI_API_KEY has not been configured in your Secrets panel yet. To activate full real-time AI responses, please add GEMINI_API_KEY to your AI Studio Secrets. \n\nFor now, I can help you understand FreelancerPay: we support USD, EUR, GBP, NGN, JPY, CAD, and AUD wallets, instant transfers, Escrow services, professional invoice templates, client billing management, and comprehensive financial reports. How can I guide you today?"
        }

        val systemPrompt = GeminiContent(
            parts = listOf(
                GeminiPart(
                    "You are a helpful, professional, and knowledgeable fintech AI Assistant for the platform 'FreelancerPay'. " +
                    "FreelancerPay is an ultra-modern global fintech platform designed for freelancers, creators, agencies, and consultants. " +
                    "It supports multi-currency digital wallets (including USD, EUR, GBP, CAD, AUD, NGN, INR, JPY, and popular crypto like BTC, ETH, USDT), " +
                    "payment links, split payments, Escrow, recurring billing, automated tax calculation, and client reports. " +
                    "Your response should be professional, empathetic, clear, and focused on helping freelancers with their invoicing, payouts, " +
                    "wallets, and global clients. Do not use markdown format other than simple bullet points and bold headers. Keep answers brief (less than 150 words)."
                )
            )
        )

        // Construct full request including history
        val contents = mutableListOf<GeminiContent>()
        contents.addAll(chatHistory)
        contents.add(GeminiContent(parts = listOf(GeminiPart(prompt))))

        val request = GeminiRequest(
            contents = contents,
            systemInstruction = systemPrompt
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I apologize, but I could not formulate a response at the moment. Please try again."
        } catch (e: Exception) {
            "I encountered a connection issue while communicating with Gemini. Please verify your internet connection. (Error: ${e.localizedMessage})"
        }
    }
}
