package com.app.flagschallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.app.flagschallenge.ui.screens.GameOverScreen
import com.app.flagschallenge.ui.screens.QuizScreen
import com.app.flagschallenge.ui.screens.TimeSetterScreen
import com.app.flagschallenge.ui.theme.FlagsChallengeTheme
import com.app.flagschallenge.viewmodel.GamePhase
import com.app.flagschallenge.viewmodel.QuizViewModel
import com.app.flagschallenge.viewmodel.QuizViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private lateinit var vm: QuizViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = QuizViewModelFactory(application, this)
        vm = ViewModelProvider(this, factory).get(QuizViewModel::class.java)

        setContent {
            FlagsChallengeTheme {
                AppContent(viewModel = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(viewModel: QuizViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Tick every second → reconcile state + force recomposition
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            tick++
            viewModel.reconcileState()
        }
    }
    @Suppress("UNUSED_VARIABLE")
    val forceRecompose = tick

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Flags Challenge",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                actions = {
                    Text(
                        text = "Score: ${viewModel.score}",
                        color = Color.White,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                navigationIcon = {
                    // Show timer badge at start
                    Card(
                        modifier = Modifier
                            .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = "00:${viewModel.remainingSecondsForPhase().toString().padStart(2, '0')}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFF7043)
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (viewModel.phase) {
                GamePhase.IDLE -> {
                    val scheduled = viewModel.scheduledStartMillis

                    TimeSetterScreen(
                        modifier = Modifier.fillMaxWidth(),
                        onSave = { epoch ->
                            viewModel.saveScheduledStart(epoch)
                            scope.launch {
                                snackbarHostState.showSnackbar("Challenge time saved!")
                            }
                            // force pre-countdown immediately
                            viewModel.startPreCountdownIfDue(force = true)
                        }
                    )

                    if (scheduled != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Challenge scheduled for: ${
                                SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                                    .format(Date(scheduled))
                            }",
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }

                GamePhase.PRE_COUNTDOWN -> {
                    val rem = viewModel.remainingSecondsForPhase()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "WILL START IN")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "00:${rem.toString().padStart(2, '0')}")
                        }
                    }
                }

                GamePhase.QUESTION_RUNNING,
                GamePhase.QUESTION_RESULT -> {
                    QuizScreen(viewModel = viewModel, modifier = Modifier.fillMaxWidth())
                }

                GamePhase.GAME_OVER -> {
                    GameOverScreen(score = viewModel.score)
                }
            }
        }
    }
}
