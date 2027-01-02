package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.adapters.initialesEquipe
import com.allandelcuse.sportmanager.api.chargerHistorique
import com.allandelcuse.sportmanager.databinding.FragmentAccueilBinding
import com.allandelcuse.sportmanager.modeles.Resultat

class AccueilFragment : Ecran(R.layout.fragment_accueil) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentAccueilBinding.bind(view)

        vue.boutonEquipes.setOnClickListener {
            vuePrincipale.barreNavigation.selectedItemId = R.id.equipes
        }

        vue.boutonJoueurs.setOnClickListener {
            vuePrincipale.barreNavigation.selectedItemId = R.id.joueurs
        }

        vue.boutonMatchs.setOnClickListener {
            vuePrincipale.barreNavigation.selectedItemId = R.id.matchs
        }

        vue.boutonPostes.setOnClickListener { ouvrirEcran(PostesFragment()) }

        vue.boutonCreerMatch.setOnClickListener { ouvrirEcran(FormulaireMatchFragment()) }

        vue.boutonMultijoueur.setOnClickListener { ouvrirEcran(MatchsFragment(), suivi = true) }

        executerRequete {
            vue.texteEtatMatch.setText(R.string.chargement)
            // Le gestionnaire commun de Ecran affiche l'erreur et le bouton Réessayer.
            val dernier =
                try {
                    chargerHistorique().firstOrNull()
                } catch (erreur: Exception) {
                    vue.texteEtatMatch.setText(R.string.sm_absent)
                    throw erreur
                }

            if (dernier == null) {
                vue.texteEtatMatch.setText(R.string.aucun_match)
            } else {
                afficherMatch(vue, dernier)
            }
        }
    }

    private fun afficherMatch(vue: FragmentAccueilBinding, match: Resultat) {
        // Un score de zéro est valide. Seule une valeur absente masque le résultat.

        if (match.scoreDomicile == null || match.scoreExterieur == null) {
            vue.texteEtatMatch.setText(R.string.sm_absent)
            return
        }
        val domicile = match.equipeDomicile ?: "Domicile"
        val exterieur = match.equipeExterieure ?: "Extérieur"
        vue.texteSaisonClub.text = getString(R.string.sm_club, domicile.uppercase())
        vue.nomDomicile.text = domicile
        vue.nomExterieur.text = exterieur
        vue.blasonDomicile.text = initialesEquipe(domicile)
        vue.blasonExterieur.text = initialesEquipe(exterieur)
        vue.texteScore.text =
            getString(R.string.sm_score, match.scoreDomicile, match.scoreExterieur)
        vue.texteEtatMatch.isVisible = false
        vue.carteDernierMatch.isVisible = true
        vue.carteDernierMatch.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.dernier)
                .setMessage(match.afficher())
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }
}
