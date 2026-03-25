package com.example.aulanav

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aulanav.ui.theme.AulaNavTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AulaNavTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        TreasureHuntApp()
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Clue1 : Screen("clue1")
    object Clue2 : Screen("clue2")
    object Clue3 : Screen("clue3")
    object Treasure : Screen("treasure/{time}") {
        fun createRoute(time: Long) = "treasure/$time"
    }
}

@Composable
fun TreasureHuntApp() {
    val navController = rememberNavController()
    var startTime by remember { mutableLongStateOf(0L) }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = { fadeIn(animationSpec = tween(500)) + slideInHorizontally() },
        exitTransition = { fadeOut(animationSpec = tween(500)) + slideOutHorizontally() }
    ) {
        composable(Screen.Home.route) {
            HomeScreen {
                startTime = System.currentTimeMillis()
                navController.navigate(Screen.Clue1.route)
            }
        }

        composable(Screen.Clue1.route) {
            ClueScreen(
                title = "Pista 1",
                clue = "Em qual clube europeu este jogador marcou 672 gols e se tornou o maior ídolo?",
                correctAnswer = "Barcelona",
                onNext = { navController.navigate(Screen.Clue2.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Clue2.route) {
            ClueScreen(
                title = "Pista 2",
                clue = "Qual o número da camisa que ele usou na conquista da Copa do Mundo de 2022?",
                correctAnswer = "10",
                onNext = { navController.navigate(Screen.Clue3.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Clue3.route) {
            ClueScreen(
                title = "Pista 3",
                clue = "Em qual país ele joga atualmente?",
                correctAnswer = "EUA",
                onNext = {
                    val totalTime = (System.currentTimeMillis() - startTime) / 1000
                    navController.navigate(Screen.Treasure.createRoute(totalTime))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Treasure.route) { backStackEntry ->
            val time = backStackEntry.arguments?.getString("time") ?: "0"
            TreasureScreen(time) {
                // Ao recomeçar, limpamos a pilha para não voltar nas pistas com o botão "back" físico
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Caça ao Tesouro: O GOAT", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onStart) {
            Text("Iniciar Caça ao Tesouro")
        }
    }
}

@Composable
fun ClueScreen(
    title: String,
    clue: String,
    correctAnswer: String,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var userAnswer by remember { mutableStateOf("") }
    val isCorrect = userAnswer.trim().equals(correctAnswer, ignoreCase = true)

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = clue, textAlign = TextAlign.Center)

        OutlinedTextField(
            value = userAnswer,
            onValueChange = { userAnswer = it }, // Corrigido: Agora aceita o input do usuário
            label = { Text("Sua resposta") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = onBack) { Text("Voltar") }
            Button(
                onClick = onNext,
                enabled = isCorrect
            ) {
                Text("Próxima Pista")
            }
        }
    }
}

@Composable
fun TreasureScreen(timeSpent: String, onRestart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🏆", fontSize = 100.sp)
        Text("Parabéns!", style = MaterialTheme.typography.headlineMedium)
        Text("Você descobriu: Lionel Messi!", style = MaterialTheme.typography.bodyLarge)
        Text("Tempo total: $timeSpent segundos", modifier = Modifier.padding(16.dp))

        Button(onClick = onRestart) {
            Text("Recomeçar")
        }
    }
}