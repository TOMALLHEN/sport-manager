package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.databinding.FragmentFormulaireEquipeBinding
import com.allandelcuse.sportmanager.modeles.SaisieEquipe

class FormulaireEquipeFragment : Ecran(R.layout.fragment_formulaire_equipe) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentFormulaireEquipeBinding.bind(view)

        vue.boutonAnnuler.setOnClickListener { parentFragmentManager.popBackStack() }
        if (identifiantFiche != 0) vue.titreFormulaire.setText(R.string.sm_edit_equipe)

        if (identifiantFiche != 0 && savedInstanceState == null) {
            vue.boutonEnregistrerEquipe.isEnabled = false

            executerRequete {
                val fiche = api.recupererEquipe(identifiantFiche)
                vue.champNomEquipe.setText(fiche.nomEquipe)
                vue.champCoach.setText(fiche.coach)
                vue.champNiveauGlobal.setText(fiche.niveauGlobal?.toString().orEmpty())
                vue.boutonEnregistrerEquipe.isEnabled = true
            }
        }

        vue.boutonEnregistrerEquipe.setOnClickListener { enregistrer(vue) }
    }

    private fun enregistrer(vue: FragmentFormulaireEquipeBinding) {
        val nomEquipe = vue.champNomEquipe.text.toString().trim()
        val coach = vue.champCoach.text.toString().trim()
        val niveau = vue.champNiveauGlobal.text.toString().trim().toIntOrNull()

        if (nomEquipe.isBlank() || coach.isBlank()) {
            afficherMessage(getString(R.string.nom_coach))
            return
        }

        if (niveau == null || niveau <= 0) {
            afficherMessage(getString(R.string.niveau_positif))
            return
        }
        val saisie = SaisieEquipe(nomEquipe, coach, niveau)

        executerRequete(lecture = false) {
            if (identifiantFiche == 0) api.creerEquipe(saisie)
            else api.modifierEquipe(identifiantFiche, saisie)
            revenirAvecMessage(getString(R.string.enregistre))
        }
    }
}
