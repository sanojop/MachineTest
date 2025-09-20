package com.app.flagschallenge.data.repository

import android.content.Context
import com.app.flagschallenge.data.model.QuizQuestion
import com.app.flagschallenge.data.model.toDomain
import com.app.flagschallenge.data.model.dto.QuizWrapper
import kotlinx.serialization.json.Json

class QuestionRepository(private val context: Context) {

    fun loadQuestions(): List<QuizQuestion> {
        val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        val wrapper = Json { ignoreUnknownKeys = true }.decodeFromString<QuizWrapper>(json)
        return wrapper.questions.map { it.toDomain() }
    }
}
