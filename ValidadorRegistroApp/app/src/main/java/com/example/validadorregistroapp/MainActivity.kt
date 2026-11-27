package com.example.validadorregistroapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ValidadorRegistroScreen()
                }
            }
        }
    }
}

@Composable
fun ValidadorRegistroScreen() {
    var nombreInput by remember { mutableStateOf("") }
    var correoInput by remember { mutableStateOf("") }
    var edadInput by remember { mutableStateOf("") }
    var resultadoTexto by remember { mutableStateOf("Área de Impresión en Pantalla") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Problema 3: Registro de Perfil",
            style = MaterialTheme.typography.titleLarge
        )

        // Campo 1: Nombre (Teclado Alfabético)
        OutlinedTextField(
            value = nombreInput,
            onValueChange = { nombreInput = it },
            label = { Text("Nombre completo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Campo 2: Correo Institucional (Teclado Email)
        OutlinedTextField(
            value = correoInput,
            onValueChange = { correoInput = it },
            label = { Text("Correo institucional") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Campo 3: Edad (Teclado Numérico)
        OutlinedTextField(
            value = edadInput,
            onValueChange = { edadInput = it },
            label = { Text("Edad (15 a 99 años)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Botón de validación
        Button(
            onClick = {
                val nombreLimpio = nombreInput.trim()
                val edadNum = edadInput.toIntOrNull()

                // Validación escalonada usando 'when'
                resultadoTexto = when {
                    nombreLimpio.length < 3 -> {
                        "Validación fallida: El nombre debe tener al menos 3 letras."
                    }
                    !correoInput.contains("@") || !correoInput.contains(".") -> {
                        "Validación fallida: El correo debe incluir '@' y un dominio con punto"
                    }
                    edadNum == null || edadNum !in 15..99 -> {
                        "Validación fallida: La edad debe ser un número entre 15 y 99 años."
                    }
                    else -> {
                        // Clasificación de edad si todas las reglas pasan
                        val categoria = if (edadNum >= 18) "Mayor de edad" else "Menor de edad"
                        "REGISTRO EXITOSO | Alumno: $nombreLimpio | Contacto: $correoInput | Edad: $edadNum años ($categoria)"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Validar e Imprimir Registro")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Área de impresión en pantalla
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = resultadoTexto,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}