package com.example.practica4
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp

class ResultadosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // se extraen los datos del Intent enviados desde la pantalla de ejercicios
        val aciertos = intent.getIntExtra("ACIERTOS", 0)
        val errores = intent.getIntExtra("ERRORES", 0)
        val nivel = intent.getStringExtra("NIVEL") ?: "N/A"

        // guardamos el puntaje actual en el archivo
        ArchivoPuntaje.guardarResultado(this, aciertos, errores, nivel)

        setContent {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Buen trabajo", style = MaterialTheme.typography.headlineMedium)
                Text("Aciertos: $aciertos", color = MaterialTheme.colorScheme.primary)
                Text("Errores: $errores", color = MaterialTheme.colorScheme.error)

                val mensaje = if (aciertos > 3) "Muy bien" else "Sigue practicando"
                Text(mensaje, modifier = Modifier.padding(20.dp))

                Button(onClick = { finish() }) {
                    Text("Volver a intentar")
                }
            }
        }
    }
}