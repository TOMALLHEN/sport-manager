package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.adapters.Ligne
import com.allandelcuse.sportmanager.adapters.LigneAdapter
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentJoueursBinding
import com.allandelcuse.sportmanager.modeles.identifiantRelation

class JoueursFragment : Ecran(R.layout.fragment_joueurs) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentJoueursBinding.bind(view)

        vue.boutonAjouterJoueur.setOnClickListener { ouvrirEcran(FormulaireJoueurFragment()) }

        executerRequete {
            val joueurs = toutesLesPages(api::recupererJoueurs)
            val equipes = toutesLesPages(api::recupererEquipes).associateBy { it.id }
            val postes = toutesLesPages(api::recupererPostes).associateBy { it.id }

            if (identifiantFiche != 0) {
                vue.titreJoueurs.text =
                    equipes[identifiantFiche]?.nomEquipe ?: getString(R.string.joueurs)
                vue.boutonAjouterJoueur.isVisible = false
            }
            val lignes = mutableListOf<Ligne>()
            for (joueur in joueurs) {
                if (identifiantFiche != 0 && identifiantRelation(joueur.equipe) != identifiantFiche)
                    continue
                val equipe =
                    equipes[identifiantRelation(joueur.equipe)]?.nomEquipe
                        ?: getString(R.string.sans_equipe)
                val poste =
                    postes[identifiantRelation(joueur.poste)]?.nomPoste
                        ?: getString(R.string.sans_poste)
                lignes.add(
                    Ligne(
                        joueur.id,
                        joueur.nom(),
                        "$poste · $equipe\n${joueur.sante()}",
                        R.drawable.ic_maillot,
                        joueur.blesse,
                    )
                )
            }
            afficher(vue, lignes)
            vue.champRechercheJoueur.doAfterTextChanged { afficher(vue, lignes) }
        }
    }

    private fun afficher(vue: FragmentJoueursBinding, lignes: List<Ligne>) {
        val recherche = vue.champRechercheJoueur.text.toString().trim()
        val resultat = lignes.filter { it.titre.contains(recherche, ignoreCase = true) }
        vue.texteAucunJoueur.text = getString(R.string.aucun_joueur)
        vue.texteAucunJoueur.isVisible = resultat.isEmpty()
        vue.listeJoueurs.adapter =
            LigneAdapter(resultat) { ouvrirEcran(DetailJoueurFragment(), it) }
    }
}
