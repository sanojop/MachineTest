package com.app.flagschallenge.ui.screens

import android.content.res.Resources
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.flagschallenge.data.model.CountryOption
import com.app.flagschallenge.viewmodel.GamePhase
import com.app.flagschallenge.viewmodel.QuizViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

/**
 * Updated QuizScreen that uses your domain model fields:
 * - question.countryCode (String) -> used to resolve drawable at runtime
 * - question.countries (List<CountryOption>) -> options
 * - question.answerId (Int) -> correct answer id
 *
 * Shows 2x2 options, clickable during question, displays result texts after selection/timeout.
 */

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    modifier: Modifier = Modifier
) {
    val question = viewModel.getCurrentQuestion()
    val selectedId by viewModel.selectedOptionId.observeAsState()
    val phase = viewModel.phase

    if (question == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading questions...")
        }
        return
    }

    val isResultPhase = phase == GamePhase.QUESTION_RESULT

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Header: question number and timer badge
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Q ${viewModel.currentIndex + 1}/${viewModel.questions.value?.size ?: 15}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "Time: ${viewModel.remainingSecondsForPhase()}s",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Guess the Country by the Flag",
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Flag image: resolve drawable by country code (lowercase)
        val ctx = LocalContext.current
        val code = question.countryCode ?: ""
        val resName = code.lowercase()
        val resId = try {
            ctx.resources.getIdentifier(resName, "drawable", ctx.packageName)
        } catch (e: Resources.NotFoundException) {
            0
        }

        if (resId != 0) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Flag",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFF0F0F0))
            )
        } else {
            // placeholder box when flag drawable missing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text("Flag not found", color = Color.DarkGray)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Options: use question.countries (List<CountryOption>)
        // Render as 2x2 grid. Each option shows feedback below when result phase.
        val options: List<CountryOption> = question.countries

        // ensure 4 slots (if less, show empty placeholders)
        val rows = options.chunked(2)

        Column {
            rows.forEachIndexed { rowIndex, rowList ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowList.forEach { opt ->
                        OptionColumn(
                            option = opt,
                            isSelected = selectedId == opt.id,
                            showResult = isResultPhase,
                            correctAnswerId = question.answerId,
                            onClick = { viewModel.selectOption(opt.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // if row has only 1 element, add spacer for balance
                    if (rowList.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun OptionColumn(
    option: CountryOption,
    isSelected: Boolean,
    showResult: Boolean,
    correctAnswerId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCorrect = option.id == correctAnswerId

    // Background: green for correct (only in result), orange/secondary for selected during question
    val containerColor = when {
        showResult && isCorrect -> Color(0xFFDFF0DF) // light green when showing result for correct
        isSelected -> Color(0xFFFFF3E0) // light orange when selected
        else -> MaterialTheme.colorScheme.surface
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable(enabled = !showResult) { onClick() },
            colors = CardDefaults.cardColors(containerColor = containerColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(option.countryName, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Feedback texts under each option during result phase
        if (showResult) {
            when {
                isSelected && isCorrect -> {
                    Text(text = "Correct", color = Color(0xFF2E7D32), fontSize = 12.sp)
                }
                isSelected && !isCorrect -> {
                    Text(text = "Wrong", color = Color(0xFFB00020), fontSize = 12.sp)
                }
                !isSelected && isCorrect -> {
                    // Show correct label under correct answer so user sees it
                    Text(text = "Correct", color = Color(0xFF2E7D32), fontSize = 12.sp)
                }
                else -> {
                    // no label for non-selected incorrect options
                    Spacer(modifier = Modifier.height(0.dp))
                }
            }
        }
    }
}
