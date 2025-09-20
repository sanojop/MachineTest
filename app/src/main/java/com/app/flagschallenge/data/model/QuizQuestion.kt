package com.app.flagschallenge.data.model

import com.app.flagschallenge.data.model.dto.QuizQuestionDto


data class QuizQuestion(
    val answerId: Int,
    val countries: List<CountryOption>,
    val countryCode: String
)

data class CountryOption(
    val countryName: String,
    val id: Int
)
fun QuizQuestionDto.toDomain(): QuizQuestion =
    QuizQuestion(
        answerId = this.answer_id,
        countries = this.countries.map { CountryOption(it.country_name, it.id) },
        countryCode = this.country_code
    )