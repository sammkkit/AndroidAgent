package com.samkit.agent.data.llm

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GeminiService {
    private val model: GenerativeModel = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel("gemini-3-flash-preview")

    suspend fun ask(prompt: String): String {
        return try {
            val response = model.generateContent(prompt)
            response.text ?: ""
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }

    fun stream(prompt: String): Flow<String> {
        return model.generateContentStream(prompt)
            .map { chunk -> chunk.text ?: "" }
    }
}
