package com.example.triviaaudiovisualapp

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TriviaScreen()
                }
            }
        }
    }
}

@Composable
fun TriviaScreen() {
    val context = LocalContext.current

    // Variables de estado del juego dictadas por la práctica
    var indiceReto by remember { mutableStateOf(0) }
    var puntaje by remember { mutableStateOf(0) }
    var respuestaUsuario by remember { mutableStateOf("") }
    var estadoJuego by remember { mutableStateOf("Esperando respuesta...") }

    // Configuración de SoundPool para reproducción bajo demanda
    val soundPool = remember {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    // Carga de sonidos en memoria
    val idPista1 = remember { soundPool.load(context, R.raw.pista_1, 1) }
    val idPista2 = remember { soundPool.load(context, R.raw.pista_2, 1) }
    val idPista3 = remember { soundPool.load(context, R.raw.pista_3, 1) }
    val idExito = remember { soundPool.load(context, R.raw.exito, 1) }
    val idError = remember { soundPool.load(context, R.raw.error, 1) }
    val idVictoria = remember { soundPool.load(context, R.raw.victoria, 1) }

    // Liberación de recursos al cerrar
    DisposableEffect(Unit) {
        onDispose { soundPool.release() }
    }

    // Lista paralela inmutable con la información de cada reto
    val retos = listOf(
        Triple(R.drawable.reto_1, idPista1, "gato"), // Cambia "gato" por tu respuesta real
        Triple(R.drawable.reto_2, idPista2, "perro"), // Cambia "´perro" por tu respuesta real
        Triple(R.drawable.reto_3, idPista3, "caballo") // Cambia "caballo" por tu respuesta real
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("S2 · Práctica 3: Trivia Audiovisual", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        // Pantalla de Victoria y Reinicio
        if (indiceReto >= 3) {
            Image(
                painter = painterResource(id = R.drawable.trofeo_final),
                contentDescription = "Trofeo Final",
                modifier = Modifier.size(200.dp)
            )
            Text("¡Felicidades! Has superado la trivia.", fontSize = 18.sp)
            Text("Puntaje Final: $puntaje pts", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Button(
                onClick = {
                    indiceReto = 0
                    puntaje = 0
                    respuestaUsuario = ""
                    estadoJuego = "Juego reiniciado."
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Jugar de Nuevo")
            }
        } else {
            // Juego en curso: Visor Multimedia
            val retoActual = retos[indiceReto]

            Text("Reto ${indiceReto + 1} de 3 | Puntaje: $puntaje pts")

            Image(
                painter = painterResource(id = retoActual.first),
                contentDescription = "Imagen Misteriosa del Reto",
                modifier = Modifier.size(200.dp)
            )

            OutlinedTextField(
                value = respuestaUsuario,
                onValueChange = { respuestaUsuario = it },
                label = { Text("Escribe tu respuesta al reto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Pista Sonora Bajo Demanda
            Button(
                onClick = { soundPool.play(retoActual.second, 1f, 1f, 1, 0, 1f) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("► Escuchar Pista de Audio del Reto")
            }

            // Evaluación de la Respuesta
            Button(
                onClick = {
                    val respuestaLimpia = respuestaUsuario.trim().lowercase()
                    if (respuestaLimpia == retoActual.third) {
                        puntaje += 10
                        respuestaUsuario = ""
                        indiceReto++

                        if (indiceReto < 3) {
                            soundPool.play(idExito, 1f, 1f, 1, 0, 1f)
                            estadoJuego = "¡Correcto! Avanzas al siguiente reto."
                        } else {
                            soundPool.play(idVictoria, 1f, 1f, 1, 0, 1f)
                            estadoJuego = "¡Correcto! Has ganado."
                        }
                    } else {
                        soundPool.play(idError, 1f, 1f, 1, 0, 0.8f)
                        estadoJuego = "Respuesta incorrecta. Intenta de nuevo."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("✔ Verificar Respuesta Escrita")
            }

            // Estado Multimedia Impreso en Pantalla
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Estado Multimedia Impreso en Pantalla:", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(estadoJuego)
                }
            }
        }
    }
}