package com.example.calculadorapropinaapp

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
                    CalculadoraPropinaScreen()
                }
            }
        }
    }
}

@Composable
fun CalculadoraPropinaScreen() {
    // Variables de estado para los inputs y el texto de resultado
    var montoInput by remember { mutableStateOf("") }
    var personasInput by remember { mutableStateOf("") }
    var resultadoTexto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Problema 2: División de Cuenta",
            style = MaterialTheme.typography.headlineSmall
        )

        // Campo 1: Monto total de la cuenta (Teclado Decimal)
        OutlinedTextField(
            value = montoInput,
            onValueChange = { montoInput = it },
            label = { Text("Monto total de la cuenta ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Campo 2: Número de personas a dividir (Teclado Numérico Entero)
        OutlinedTextField(
            value = personasInput,
            onValueChange = { personasInput = it },
            label = { Text("Número de personas a dividir") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Botón para procesar los cálculos
        Button(
            onClick = {
                // 1. Conversión segura sin cierres (Regla 1)
                val monto = montoInput.toDoubleOrNull()
                val personas = personasInput.toIntOrNull()

                if (monto == null || personas == null) {
                    resultadoTexto = "Error: Verifica que ambos campos contengan números válidos."
                }
                // 2. Validación de rangos mayores a cero (Regla 2)
                else if (monto <= 0.0 || personas < 1) {
                    resultadoTexto = "Error: Ingresa un monto mayor a 0 y al menos 1 persona."
                }
                // 3. Cálculo matemático e impresión a 2 decimales (Regla 3)
                else {
                    val propina = monto * 0.15
                    val totalConPropina = monto + propina
                    val pagoPorPersona = totalConPropina / personas

                    val propinaFormateada = "$%.2f".format(propina)
                    val totalFormateado = "$%.2f".format(totalConPropina)
                    val pagoPorPersonaFormateado = "$%.2f".format(pagoPorPersona)

                    resultadoTexto = "Propina (15%%): %s  Total: %s\nPago por persona: %s".format(
                        propinaFormateada,
                        totalFormateado,
                        pagoPorPersonaFormateado
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular Pago por Persona")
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
                    text = if (resultadoTexto.isEmpty()) "Área de impresión en Pantalla" else resultadoTexto,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}