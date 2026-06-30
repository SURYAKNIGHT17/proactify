package com.example.data.repository

import com.example.BuildConfig
import com.example.api.Content
import com.example.api.GenerateContentRequest
import com.example.api.GenerationConfig
import com.example.api.Part
import com.example.api.ResponseFormat
import com.example.api.ResponseFormatText
import com.example.api.RetrofitClient
import com.example.data.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

class GeminiRepository {
    suspend fun prioritizeTasks(tasks: List<Task>): Map<Int, TaskRecommendation> = withContext(Dispatchers.IO) {
        if (tasks.isEmpty()) return@withContext emptyMap()
        
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Provide a dummy response if no API key is provided
            return@withContext tasks.associate { 
                it.id to TaskRecommendation("HIGH", "Ensure your API key is set in the Secrets panel.") 
            }
        }

        val promptBuilder = java.lang.StringBuilder()
        promptBuilder.append("Here is a list of tasks. Please evaluate them, assign a priority (HIGH, MEDIUM, LOW), and provide a brief action-oriented recommendation for each task (e.g. what to do first, how to tackle it, or why it's important).\n\n")
        tasks.forEach {
            promptBuilder.append("ID: ${it.id}\nTitle: ${it.title}\nDescription: ${it.description}\n\n")
        }

        val schema = buildJsonObject {
            put("type", "ARRAY")
            putJsonObject("items") {
                put("type", "OBJECT")
                putJsonObject("properties") {
                    putJsonObject("id") {
                        put("type", "INTEGER")
                    }
                    putJsonObject("priority") {
                        put("type", "STRING")
                        put("description", "HIGH, MEDIUM, or LOW")
                    }
                    putJsonObject("recommendation") {
                        put("type", "STRING")
                        put("description", "A brief, actionable recommendation")
                    }
                }
            }
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = promptBuilder.toString())))
            ),
            generationConfig = GenerationConfig(
                responseFormat = ResponseFormat(
                    text = ResponseFormatText(
                        mimeType = "application/json",
                        schema = schema
                    )
                ),
                temperature = 0.2f
            ),
            systemInstruction = Content(parts = listOf(Part(text = "You are an AI productivity companion. Analyze the tasks, prioritize them, and give actionable advice.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonResponse = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
            
            val result = mutableMapOf<Int, TaskRecommendation>()
            if (jsonResponse != null) {
                val jsonArray = Json.parseToJsonElement(jsonResponse).jsonArray
                for (element in jsonArray) {
                    val obj = element.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content?.toIntOrNull()
                    val priority = obj["priority"]?.jsonPrimitive?.content ?: "MEDIUM"
                    val rec = obj["recommendation"]?.jsonPrimitive?.content ?: ""
                    if (id != null) {
                        result[id] = TaskRecommendation(priority, rec)
                    }
                }
            }
            result
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }
}

data class TaskRecommendation(
    val priority: String,
    val recommendation: String
)
