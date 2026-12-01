package com.example.aplicacionlista

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacionlista.datos.RepositorioSingleton
import com.example.aplicacionlista.modelo.Clase
import com.example.aplicacionlista.modelo.Personaje

/**
 * Formulario para añadir o editar un personaje.
 *
 *  - Si recibe el extra "posicion", carga ese personaje y al confirmar lo actualiza.
 *  - Si no lo recibe (posición -1), los campos empiezan vacíos y al confirmar
 *    se añade un personaje nuevo al repositorio.
 *
 * El nombre es obligatorio; si está vacío se marca el error y no se guarda.
 */
class EditarActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_POSICION = "posicion"
    }

    private val repo = RepositorioSingleton.instance.listaPersonajes
    private val clases = Clase.values()
    private var posicion = -1

    private lateinit var txtNombre: EditText
    private lateinit var txtOcupacion: EditText
    private lateinit var txtDescripcion: EditText
    private lateinit var spinnerBando: Spinner
    private lateinit var rating: RatingBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar)

        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtNombre = findViewById(R.id.txtNombre)
        txtOcupacion = findViewById(R.id.txtOcupacion)
        txtDescripcion = findViewById(R.id.txtDescripcion)
        spinnerBando = findViewById(R.id.spinnerBando)
        rating = findViewById(R.id.ratingEditar)

        spinnerBando.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            clases.map { it.name }
        )

        posicion = intent.getIntExtra(EXTRA_POSICION, -1)
        val titulo = findViewById<TextView>(R.id.lblTitulo)

        if (posicion in 0 until repo.longitud()) {
            titulo.text = "Editar personaje"
            cargarDatos(repo.buscar(posicion))
        } else {
            posicion = -1
            titulo.text = "Añadir personaje"
        }

        findViewById<Button>(R.id.Confirmar).setOnClickListener { guardar() }
        findViewById<Button>(R.id.Cancelar).setOnClickListener { finish() }
    }

    private fun cargarDatos(p: Personaje) {
        txtNombre.setText(p.nombre)
        txtOcupacion.setText(p.ocupacion)
        txtDescripcion.setText(p.descripcion)
        spinnerBando.setSelection(clases.indexOf(p.clase))
        rating.rating = p.opinion.toFloat()
    }

    private fun guardar() {
        val nombre = txtNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            txtNombre.error = "El nombre es obligatorio"
            txtNombre.requestFocus()
            return
        }

        val personaje = Personaje(
            nombre = nombre,
            ocupacion = txtOcupacion.text.toString().trim(),
            clase = clases[spinnerBando.selectedItemPosition],
            descripcion = txtDescripcion.text.toString().trim(),
            opinion = rating.rating.toInt()
        )

        if (posicion == -1) repo.nuevoPersonaje(personaje)
        else repo.actualizar(posicion, personaje)

        finish()   // vuelve a la lista, que se refresca en onResume
    }
}