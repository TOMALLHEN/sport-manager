package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.databinding.FragmentFormulaireJoueurBinding
import com.allandelcuse.sportmanager.modeles.SaisieJoueur

class FormulaireJoueurFragment : Ecran(R.layout.fragment_formulaire_joueur) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentFormulaireJoueurBinding.bind(view)

        vue.boutonAnnuler.setOnClickListener { parentFragmentManager.popBackStack() }
        if (identifiantFiche != 0) vue.titreFormulaire.setText(R.string.sm_edit_joueur)

        if (identifiantFiche != 0 && savedInstanceState == null) {
            vue.boutonEnregistrerJoueur.isEnabled = false

            executerRequete {
                val fiche = api.recupererJoueur(identifiantFiche)
                vue.champNomJoueur.setText(fiche.nomJoueur)
                vue.champPrenomJoueur.setText(fiche.prenomJoueur)
                vue.champAge.setText(fiche.age.toString())
                vue.champVitesse.setText(fiche.vitesse.toString())
                vue.champEndurance.setText(fiche.endurance.toString())
                vue.champForce.setText(fiche.force.toString())
                vue.champTechnique.setText(fiche.technique.toString())
                vue.boutonEnregistrerJoueur.isEnabled = true
            }
        }

        vue.boutonEnregistrerJoueur.setOnClickListener { enregistrer(vue) }
    }

    private fun enregistrer(vue: FragmentFormulaireJoueurBinding) {
        val nom = vue.champNomJoueur.text.toString().trim()
        val prenom = vue.champPrenomJoueur.text.toString().trim()
        val age = vue.champAge.text.toString().trim().toIntOrNull()
        val vitesse = vue.champVitesse.text.toString().trim().toIntOrNull()
        val endurance = vue.champEndurance.text.toString().trim().toIntOrNull()
        val force = vue.champForce.text.toString().trim().toIntOrNull()
        val technique = vue.champTechnique.text.toString().trim().toIntOrNull()

        if (nom.isBlank() || prenom.isBlank()) {
            afficherMessage(getString(R.string.nom_prenom))
            return
        }

        if (age == null || age <= 0) {
            afficherMessage(getString(R.string.age_positif))
            return
        }
        if (
            vitesse == null ||
                endurance == null ||
                force == null ||
                technique == null ||
                vitesse !in 1..100 ||
                endurance !in 1..100 ||
                force !in 1..100 ||
                technique !in 1..100
        ) {
            afficherMessage(getString(R.string.bornes))
            return
        }
        val saisie = SaisieJoueur(nom, prenom, age, vitesse, endurance, force, technique)

        executerRequete(lecture = false) {
            if (identifiantFiche == 0) api.creerJoueur(saisie)
            else api.modifierJoueur(identifiantFiche, saisie)
            revenirAvecMessage(getString(R.string.enregistre))
        }
    }
}
