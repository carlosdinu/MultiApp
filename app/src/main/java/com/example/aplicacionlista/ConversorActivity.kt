package com.example.aplicacionlista

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

/**
 * Conversor de divisas entre euro, dólar estadounidense, libra esterlina y dólar australiano.
 *
 * Funcionamiento:
 *  - El usuario escribe una cantidad y elige su divisa en el desplegable.
 *  - La cantidad se pasa primero a euros y desde ahí a cada una de las divisas,
 *    usando la tabla "tasas" (unidades de cada divisa que equivalen a 1 euro).
 *  - Se muestran los cuatro resultados a la vez.
 *
 * Acepta tanto coma como punto decimal y avisa si la cantidad no es válida.
 */
class ConversorActivity : AppCompatActivity() {

    // Unidades de cada divisa por 1 euro (valores de ejemplo: actualízalos)
    private val tasas = linkedMapOf(
        "EUR" to 1.0,
        "USD" to 1.12,
        "GBP" to 0.83,
        "AUD" to 1.59
    )

    private lateinit var entrada: EditText
    private lateinit var spinnerOrigen: Spinner
    private lateinit var resultados: Map<String, TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_conversor)

        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        entrada = findViewById(R.id.entradaCantidad)
        spinnerOrigen = findViewById(R.id.spinnerOrigen)
        resultados = mapOf(
            "EUR" to findViewById(R.id.resultadoEUR),
            "USD" to findViewById(R.id.resultadoUSD),
            "GBP" to findViewById(R.id.resultadoGBP),
            "AUD" to findViewById(R.id.resultadoAUD)
        )

        // Desplegable con las divisas disponibles
        val adaptador = ArrayAdapter(this, android.R.layout.simple_spinner_item, tasas.keys.toList())
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerOrigen.adapter = adaptador

        // Si se cambia la divisa de origen con una cantidad ya escrita, se recalcula
        spinnerOrigen.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                if (entrada.text.isNotEmpty()) convertir()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnConvertir).setOnClickListener { convertir() }
    }

    private fun convertir() {
        // Admite coma o punto como separador decimal
        val cantidad = entrada.text.toString().replace(',', '.').toDoubleOrNull()

        if (cantidad == null || cantidad < 0) {
            entrada.error = "Introduce una cantidad válida"
            resultados.values.forEach { it.text = "—" }
            return
        }

        val origen = spinnerOrigen.selectedItem as String
        val enEuros = cantidad / tasas.getValue(origen)

        for ((divisa, texto) in resultados) {
            val valor = enEuros * tasas.getValue(divisa)
            texto.text = String.format(Locale("es", "ES"), "%,.2f", valor)
        }

        ocultarTeclado()
    }

    private fun ocultarTeclado() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(entrada.windowToken, 0)
    }
}