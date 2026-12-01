package com.example.aplicacionlista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlista.datos.RepositorioSingleton
import com.example.aplicacionlista.vista.AdaptadorLista
import com.google.android.material.appbar.MaterialToolbar

/**
 * Pantalla de la lista de personajes.
 *
 * La barra de herramientas tiene tres acciones:
 *  - Añadir: abre EditarActivity vacía para crear un personaje.
 *  - Editar: abre EditarActivity con el personaje seleccionado.
 *  - Eliminar: pide confirmación y borra el personaje seleccionado.
 *
 * Un personaje se selecciona manteniéndolo pulsado; tocarlo abre su detalle.
 * Al volver de otra pantalla, la lista se refresca en onResume().
 */
class ListaActivity : AppCompatActivity() {

    private val repo = RepositorioSingleton.instance.listaPersonajes
    private lateinit var adaptador: AdaptadorLista
    private lateinit var toolbar: MaterialToolbar
    private lateinit var textoVacio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)

        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        toolbar = findViewById(R.id.toolbar)
        textoVacio = findViewById(R.id.textoVacio)

        adaptador = AdaptadorLista(this) { actualizarSubtitulo() }
        val recycler = findViewById<RecyclerView>(R.id.lista)
        recycler.adapter = adaptador
        recycler.layoutManager = LinearLayoutManager(this)

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_annadir -> { annadir(); true }
                R.id.action_editar -> { editar(); true }
                R.id.action_borrar -> { borrar(); true }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Al volver de EditarActivity o PersonajeActivity se refrescan los datos
        if (adaptador.seleccionado >= repo.longitud())
            adaptador.seleccionado = RecyclerView.NO_POSITION
        adaptador.notifyDataSetChanged()
        actualizarSubtitulo()
        actualizarMensajeVacio()
    }

    private fun annadir() {
        startActivity(Intent(this, EditarActivity::class.java))
    }

    private fun editar() {
        val posicion = adaptador.seleccionado
        if (posicion == RecyclerView.NO_POSITION) {
            aviso("Mantén pulsado un personaje para seleccionarlo")
            return
        }
        val intent = Intent(this, EditarActivity::class.java)
        intent.putExtra(EditarActivity.EXTRA_POSICION, posicion)
        startActivity(intent)
    }

    private fun borrar() {
        val posicion = adaptador.seleccionado
        if (posicion == RecyclerView.NO_POSITION) {
            aviso("Mantén pulsado un personaje para seleccionarlo")
            return
        }

        val nombre = repo.buscar(posicion).nombre
        AlertDialog.Builder(this)
            .setTitle("Eliminar personaje")
            .setMessage("¿Seguro que quieres eliminar a $nombre?")
            .setPositiveButton("Eliminar") { _, _ ->
                repo.borrar(posicion)
                adaptador.seleccionado = RecyclerView.NO_POSITION
                adaptador.notifyItemRemoved(posicion)
                actualizarSubtitulo()
                actualizarMensajeVacio()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun actualizarSubtitulo() {
        val pos = adaptador.seleccionado
        toolbar.subtitle =
            if (pos == RecyclerView.NO_POSITION) null
            else "Seleccionado: ${repo.buscar(pos).nombre}"
    }

    private fun actualizarMensajeVacio() {
        textoVacio.visibility = if (repo.longitud() == 0) View.VISIBLE else View.GONE
    }

    private fun aviso(texto: String) {
        Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()
    }
}