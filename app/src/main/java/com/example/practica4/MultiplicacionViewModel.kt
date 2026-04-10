package com.example.practica4

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MultiplicacionViewModel: ViewModel() {
    val numero1 = MutableLiveData<Int>()
    val numero2 = MutableLiveData<Int>()
    val aciertos = MutableLiveData(0)
    val errores = MutableLiveData(0)
    val preguntaActual = MutableLiveData(1)
    val juegoTerminado = MutableLiveData(false)

    var rangoMax = 10
    val preguntasPorRonda = 5

    // esta funcion determinara hasta que rango maximo llegaran los numeros de las multiplicaciones
    //dependiendo de la dificultad elegida
    fun iniciarJuego(nivel:String?){
        rangoMax = when(nivel){
            "facil" -> 5
            "medio" -> 10
            "dificil" -> 16
            else -> 10
        }
        generarOperacion()
    }

    //se generan los numeros aleatoriamente
    fun generarOperacion(){
        numero1.value=(1..rangoMax).random()
        numero2.value=(1..rangoMax).random()
    }

    fun validarRespuesta(respuestaUsuario:Int){
        //extrae lso valores del livedata
        val n1 = numero1.value ?: 0
        val n2 = numero2.value ?: 0
        val correcto = n1 * n2

        //verificar la respuesta del usuario
        if (respuestaUsuario == correcto) {
            aciertos.value = (aciertos.value ?: 0) + 1
        } else {
            errores.value = (errores.value ?: 0) + 1
        }

        //revisa si aun quedan preguntas por hacer, si es asi se genera otra operacion
        //si no termina el juego
        if (preguntaActual.value!! < preguntasPorRonda) {
            preguntaActual.value = preguntaActual.value!! + 1
            generarOperacion()
        } else {
            juegoTerminado.value = true
        }
    }
}