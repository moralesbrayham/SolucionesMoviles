package com.example.tableromultimediaapp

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TableroMultimediaScreen()
                }
            }
        }
    }
}

@Composable
fun TableroMultimediaScreen() {
    val context = LocalContext.current

    // Variables de estado[cite: 1, 2]
    var nombreUsuario by remember { mutableStateOf("") }
    var imagenActual by remember { mutableStateOf(R.drawable.portada) }
    var reproducciones by remember { mutableStateOf(0) }
    var efectoActivo by remember { mutableStateOf("Ninguno") }
    var mensajeAlerta by remember { mutableStateOf("") }

    // Regla 1: Inicialización y precarga de SoundPool[cite: 1]
    val soundPool = remember {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    val idGuitarra = remember { soundPool.load(context, R.raw.guitarra, 1) }
    val idBateria = remember { soundPool.load(context, R.raw.bateria, 1) }
    val idPiano = remember { soundPool.load(context, R.raw.piano, 1) }

    // Liberación de memoria al cerrar la app[cite: 2]
    DisposableEffect(Unit) {
        onDispose {
            soundPool.release()
        }
    }

    // Función auxiliar para validar y reproducir
    fun activarEfecto(idSonido: Int, idImagen: Int, nombreEfecto: String) {
        if (nombreUsuario.trim().isEmpty()) {
            // Regla 3: Validación sin nombre[cite: 1]
            mensajeAlerta = "Alerta: Escribe tu nombre antes de usar el tablero multimedia."
        } else {
            // Regla 2: Cambio de imagen, disparo de sonido y conteo[cite: 1]
            mensajeAlerta = ""
            soundPool.play(idSonido, 1.0f, 1.0f, 1, 0, 1.0f)
            imagenActual = idImagen
            efectoActivo = nombreEfecto
            reproducciones++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Visor de Imagen[cite: 1]
        Image(
            painter = painterResource(id = imagenActual),
            contentDescription = "Visor Multimedia",
            modifier = Modifier.size(150.dp)
        )

        // Campo de texto para el nombre[cite: 1]
        OutlinedTextField(
            value = nombreUsuario,
            onValueChange = { nombreUsuario = it },
            label = { Text("Nombre del usuario / músico") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (mensajeAlerta.isNotEmpty()) {
            Text(
                text = mensajeAlerta,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        // Botón 1: Guitarra[cite: 1]
        Button(
            onClick = { activarEfecto(idGuitarra, R.drawable.guitarra, "Guitarra") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("► Botón 1: Guitarra (Audio + Imagen)")
        }

        // Botón 2: Batería[cite: 1]
        Button(
            onClick = { activarEfecto(idBateria, R.drawable.bateria, "Batería") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("► Botón 2: Batería (Audio + Imagen)")
        }

        // Botón 3: Piano[cite: 1]
        Button(
            onClick = { activarEfecto(idPiano, R.drawable.piano, "Piano") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("► Botón 3: Piano (Audio + Imagen)")
        }

        Spacer(modifier = Modifier.weight(1f))

        // Etiqueta de Estado[cite: 1]
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Estado Multimedia", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                if (nombreUsuario.isNotBlank() && reproducciones > 0) {
                    Text("Usuario: $nombreUsuario | Efecto activo: $efectoActivo")
                    Text("Reproducciones totales en sesión: $reproducciones")
                } else {
                    Text("Esperando interacción...")
                }
            }
        }
    }
}