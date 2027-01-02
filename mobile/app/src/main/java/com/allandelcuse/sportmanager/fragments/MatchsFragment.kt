package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.adapters.ResultatAdapter
import com.allandelcuse.sportmanager.api.chargerHistorique
import com.allandelcuse.sportmanager.databinding.FragmentMatchsBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MatchsFragment : Ecran(R.layout.fragment_matchs) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentMatchsBinding.bind(view)

        vue.boutonCreerMatch.setOnClickListener { ouvrirEcran(FormulaireMatchFragment()) }
        val suiviActif = arguments?.getBoolean("suivi") == true
        if (suiviActif) vue.titreMatchs.setText(R.string.sm_multi)
        vue.texteSuivi.isVisible = suiviActif
        // Seul le suivi partagé interroge périodiquement le serveur visible.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                charger(vue)
                while (vue.texteSuivi.isVisible) {
                    delay(20_000)
                    charger(vue)
                }
            }
        }
    }

    private fun charger(vue: FragmentMatchsBinding) {

        executerRequete {
            val resultats = chargerHistorique()
            vue.texteAucunMatch.text = getString(R.string.aucun_match)
            vue.texteAucunMatch.isVisible = resultats.isEmpty()
            val position = vue.listeMatchs.layoutManager?.onSaveInstanceState()
            vue.listeMatchs.adapter = ResultatAdapter(resultats)
            // Garder la position de lecture pendant le suivi automatique.
            if (position != null) vue.listeMatchs.layoutManager?.onRestoreInstanceState(position)
        }
    }
}
