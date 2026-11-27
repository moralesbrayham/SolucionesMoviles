package com.example.gafeteestudiantilapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Vinculación de vistas del XML
        val etNombreCompleto = findViewById<EditText>(R.id.etNombreCompleto)
        val btnGenerarGafete = findViewById<Button>(R.id.btnGenerarGafete)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)

        btnGenerarGafete.setOnClickListener {
            val entradaTexto = etNombreCompleto.text.toString()

            // Regla 1: Limpieza de espacios extremos
            val textoLimpio = entradaTexto.trim()

            // Regla 2: Validación de campo vacío
            if (textoLimpio.isEmpty()) {
                tvResultado.text = "Error: Escribe un nombre válido antes de generar el gafete."
            } else {
                // Regla 3: Transformaciones
                // a) Nombre en mayúsculas
                val nombreMayusculas = textoLimpio.uppercase()

                // b) Generar usuario con @ y guiones bajos (en minúsculas)
                val usuario = "@" + textoLimpio.lowercase().replace(" ", "_")

                // c) Conteo exacto de letras (sin contar los espacios)
                val cantidadLetras = textoLimpio.replace(" ", "").length

                // Formato de salida esperado
                tvResultado.text = "ESTUDIANTE: $nombreMayusculas\nUsuario: $usuario | Longitud: $cantidadLetras letras"

                // Regla 4: Reinicio de la caja de texto
                etNombreCompleto.text.clear()
            }
        }
    }
}