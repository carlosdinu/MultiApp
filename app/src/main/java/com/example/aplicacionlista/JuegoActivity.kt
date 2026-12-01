package com.example.aplicacionlista

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacionlista.modelo.Jugada

/**
 * Juego de piedra, papel o tijera contra la aplicación.
 *
 *  - El usuario elige su jugada con uno de los tres botones.
 *  - La app "piensa" durante medio segundo mostrando jugadas al azar
 *    y después revela su elección real, también aleatoria.
 *  - Se indica si el usuario gana, pierde o empata y se actualiza el marcador.
 *  - El marcador se conserva al girar el móvil y se puede reiniciar.
 */
class JuegoActivity : AppCompatActivity() {

    private var victorias = 0
    private var empates = 0
    private var derrotas = 0

    private lateinit var textoJugador: TextView
    private lateinit var textoApp: TextView
    private lateinit var textoResultado: TextView
    private lateinit var textoDetalle: TextView
    private lateinit var textoVictorias: TextView
    private lateinit var textoEmpates: TextView
    private lateinit var textoDerrotas: TextView
    private lateinit var botones: List<Button>

    private var animacion: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_juego)

        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        textoJugador = findViewById(R.id.textoJugador)
        textoApp = findViewById(R.id.textoApp)
        textoResultado = findViewById(R.id.textoResultado)
        textoDetalle = findViewById(R.id.textoDetalle)
        textoVictorias = findViewById(R.id.textoVictorias)
        textoEmpates = findViewById(R.id.textoEmpates)
        textoDerrotas = findViewById(R.id.textoDerrotas)

        val botonPiedra = findViewById<Button>(R.id.botonPiedra)
        val botonPapel = findViewById<Button>(R.id.botonPapel)
        val botonTijera = findViewById<Button>(R.id.botonTijera)
        botones = listOf(botonPiedra, botonPapel, botonTijera)

        botonPiedra.setOnClickListener { jugar(Jugada.PIEDRA) }
        botonPapel.setOnClickListener { jugar(Jugada.PAPEL) }
        botonTijera.setOnClickListener { jugar(Jugada.TIJERA) }
        findViewById<Button>(R.id.botonReiniciar).setOnClickListener { reiniciar() }

        // Recupera el marcador si se ha girado el móvil
        savedInstanceState?.let {
            victorias = it.getInt("victorias")
            empates = it.getInt("empates")
            derrotas = it.getInt("derrotas")
        }
        actualizarMarcador()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("victorias", victorias)
        outState.putInt("empates", empates)
        outState.putInt("derrotas", derrotas)
    }

    private fun jugar(jugada: Jugada) {
        activarBotones(false)
        textoJugador.text = jugada.emoji
        textoResultado.text = "La app está pensando…"
        textoResultado.setTextColor(ContextCompat.getColor(this, R.color.azul_900))
        textoDetalle.text = ""

        // "Ruleta": muestra jugadas al azar durante medio segundo
        animacion = ValueAnimator.ofInt(0, 10).apply {
            duration = 600
            addUpdateListener { textoApp.text = Jugada.values().random().emoji }
            doOnEnd { resolver(jugada, Jugada.values().random()) }
            start()
        }
    }

    private fun resolver(jugador: Jugada, app: Jugada) {
        textoApp.text = app.emoji

        when {
            jugador == app -> {
                empates++
                mostrarResultado("¡Empate!", ContextCompat.getColor(this, R.color.azul_700))
                textoDetalle.text = "Los dos habéis elegido ${jugador.nombre.lowercase()}"
            }
            jugador.ganaA(app) -> {
                victorias++
                mostrarResultado("¡Has ganado!", Color.parseColor("#2E7D32"))
                textoDetalle.text = "${jugador.nombre} gana a ${app.nombre.lowercase()}"
            }
            else -> {
                derrotas++
                mostrarResultado("Has perdido", Color.parseColor("#C62828"))
                textoDetalle.text = "${app.nombre} gana a ${jugador.nombre.lowercase()}"
            }
        }

        actualizarMarcador()
        activarBotones(true)
    }

    // Muestra el resultado con un pequeño rebote
    private fun mostrarResultado(texto: String, color: Int) {
        textoResultado.text = texto
        textoResultado.setTextColor(color)
        textoResultado.scaleX = 0.6f
        textoResultado.scaleY = 0.6f
        textoResultado.animate().scaleX(1f).scaleY(1f).setDuration(300).start()
    }

    private fun reiniciar() {
        victorias = 0
        empates = 0
        derrotas = 0
        textoJugador.text = "❔"
        textoApp.text = "❔"
        textoResultado.text = "Elige tu jugada"
        textoResultado.setTextColor(ContextCompat.getColor(this, R.color.azul_900))
        textoDetalle.text = ""
        actualizarMarcador()
    }

    private fun actualizarMarcador() {
        textoVictorias.text = victorias.toString()
        textoEmpates.text = empates.toString()
        textoDerrotas.text = derrotas.toString()
    }

    // Evita pulsar otra jugada mientras la app "piensa"
    private fun activarBotones(activos: Boolean) {
        botones.forEach {
            it.isEnabled = activos
            it.alpha = if (activos) 1f else 0.5f
        }
    }

    override fun onDestroy() {
        animacion?.cancel()
        super.onDestroy()
    }
}