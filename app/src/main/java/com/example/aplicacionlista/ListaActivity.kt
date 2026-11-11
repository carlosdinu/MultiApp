package com.example.aplicacionlista

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.savedstate.SavedState
import com.example.aplicacionlista.datos.ListaPersonajes
import com.example.aplicacionlista.datos.RepositorioPersonajes
import com.example.aplicacionlista.vista.AdaptadorLista

class ListaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val recycler = findViewById<RecyclerView>(R.id.lista)
        val adaptador = AdaptadorLista(this)
        recycler.adapter = adaptador
        val layout = LinearLayoutManager(this)
        recycler.layoutManager = layout

        findViewById<Button>(R.id.annadirBtn).setOnClickListener {
            agregarMaterial()
        }

    }

    fun agregarMaterial() {
        val entrada = EditText(this)
        entrada.inputType = InputType.TYPE_CLASS_TEXT
        entrada.hint = "Introduce el nombre del nuevo material"
        AlertDialog.Builder(this)
            .setTitle("Añadir nuevo material")
            .setView(entrada)
            .setPositiveButton("Añadir") { dialog, whichButton ->
//                val valor = entrada.text.toString()
//                val intent = Intent(this, RepositorioPersonajes::class.java)
//                intent.putExtra("numero personaje", valor)
//                startActivity(intent)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun editarMaterial() {

    }
}