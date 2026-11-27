package com.example.consoladj

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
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
                    ConsolaDjScreen()
                }
            }
        }
    }
}

@Composable
fun ConsolaDjScreen() {
    val context = LocalContext.current

    // Variables de estado de la interfaz
    var velocidadInput by remember { mutableStateOf("1.0") }
    var imagenActual by remember { mutableStateOf(R.drawable.disco_pausa) }
    var estadoTexto by remember { mutableStateOf("Esperando interacción...") }

    // Inicialización del MediaPlayer para la música de fondo larga[cite: 1, 2]
    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.pista_fondo).apply {
            isLooping = true // Activa el bucle[cite: 1]
        }
    }

    // Inicialización de SoundPool para los efectos superpuestos[cite: 1, 2]
    val soundPool = remember {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    val idLaser = remember { soundPool.load(context, R.raw.efecto_laser, 1) }
    val idAplauso = remember { soundPool.load(context, R.raw.efecto_aplauso, 1) }

    // Liberación doble de memoria al cerrar la app[cite: 1, 2]
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.release()
            soundPool.release()
        }
    }

    // Función auxiliar para disparar efectos con el modulador de tono
    fun dispararEfecto(idEfecto: Int, nombreEfecto: String) {
        // Regla 2: Conversión y validación de rango[cite: 1, 2]
        val velocidad = velocidadInput.toFloatOrNull()

        if (velocidad == null || velocidad !in 0.5f..2.0f) {
            estadoTexto = "Error: Ingresa una velocidad válida entre 0.5 (grave) y 2.0 (agudo)."
        } else {
            soundPool.play(idEfecto, 1f, 1f, 1, 0, velocidad)
            val tipoTono = if (velocidad > 1.0f) "Agudo" else if (velocidad < 1.0f) "Grave" else "Normal"
            estadoTexto = "Pista Fondo: ${if (mediaPlayer.isPlaying) "Reproduciendo" else "En pausa"} | Efecto DJ: ${velocidad}x ($tipoTono)"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("S2 - Práctica 2: Consola DJ Audio", fontSize = 20.sp)

        // Visor Multimedia Superior[cite: 1]
        Image(
            painter = painterResource(id = imagenActual),
            contentDescription = "Portada de Pista Activa",
            modifier = Modifier.size(150.dp)
        )

        // Modulador de Tono por Teclado[cite: 1]
        OutlinedTextField(
            value = velocidadInput,
            onValueChange = { velocidadInput = it },
            label = { Text("Velocidad / Tono del Efecto (0.5 a 2.0)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
        )

        // Regla 1: Control de Pista (MediaPlayer)[cite: 1, 2]
        Button(
            onClick = {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                    imagenActual = R.drawable.disco_pausa
                    estadoTexto = "Pista de fondo: En pausa"
                } else {
                    mediaPlayer.start()
                    imagenActual = R.drawable.disco_activo
                    estadoTexto = "Pista de fondo: Reproduciendo"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("► Play / || Pausa Pista Fondo (MediaPlayer)")
        }

        // Controles de SoundPool[cite: 1]
        Button(
            onClick = { dispararEfecto(idLaser, "Láser") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("► Disparar Efecto Láser con Tono (SoundPool)")
        }

        Button(
            onClick = { dispararEfecto(idAplauso, "Aplauso") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("► Disparar Efecto Aplauso con Tono (SoundPool)")
        }

        // Botón Detener Todo y Reiniciar[cite: 1]
        Button(
            onClick = {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                    mediaPlayer.seekTo(0)
                }
                imagenActual = R.drawable.disco_pausa
                estadoTexto = "Pista y efectos detenidos."
                velocidadInput = "1.0"
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("■ Detener Todo y Reiniciar")
        }

        Spacer(modifier = Modifier.weight(1f))

        // Estado Multimedia Impreso en Pantalla[cite: 1]
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Estado Multimedia Impreso en Pantalla:", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(estadoTexto)
            }
        }
    }
}