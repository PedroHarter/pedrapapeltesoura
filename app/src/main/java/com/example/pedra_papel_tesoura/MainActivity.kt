package com.example.pedra_papel_tesoura

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JogoScreen()
        }
    }
}

@Composable
fun JogoScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val opcoes = listOf(
        Pair("Pedra", R.drawable.pedra),
        Pair("Papel", R.drawable.papel),
        Pair("Tesoura", R.drawable.tesoura)
    )

    var imagemAtual by remember { mutableIntStateOf(R.drawable.pedra) }
    var nomeResultado by remember { mutableStateOf("") }
    var jogando by remember { mutableStateOf(false) }
    var jogoIniciado by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {

        Text(
            text = "Pedra, Papel e Tesoura",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Image(
            painter = painterResource(id = imagemAtual),
            contentDescription = nomeResultado,
            modifier = Modifier.size(200.dp)
        )

        Text(
            text = when {
                !jogoIniciado -> "Aperte em jogar para começar"
                jogando -> "Sorteando..."
                else -> "Você tirou: $nomeResultado"
            },
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        Button(
            onClick = {
                if (!jogando) {
                    jogando = true
                    jogoIniciado = true
                    nomeResultado = ""

                    // Som de início
                    MediaPlayer.create(context, R.raw.roleta)?.apply {
                        start()
                        setOnCompletionListener { release() }
                    }

                    scope.launch {
                        // Anima as imagens alternando rapidamente
                        repeat(15) { i ->
                            imagemAtual = opcoes[i % 3].second
                            delay(100)
                        }

                        // Sorteia o resultado final
                        val final = opcoes.random()
                        imagemAtual = final.second
                        nomeResultado = final.first
                        jogando = false

                        // Som de resultado
                        MediaPlayer.create(context, R.raw.result)?.apply {
                            start()
                            setOnCompletionListener { release() }
                        }
                    }
                }
            },
            enabled = !jogando,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = if (jogando) "Sorteando..." else "JOGAR",
                fontSize = 18.sp
            )
        }
    }
}