package com.example.aplicacionlista.modelo

enum class Jugada(val emoji: String, val nombre: String) {
    PIEDRA("✊", "Piedra"),
    PAPEL("✋", "Papel"),
    TIJERA("✌️", "Tijera");

    fun ganaA(otra: Jugada): Boolean = when (this) {
        PIEDRA -> otra == TIJERA
        PAPEL -> otra == PIEDRA
        TIJERA -> otra == PAPEL
    }
}