package com.app.flagschallenge.data.model.dto

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class QuizWrapper(
    val questions: List<QuizQuestionDto>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class QuizQuestionDto(
    val answer_id: Int,
    val countries: List<CountryOptionDto>,
    val country_code: String
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CountryOptionDto(
    val country_name: String,
    val id: Int
)
