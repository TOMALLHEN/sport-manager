package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.adapters.afficherResultat
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentResultatMatchBinding
import com.allandelcuse.sportmanager.modeles.Joueur
import com.allandelcuse.sportmanager.modeles.Resultat
import com.allandelcuse.sportmanager.modeles.comparerStatistiques

class ResultatMatchFragment : Ecran(R.layout.fragment_resultat_match) {
    var joueursAvantMatch: List<Joueur>? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentResultatMatchBinding.bind(view)

        // Le score reste visible même si le second GET échoue.
        val infos = requireArguments()
        val resultat =
            Resultat(
                infos.getString("date"),
                infos.getString("domicile"),
                infos.getString("exterieur"),
                infos.getInt("butsDomicile", -1).takeIf { it >= 0 },
                infos.getInt("butsExterieur", -1).takeIf { it >= 0 },
            )
        afficherResultat(vue.carteResultat, resultat)

        vue.boutonJoueurs.setOnClickListener {
            vuePrincipale.barreNavigation.selectedItemId = R.id.joueurs
        }

        vue.boutonMatchs.setOnClickListener {
            vuePrincipale.barreNavigation.selectedItemId = R.id.matchs
        }
        val bilan = savedInstanceState?.getString("bilan")

        if (bilan != null) {
            vue.texteProgression.text = bilan
            return
        }
        vue.texteProgression.text = getString(R.string.indisponible)
        val participants = joueursAvantMatch ?: return

        executerRequete {
            val joueursApresMatch = toutesLesPages(api::recupererJoueurs).associateBy { it.id }
            val lignes = mutableListOf<String>()
            for (joueur in participants) {
                val actuel = joueursApresMatch[joueur.id]
                if (actuel == null) {
                    lignes.add(joueur.nom() + " · Données indisponibles")
                    continue
                }
                val changement = comparerStatistiques(joueur, actuel)
                if (changement.isNotEmpty()) lignes.add(changement)
            }
            if (lignes.isEmpty()) vue.texteProgression.text = getString(R.string.stable)
            else vue.texteProgression.text = lignes.joinToString("\n\n")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val racine = view ?: return
        outState.putString(
            "bilan",
            FragmentResultatMatchBinding.bind(racine).texteProgression.text.toString(),
        )
    }
}
