package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.adapters.Ligne
import com.allandelcuse.sportmanager.adapters.LigneAdapter
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentPostesBinding

class PostesFragment : Ecran(R.layout.fragment_postes) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentPostesBinding.bind(view)

        executerRequete {
            val lignes = mutableListOf<Ligne>()
            for (poste in toutesLesPages(api::recupererPostes)) {
                val detail = "${poste.descriptionPoste}\n\nMinimum requis\n${poste.exigences()}"
                lignes.add(Ligne(poste.id, poste.nomPoste, detail, R.drawable.ic_postes))
            }
            vue.texteAucunPoste.text = getString(R.string.aucun_poste)
            vue.texteAucunPoste.isVisible = lignes.isEmpty()
            vue.listePostes.adapter = LigneAdapter(lignes)
        }
    }
}
