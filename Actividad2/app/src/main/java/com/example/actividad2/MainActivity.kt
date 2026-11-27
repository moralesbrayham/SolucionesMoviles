package com.example.actividad2

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    PantallaEfectosAudio()
                }
            }
        }
    }
}

@Composable
fun PantallaEfectosAudio() {
    val context = LocalContext.current

    var animalSeleccionado by remember {
        mutableStateOf("")
    }

    var estadoAudio by remember {
        mutableStateOf("Selecciona un animal")
    }

    val soundPool = remember {
        val atributosAudio = AudioAttributes.Builder()
            .setUsage(
                AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
            )
            .setContentType(
                AudioAttributes.CONTENT_TYPE_SONIFICATION
            )
            .build()

        SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(atributosAudio)
            .build()
    }

    val sonidos = remember {
        mapOf(
            "gato" to soundPool.load(context, R.raw.gato, 1),
            "perro" to soundPool.load(context, R.raw.perro, 1),
            "vaca" to soundPool.load(context, R.raw.vaca, 1),
            "caballo" to soundPool.load(context, R.raw.caballo, 1)
        )
    }

    var sonidosCargados by remember {
        mutableStateOf(false)
    }

    DisposableEffect(soundPool) {
        val listener =
            android.media.SoundPool.OnLoadCompleteListener {
                    _, _, _ ->
                // La carga de sonidos se completa en segundo plano.
            }

        soundPool.setOnLoadCompleteListener(listener)

        onDispose {
            soundPool.release()
        }
    }

    LaunchedEffect(soundPool) {
        // Da tiempo para cargar los sonidos cortos.
        delay(500)
        sonidosCargados = true
    }

    fun reproducirAnimal(animal: String) {
        animalSeleccionado = animal
        estadoAudio = "Sonido: $animal"

        val idSonido = sonidos[animal] ?: return

        if (sonidosCargados) {
            soundPool.stop(sonidos.values.first())
            soundPool.play(
                idSonido,
                1.0f,
                1.0f,
                1,
                0,
                1.0f
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sonidos de animales",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            tonalElevation = 4.dp,
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (animalSeleccionado.isNotEmpty()) {
                    val imagenId = when (animalSeleccionado) {
                        "gato" -> R.drawable.gato
                        "perro" -> R.drawable.perro
                        "vaca" -> R.drawable.vaca
                        "caballo" -> R.drawable.caballo
                        else -> 0
                    }

                    if (imagenId != 0) {
                        Image(
                            painter = painterResource(imagenId),
                            contentDescription = animalSeleccionado,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(12.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    Text(
                        text = "Elige un animal",
                        fontSize = 20.sp
                    )
                }

                Text(
                    text = estadoAudio,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { reproducirAnimal("gato") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Gato")
            }

            Button(
                onClick = { reproducirAnimal("perro") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Perro")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { reproducirAnimal("vaca") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Vaca")
            }

            Button(
                onClick = { reproducirAnimal("caballo") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Caballo")
            }
        }
    }
}
