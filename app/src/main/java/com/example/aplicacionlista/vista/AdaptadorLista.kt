package com.example.aplicacionlista.vista

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionlista.PersonajeActivity
import com.example.aplicacionlista.R
import com.example.aplicacionlista.datos.RepositorioSingleton
import com.google.android.material.card.MaterialCardView

/**
 *  Adaptador del RecyclerView de la lista de personajes.
 *
 *  - Rellena cada tarjeta con los datos del personaje.
 *  - Tocar una tarjeta abre PersonajeActivity con su detalle.
 *  - Mantener pulsada una tarjeta la selecciona (o la deselecciona si ya lo estaba);
 *    la seleccionada se marca con un borde azul y se avisa a la Activity
 *    mediante "alSeleccionar".
 */
class AdaptadorLista(
    private val contexto: Context,
    private val alSeleccionar: (Int) -> Unit
) : RecyclerView.Adapter<AdaptadorLista.CreadorItems>() {

    private val lista = RepositorioSingleton.instance.listaPersonajes
    private val inflador = LayoutInflater.from(contexto)

    var seleccionado = RecyclerView.NO_POSITION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CreadorItems {
        val vista = inflador.inflate(R.layout.tarjeta_personaje, parent, false)
        return CreadorItems(vista)
    }

    override fun onBindViewHolder(holder: CreadorItems, position: Int) {
        val personaje = lista.buscar(position)
        val v = holder.itemView

        v.findViewById<TextView>(R.id.tarjeta_nombre).text = personaje.nombre
        v.findViewById<TextView>(R.id.tarjeta_ocupacion).text = personaje.ocupacion
        v.findViewById<TextView>(R.id.tarjeta_descripcion).text =
            personaje.descripcion.ifEmpty { "Sin descripción" }
        v.findViewById<ImageView>(R.id.imageView).setImageResource(personaje.clase.imagen)

        // Borde azul si está seleccionada
        (v as? MaterialCardView)?.apply {
            val marcada = position == seleccionado
            strokeWidth = if (marcada) (3 * contexto.resources.displayMetrics.density).toInt() else 0
            strokeColor = ContextCompat.getColor(contexto, R.color.azul_500)
        }

        val base = v.findViewById<View>(R.id.base_tarjeta)

        base.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val intent = Intent(contexto, PersonajeActivity::class.java)
            intent.putExtra("numero personaje", pos)
            contexto.startActivity(intent)
        }

        base.setOnLongClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) cambiarSeleccion(pos)
            true
        }
    }

    override fun getItemCount(): Int = lista.longitud()

    private fun cambiarSeleccion(posicion: Int) {
        val anterior = seleccionado
        seleccionado = if (posicion == seleccionado) RecyclerView.NO_POSITION else posicion

        if (anterior != RecyclerView.NO_POSITION) notifyItemChanged(anterior)
        if (seleccionado != RecyclerView.NO_POSITION) notifyItemChanged(seleccionado)

        alSeleccionar(seleccionado)
    }

    class CreadorItems(itemView: View) : RecyclerView.ViewHolder(itemView)
}