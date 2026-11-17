package com.example.aplicacionlista

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

/**
 * Pantalla principal de MultiApp.
 *
 * Da acceso a las cuatro funciones de la aplicación mediante tarjetas:
 *  - Calculadora, Conversor y Juego: de momento muestran un aviso "próximamente".
 *  - Lista: abre ListaActivity.
 *
 * Además de la navegación, se encarga de la parte visual del menú:
 *  - Activa el modo edge-to-edge y ajusta el padding a las barras del sistema,
 *    poniendo sus iconos en blanco para que se vean sobre el fondo oscuro.
 *  - animarEntrada(): al abrir la pantalla, las tarjetas aparecen una tras otra
 *    con un fundido y un desplazamiento hacia arriba.
 *  - animarPulsacion(): al tocar una tarjeta se encoge ligeramente y, al soltarla,
 *    vuelve a su tamaño con un pequeño rebote. Si se usa ratón, crece al pasar por encima.
 *  - animarCirculos(): los dos círculos decorativos del fondo flotan y cambian
 *    de tamaño en bucle infinito.
 *
 * En onDestroy() se cancelan las animaciones infinitas para no consumir
 * recursos cuando la pantalla se cierra.
 */

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val cardCalculadora = findViewById<MaterialCardView>(R.id.cardCalculadora)
        val cardConversor = findViewById<MaterialCardView>(R.id.cardConversor)
        val cardJuego = findViewById<MaterialCardView>(R.id.cardJuego)
        val cardLista = findViewById<MaterialCardView>(R.id.cardLista)

        cardCalculadora.setOnClickListener {
            startActivity(Intent(this, CalculadoraActivity::class.java))
        }
        cardConversor.setOnClickListener { proximamente("Conversor") }
        cardJuego.setOnClickListener { proximamente("Juego") }
        cardLista.setOnClickListener {
            startActivity(Intent(this, ListaActivity::class.java))
        }
        animarEntrada(listOf(cardCalculadora, cardConversor, cardJuego, cardLista))
        listOf(cardCalculadora, cardConversor, cardJuego, cardLista).forEach { animarPulsacion(it) }
        animarCirculos()
    }

    private fun proximamente(nombre: String) {
        Toast.makeText(this, "$nombre: proximamente", Toast.LENGTH_SHORT).show()
    }

    private fun animarEntrada(tarjetas: List<View>) {
        tarjetas.forEachIndexed { i, tarjeta ->
            tarjeta.alpha = 0f
            tarjeta.translationY = 80f
            tarjeta.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(120L * i)
                .setDuration(450)
                .start()
        }
    }

    private fun animarPulsacion(tarjeta: View) {
        tarjeta.setOnTouchListener { v, evento ->
            when (evento.action) {
                MotionEvent.ACTION_DOWN -> v.animate()
                    .scaleX(0.94f).scaleY(0.94f)
                    .setDuration(100)
                    .start()

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate()
                    .scaleX(1f).scaleY(1f)
                    .setDuration(150)
                    .setInterpolator(OvershootInterpolator(3f))
                    .start()
            }
            false
        }
    }

    private val animaciones = mutableListOf<ObjectAnimator>()

    private fun animarCirculos() {
        flotar(findViewById(R.id.circulo1), desplazamiento = 40f, duracion = 4000L)
        flotar(findViewById(R.id.circulo2), desplazamiento = -30f, duracion = 5000L)
    }

    private fun flotar(circulo: View, desplazamiento: Float, duracion: Long) {
        val movimiento = ObjectAnimator.ofPropertyValuesHolder(
            circulo,
            PropertyValuesHolder.ofFloat(View.TRANSLATION_X, 0f, desplazamiento),
            PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, desplazamiento),
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.15f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.15f)
        ).apply {
            duration = duracion
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        animaciones.add(movimiento)
    }

    override fun onDestroy() {
        animaciones.forEach { it.cancel() }
        super.onDestroy()
    }
}
