package com.example.practica4



import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class PantallaEjerciciosActivity : ComponentActivity() {
    // se vincula el ViewModel para manejar la lógica y conservar los datos
    private val viewModel: MultiplicacionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // se recibe el nivel elegido y se inicializa la partida en el ViewModel
        val nivel = intent.getStringExtra("NIVEL")
        viewModel.iniciarJuego(nivel)

        setContent {

            // se establece el fondo azul claro para toda la pantalla
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF0F7FF)) {
                // se observan los LiveData del ViewModel para reaccionar alos cambios
                val n1 by viewModel.numero1.observeAsState(0)
                val n2 by viewModel.numero2.observeAsState(0)
                val pActual by viewModel.preguntaActual.observeAsState(1)
                val terminado by viewModel.juegoTerminado.observeAsState(false)
                val focusRequester = remember { FocusRequester() }
                val focusManager = LocalFocusManager.current


                // estados para controlar el texto ingresado y la visibilidad de la retroalimentación
                var respuestaTexto by remember { mutableStateOf("") }
                var mostrarRetroalimentacion by remember { mutableStateOf(false) }
                var esCorrecto by remember { mutableStateOf(false) }

                // variables para congelar los datos de la pregunta contestada y mostrarlos en el diálogo
                var numGuardado1 by remember { mutableStateOf(0) }
                var numGuardado2 by remember { mutableStateOf(0) }
                var resultadoCorrectoGuardado by remember { mutableStateOf(0) }

                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }

                // lanza la actividad de resultados mediante un Intent cuando el juego termina
                if (terminado && !mostrarRetroalimentacion) {
                    LaunchedEffect(Unit) {
                        val intent = Intent(this@PantallaEjerciciosActivity,
                            ResultadosActivity::class.java).apply {
                            putExtra("ACIERTOS", viewModel.aciertos.value)
                            putExtra("ERRORES", viewModel.errores.value)
                            putExtra("NIVEL", nivel)
                        }
                        startActivity(intent)
                        finish()
                    }
                }

                // muestra un diálogo que informa al usuario si acertó o falló la operación
                if (mostrarRetroalimentacion) {
                    AlertDialog(
                        onDismissRequest = { },
                        confirmButton = {
                            Button(onClick = { mostrarRetroalimentacion = false
                                focusManager.clearFocus()

                                focusRequester.requestFocus()
                            }) {
                                Text("Continuar")
                            }
                        },
                        title = {
                            Text(
                                if (esCorrecto) "Correcto" else "Incorrecto",
                                color = if (esCorrecto) Color(0xFF4CAF50) else Color(0xFFF44336),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                if (esCorrecto) "Bien hecho"
                                else "El resultado de $numGuardado1 x $numGuardado2 era $resultadoCorrectoGuardado",
                                fontSize = 18.sp
                            )
                        }
                    )
                }

                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // tarjeta en la parte superior que indica el número de pregunta actual
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text(
                            text = "Pregunta $pActual de ${viewModel.preguntasPorRonda}",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF2196F3)
                        )
                    }

                    Spacer(modifier = Modifier.weight(0.5f))

                    // tarjeta central que muestra la operación matemática
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$n1 × $n2 = ?",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 55.sp,
                                    color = Color(0xFF333333)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // campo de texto que solo permite el ingreso de números para la respuesta
                    OutlinedTextField(
                        value = respuestaTexto,
                        onValueChange = { input ->
                            // valida que el texto sea numérico y no exceda 4 dígitos
                            if (input.all { it.isDigit() } && input.length <= 4) {
                                respuestaTexto = input
                            }
                        },
                        label = { Text("Respuesta") },
                        modifier = Modifier.fillMaxWidth(0.6f).focusRequester(focusRequester),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    // botón para verificar la respuesta y avanzar en la lógica del juego
                    Button(
                        onClick = {
                            val respValida = respuestaTexto.toIntOrNull()

                            if (respValida != null) {
                                // respalda la pregunta actual antes de que el ViewModel genere la siguiente
                                numGuardado1 = n1
                                numGuardado2 = n2
                                resultadoCorrectoGuardado = n1 * n2

                                esCorrecto = (respValida == resultadoCorrectoGuardado)

                                // procesa la respuesta en el ViewModel
                                viewModel.validarRespuesta(respValida)

                                respuestaTexto = ""
                                mostrarRetroalimentacion = true
                                focusRequester.requestFocus()
                            } else {
                                // notifica al usuario si el campo está vacío o es inválido
                                Toast.makeText(
                                    this@PantallaEjerciciosActivity,
                                    "Ingresa un número válido",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Revisar", style = MaterialTheme.typography.titleLarge)
                    }

                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}