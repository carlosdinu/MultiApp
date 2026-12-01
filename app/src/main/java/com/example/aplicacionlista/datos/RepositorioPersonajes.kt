package com.example.aplicacionlista.datos

import com.example.aplicacionlista.modelo.Clase
import com.example.aplicacionlista.modelo.Personaje

interface RepositorioPersonajes {

    fun poblar() {
        nuevoPersonaje(
            Personaje(
                "Rex", "Pistolero", Clase.PISTOLERO,
                "Vaquero de la pradera. Rápido con la pistola y siempre el primero en llegar a la pelea. Su sombrero nunca toca el suelo.",
                4
            )
        )
        nuevoPersonaje(
            Personaje(
                "Bruno", "Escopetero", Clase.ESCOPETERO,
                "Duro como una roca. De cerca nadie aguanta un disparo suyo: su escopeta manda a volar a cualquiera fuera del mapa.",
                4
            )
        )
        nuevoPersonaje(
            Personaje(
                "Zip", "Metralleta", Clase.METRALLETA,
                "El más rápido del grupo. Dispara sin parar y nunca se queda quieto. Lleva la gorra al revés para ir más aerodinámico.",
                5
            )
        )
        nuevoPersonaje(
            Personaje(
                "Ojo", "Francotirador", Clase.FRANCOTIRADOR,
                "Paciente y silencioso. Un solo disparo suyo basta para lanzar a cualquiera al vacío. Dicen que el parche es solo por estilo.",
                3
            )
        )
        nuevoPersonaje(
            Personaje(
                "Bot-9", "Robot enemigo", Clase.BOT,
                "La inteligencia artificial que controla a los enemigos de Crazy Guns. Analiza tus movimientos y nunca se cansa.",
                2
            )
        )
    }

    fun nuevoPersonaje(p: Personaje)
    fun actualizar(id: Int, p: Personaje)
    fun borrar(id: Int)
    fun buscar(id: Int): Personaje
    fun longitud(): Int
}