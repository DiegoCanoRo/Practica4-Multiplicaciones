package com.example.practica4

import android.content.Context

object ArchivoPuntaje {
    private const val nombre_archivo = "puntajes_multiplicación.txt"

    fun guardarResultado(context: Context, aciertos: Int, errores: Int, nivel: String) {
        val fecha = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date())
        val linea = "$fecha - Nivel: $nivel | A: $aciertos | E: $errores\n"

        try {
            context.openFileOutput(nombre_archivo, Context.MODE_APPEND).use {
                output ->
                output.write(linea.toByteArray())
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    // esta funcion lee todo el archivo y lo devuelve como una lista de líneas
    fun leerTodos(context: Context): List<String> {
        return try {
            context.openFileInput(nombre_archivo).bufferedReader().readLines().reversed()
        } catch (e: Exception) {
            emptyList() //si no existe el archivo regresa una lista vacia
        }
    }
}
