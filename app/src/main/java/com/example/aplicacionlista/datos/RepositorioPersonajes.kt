package com.example.aplicacionlista.datos

import com.example.aplicacionlista.modelo.Bando
import com.example.aplicacionlista.modelo.Personaje

interface RepositorioPersonajes {

    fun poblar() {
        nuevoPersonaje(Personaje("Shard", "Piedra", Bando.SHARD))
        nuevoPersonaje(Personaje("Blue", "Diamante azul", Bando.BLUE))
        nuevoPersonaje(Personaje("Yellow", "Diamante amarillo", Bando.YELLOW))
        nuevoPersonaje(Personaje("Red", "Diamante rojo", Bando.RED))
        nuevoPersonaje(Personaje("Green", "Diamante verde", Bando.GREEN))
    }

    fun nuevoPersonaje(p: Personaje)
    fun actualizar(id: Int, p: Personaje)
    fun borrar(id: Int)
    fun buscar(id: Int): Personaje
    fun longitud(): Int

}