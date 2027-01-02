package com.allandelcuse.sportmanager.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.databinding.ItemLigneBinding

data class Ligne(
    val id: Int,
    val titre: String,
    val detail: String,
    val icone: Int = R.drawable.ic_equipes,
    val blesse: Boolean = false,
)

class LigneAdapter(private val lignes: List<Ligne>, private val clic: ((Int) -> Unit)? = null) :
    RecyclerView.Adapter<LigneAdapter.Support>() {
    class Support(val vue: ItemLigneBinding) : RecyclerView.ViewHolder(vue.root)

    override fun getItemCount() = lignes.size

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): Support {
        val modele = LayoutInflater.from(parent.context)
        return Support(ItemLigneBinding.inflate(modele, parent, false))
    }

    // Android réutilise la même carte en défilant. On remplit donc ses deux textes.
    override fun onBindViewHolder(holder: Support, position: Int) {
        val ligne = lignes[position]
        val vue = holder.vue
        vue.texteTitre.text = ligne.titre
        vue.texteDetail.text = ligne.detail
        vue.imageIcone.setImageResource(ligne.icone)
        vue.texteFleche.isVisible = clic != null
        // Une carte recyclée doit aussi retrouver sa couleur normale après un joueur blessé.
        val couleur = if (ligne.blesse) R.color.erreur else R.color.texte_secondaire
        vue.texteDetail.setTextColor(vue.root.context.getColor(couleur))
        if (clic != null) vue.root.setOnClickListener { clic.invoke(ligne.id) }
    }
}
