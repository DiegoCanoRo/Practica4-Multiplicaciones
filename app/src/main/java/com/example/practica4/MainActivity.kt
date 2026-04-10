package com.example.practica4

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practica4.ui.theme.Practica4Theme
import kotlin.jvm.java

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // estado que permite alternar entre la vista del menú y la del historial sin cambiar de Activity
            var pantallaActual by rememberSaveable { mutableStateOf("menu") }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFF0F7FF) // establece el azul muy claro como color base
            ) {
                // estructura de control que decide qué pantalla dibujar según el estado actual
                when (pantallaActual) {
                    "menu" -> PantallaMenuPrincipal(
                        onIniciar = { nivel ->
                            // crea un Intent para saltar a la pantalla de ejercicios pasando el nivel seleccionado
                            val intent = Intent(this, PantallaEjerciciosActivity::class.java)
                            intent.putExtra("NIVEL", nivel)
                            startActivity(intent)
                        },
                        onVerScores = { pantallaActual = "scores" } // cambia el estado para mostrar el historial
                    )
                    "scores" -> PantallaScores(
                        context = this,
                        onVolver = { pantallaActual = "menu" } // regresa el estado a la vista del menú
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaMenuPrincipal(onIniciar: (String) -> Unit, onVerScores: () -> Unit) {
    // estado local para recordar qué dificultad ha marcado el usuario
    var nivelSeleccionado by remember { mutableStateOf("medio") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // tarjeta que contiene el título principal de la aplicación
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.padding(bottom = 40.dp)
        ) {
            Text(
                text = "Tablas de Multiplicar",
                modifier = Modifier.padding(vertical = 20.dp, horizontal = 30.dp),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
        }

        Text(
            text = "Elige un nivel de dificultad",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // contenedor blanco con los RadioButtons para elegir la dificultad del juego
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val opciones = listOf(
                    "facil" to "Nivel Fácil: Tablas del 1 al 5",
                    "medio" to "Nivel Medio: Tablas del 1 al 10",
                    "dificil" to "Nivel Difícil: Tablas del 1 al 15"
                )
                opciones.forEach { (id, texto) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = nivelSeleccionado == id,
                            onClick = { nivelSeleccionado = id }
                        )
                        Text(texto, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // botón que dispara la navegación hacia la actividad de ejercicios
        Button(
            onClick = { onIniciar(nivelSeleccionado) },
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Iniciar", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // botón secundario que permite consultar las puntuaciones anteriores guardadas
        OutlinedButton(
            onClick = onVerScores,
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(48.dp),
            border = BorderStroke(2.dp, Color(0xFF2196F3)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Ver puntajes guardados", color = Color(0xFF2196F3), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun PantallaScores(context: Context, onVolver: () -> Unit) {
    // recupera la lista de todas las partidas almacenadas en el archivo de texto
    val historial = remember { ArchivoPuntaje.leerTodos(context) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Historial de Partidas",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF2196F3),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // caso cuando el archivo de historial no tenga datos
        if (historial.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Aún no tienes partidas guardadas.", color = Color.Gray)
            }
        } else {
            // lista que dibuja dinamicamente cada registro del historial
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(historial) { linea ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.padding(vertical = 6.dp).fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = linea,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF333333)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // botónpara salir de la vista de scores y volver al menú principal
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Text("Volver al menú", fontWeight = FontWeight.Bold)
        }
    }
}