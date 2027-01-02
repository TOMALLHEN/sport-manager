package com.allandelcuse.sportmanager.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.databinding.ItemResultatBinding
import com.allandelcuse.sportmanager.modeles.Resultat

// Le même composant sert pour la fin de match et pour chaque ligne de l’historique.
fun afficherResultat(vue: ItemResultatBinding, resultat: Resultat) {
    val contexte = vue.root.context
    val domicile = resultat.equipeDomicile ?: contexte.getString(R.string.domicile)
    val exterieur = resultat.equipeExterieure ?: contexte.getString(R.string.exterieur)
    vue.nomDomicile.text = domicile
    vue.nomExterieur.text = exterieur
    vue.blasonDomicile.text = initialesEquipe(domicile)
    vue.blasonExterieur.text = initialesEquipe(exterieur)
    val date = resultat.date.orEmpty().take(10)
    if (date.isBlank()) vue.texteDateMatch.setText(R.string.resultat)
    else vue.texteDateMatch.text = date.split("-").reversed().joinToString("/")

    val butsDomicile = resultat.scoreDomicile
    val butsExterieur = resultat.scoreExterieur
    if (butsDomicile == null || butsExterieur == null) {
        vue.texteScore.text = "–"
        vue.texteIssue.setText(R.string.sm_absent)
        return
    }
    vue.texteScore.text = contexte.getString(R.string.sm_score, butsDomicile, butsExterieur)
    if (butsDomicile == butsExterieur) {
        vue.texteIssue.setText(R.string.sm_issue_nul)
    } else {
        val vainqueur = if (butsDomicile > butsExterieur) domicile else exterieur
        vue.texteIssue.text = contexte.getString(R.string.sm_issue, vainqueur)
    }
}

fun initialesEquipe(nom: String): String {
    val mots = nom.trim().split(Regex("\\s+"))
    if (mots.size == 1) return nom.trim().take(2).uppercase()
    return (mots.first().take(1) + mots.last().take(1)).uppercase()
}

class ResultatAdapter(private val matchs: List<Resultat>) :
    RecyclerView.Adapter<ResultatAdapter.Support>() {
    class Support(val vue: ItemResultatBinding) : RecyclerView.ViewHolder(vue.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Support {
        val modele = LayoutInflater.from(parent.context)
        return Support(ItemResultatBinding.inflate(modele, parent, false))
    }

    override fun getItemCount() = matchs.size

    override fun onBindViewHolder(holder: Support, position: Int) {
        afficherResultat(holder.vue, matchs[position])
    }
}
