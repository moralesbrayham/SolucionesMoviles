package com.example.actividad1

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaEfectosAudio()
                }
            }
        }
    }
}

@Composable
fun PantallaEfectosAudio() {
    val context = LocalContext.current

    var nombreJugador by remember {
        mutableStateOf("")
    }

    var estadoAudio by remember {
        mutableStateOf("Escribe tu nombre y toca un botón")
    }

    val soundPool = remember {
        val atributosAudio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(atributosAudio)
            .build()
    }

    val idExito = remember {
        soundPool.load(context, R.raw.exito, 1)
    }

    val idError = remember {
        soundPool.load(context, R.raw.error, 1)
    }

    val idVictoria = remember {
        soundPool.load(context, R.raw.victoria, 1)
    }

    val idPacman = remember {
        soundPool.load(context, R.raw.pacman, 1)
    }

    DisposableEffect(Unit) {
        onDispose {
            soundPool.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Botones con efectos de SoundPool",
            fontSize = 21.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombreJugador,
            onValueChange = { nombreJugador = it },
            label = { Text("Nombre del jugador:") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val vacio = nombreJugador.trim()

                if (vacio.isNotEmpty()) {
                    soundPool.play(
                        idExito, 1.0f, 1.0f, 1, 0, 1.0f
                    )
                    estadoAudio = "¡Bienvenido jugador $vacio!"
                } else {
                    soundPool.play(
                        idError, 1.0f, 1.0f, 1, 0, 1.0f
                    )
                    estadoAudio = "Alerta: No hay nada escrito"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("1. Validar nombre de jugador")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                soundPool.play(
                    idExito, 1.0f, 1.0f, 1, 0, 0.8f
                )
                estadoAudio = "Reproduciendo a 0.8x velocidad"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2. Reproducir sonido a 0.8x")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                soundPool.play(
                    idVictoria, 1.0f, 1.0f, 1, 0, 1.5f
                )
                estadoAudio = "Reproduciendo a 1.5x velocidad"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("3. Reproducir sonido a 1.5x")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                // Se elimina el repeat(3) y se asigna 2 al parámetro de loop
                soundPool.play(
                    idPacman,
                    1.0f, // Volumen izquierdo
                    1.0f, // Volumen derecho
                    1,    // Prioridad
                    2,    // Loop: 2 repeticiones extra (3 reproducciones en total)
                    0.5f  // Velocidad
                )

                estadoAudio = "Sonido Pacman reproducido 3 veces a 0.5x"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("4. Pacman grave x3")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = estadoAudio,
            fontSize = 16.sp
        )
    }
}