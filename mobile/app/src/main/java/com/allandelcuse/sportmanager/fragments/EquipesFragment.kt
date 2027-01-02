package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.adapters.Ligne
import com.allandelcuse.sportmanager.adapters.LigneAdapter
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentEquipesBinding

class EquipesFragment : Ecran(R.layout.fragment_equipes) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentEquipesBinding.bind(view)

        vue.boutonAjouterEquipe.setOnClickListener { ouvrirEcran(FormulaireEquipeFragment()) }

        executerRequete {
            val equipes = toutesLesPages(api::recupererEquipes)
            val lignes = mutableListOf<Ligne>()
            for (equipe in equipes) {
                val detail = "Coach · ${equipe.coach}    /    ${equipe.nbMatchs} matchs"
                lignes.add(Ligne(equipe.id, equipe.nomEquipe, detail))
            }
            vue.texteAucunEquipe.text = getString(R.string.aucune_equipe)
            vue.texteAucunEquipe.isVisible = lignes.isEmpty()
            vue.listeEquipes.adapter =
                LigneAdapter(lignes) { ouvrirEcran(DetailEquipeFragment(), it) }
        }
    }
}
