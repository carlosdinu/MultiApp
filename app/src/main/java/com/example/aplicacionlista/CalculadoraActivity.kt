package com.example.aplicacionlista

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

/**
 * Calculadora con suma, resta, multiplicación y división de números decimales.
 *
 * Funcionamiento:
 *  - "entrada" guarda el número que se está escribiendo como texto.
 *  - Al pulsar un operador, el número se guarda en "primerOperando" junto al operador.
 *  - Al pulsar "=", se calcula el resultado con el segundo número.
 *  - Se pueden encadenar operaciones (2 + 3 × 4 calcula paso a paso).
 *
 * Controla los casos que harían fallar la app: división entre 0,
 * varios puntos en un número, operadores seguidos y "=" sin segundo número.
 */
class CalculadoraActivity : AppCompatActivity() {

    private lateinit var pantalla: TextView
    private lateinit var pantallaOperacion: TextView

    private var entrada = "0"                  // número que se está escribiendo
    private var primerOperando: Double? = null
    private var operador: String? = null
    private var empezarNuevoNumero = false     // true tras pulsar un operador o "="

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calculadora)

        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        pantalla = findViewById(R.id.pantalla)
        pantallaOperacion = findViewById(R.id.pantallaOperacion)

        // Botones numéricos: la posición en la lista es el dígito
        val botonesNumero = listOf(
            R.id.numero0, R.id.numero1, R.id.numero2, R.id.numero3, R.id.numero4,
            R.id.numero5, R.id.numero6, R.id.numero7, R.id.numero8, R.id.numero9
        )
        botonesNumero.forEachIndexed { digito, id ->
            findViewById<Button>(id).setOnClickListener { pulsarDigito(digito.toString()) }
        }

        findViewById<Button>(R.id.opSuma).setOnClickListener { pulsarOperador("+") }
        findViewById<Button>(R.id.opResta).setOnClickListener { pulsarOperador("−") }
        findViewById<Button>(R.id.opMult).setOnClickListener { pulsarOperador("×") }
        findViewById<Button>(R.id.opDivision).setOnClickListener { pulsarOperador("÷") }
        findViewById<Button>(R.id.opPunto).setOnClickListener { pulsarPunto() }
        findViewById<Button>(R.id.opIgual).setOnClickListener { pulsarIgual() }
        findViewById<Button>(R.id.opBorrar).setOnClickListener { borrarUltimo() }
        findViewById<Button>(R.id.opClear).setOnClickListener { limpiar() }

        actualizarPantalla()
    }

    private fun pulsarDigito(digito: String) {
        if (empezarNuevoNumero) {
            entrada = "0"
            empezarNuevoNumero = false
        }
        if (entrada.count { it.isDigit() } >= 15) return   // límite de cifras

        entrada = if (entrada == "0") digito else entrada + digito
        actualizarPantalla()
    }

    private fun pulsarPunto() {
        if (empezarNuevoNumero) {
            entrada = "0"
            empezarNuevoNumero = false
        }
        if (!entrada.contains(".")) entrada += "."   // solo un punto por número
        actualizarPantalla()
    }

    private fun pulsarOperador(nuevoOperador: String) {
        val valor = entrada.toDouble()

        if (operador != null && !empezarNuevoNumero) {
            // Ya había una operación pendiente: se calcula antes de seguir
            val resultado = calcular(primerOperando!!, valor, operador!!)
            if (resultado == null) {
                mostrarError()
                return
            }
            primerOperando = resultado
            entrada = formatear(resultado)
        } else if (operador == null) {
            primerOperando = valor
        }
        // Si se pulsan dos operadores seguidos, solo se cambia el operador
        operador = nuevoOperador
        empezarNuevoNumero = true
        actualizarPantalla()
    }

    private fun pulsarIgual() {
        val op = operador ?: return
        val a = primerOperando ?: return
        if (empezarNuevoNumero) return   // falta el segundo número

        val b = entrada.toDouble()
        val resultado = calcular(a, b, op)
        if (resultado == null) {
            mostrarError()
            return
        }

        pantallaOperacion.text = "${formatear(a)} $op ${formatear(b)} ="
        entrada = formatear(resultado)
        pantalla.text = entrada

        primerOperando = null
        operador = null
        empezarNuevoNumero = true
    }

    private fun borrarUltimo() {
        if (empezarNuevoNumero) return   // no se borra un resultado
        entrada = entrada.dropLast(1)
        if (entrada.isEmpty() || entrada == "-") entrada = "0"
        actualizarPantalla()
    }

    private fun limpiar() {
        entrada = "0"
        primerOperando = null
        operador = null
        empezarNuevoNumero = false
        actualizarPantalla()
    }

    /** Devuelve null si la operación no es válida (división entre 0). */
    private fun calcular(a: Double, b: Double, op: String): Double? {
        val resultado = when (op) {
            "+" -> a + b
            "−" -> a - b
            "×" -> a * b
            "÷" -> if (b == 0.0) return null else a / b
            else -> return null
        }
        return if (resultado.isNaN() || resultado.isInfinite()) null else resultado
    }

    private fun mostrarError() {
        limpiar()
        pantalla.text = "Error"
        empezarNuevoNumero = true
    }

    /** Quita los ".0" de los enteros y redondea errores como 0.1 + 0.2 = 0.30000000000000004 */
    private fun formatear(valor: Double): String {
        if (abs(valor) >= 1e15) return String.format(Locale.US, "%.6e", valor)
        return BigDecimal.valueOf(valor)
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }

    private fun actualizarPantalla() {
        pantalla.text = entrada
        pantallaOperacion.text =
            if (operador != null) "${formatear(primerOperando!!)} $operador" else ""
    }
}