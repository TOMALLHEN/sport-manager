package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.core.view.isVisible
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentDetailJoueurBinding
import com.allandelcuse.sportmanager.modeles.Equipe
import com.allandelcuse.sportmanager.modeles.Joueur
import com.allandelcuse.sportmanager.modeles.Poste
import com.allandelcuse.sportmanager.modeles.identifiantRelation

class DetailJoueurFragment : Ecran(R.layout.fragment_detail_joueur) {

    // Seules les valeurs confirmées par le serveur servent de référence.
    private var idEquipeActuelle: Int? = null
    private var idPosteActuel: Int? = null
    private var choixEquipes: List<Equipe?> = emptyList()
    private var choixPostes: List<Poste?> = emptyList()
    private var partenaires: List<Joueur> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentDetailJoueurBinding.bind(view)

        vue.boutonModifierJoueur.setOnClickListener {
            ouvrirEcran(FormulaireJoueurFragment(), identifiantFiche)
        }

        vue.boutonSupprimerJoueur.setOnClickListener {
            confirmerSuppression {
                executerRequete(lecture = false) {
                    api.supprimerJoueur(identifiantFiche)
                    revenirAvecMessage(getString(R.string.joueur_supprime))
                }
            }
        }

        executerRequete { chargerFiche(vue) }
    }

    private suspend fun chargerFiche(vue: FragmentDetailJoueurBinding) {
        val joueur = api.recupererJoueur(identifiantFiche)
        val equipes = toutesLesPages(api::recupererEquipes)
        val postes = toutesLesPages(api::recupererPostes)
        val joueurs = toutesLesPages(api::recupererJoueurs)
        idEquipeActuelle = identifiantRelation(joueur.equipe)
        idPosteActuel = identifiantRelation(joueur.poste)
        choixEquipes = equipes
        choixPostes = postes
        partenaires =
            joueurs.filter { it.id != identifiantFiche && identifiantRelation(it.poste) != null }

        afficherProfil(vue, joueur)
        configurerAffectations(vue, joueur)
        preparerEchange(vue)
    }

    private fun afficherProfil(vue: FragmentDetailJoueurBinding, joueur: Joueur) {
        val equipe = choixEquipes.find { it?.id == idEquipeActuelle }
        val poste = choixPostes.find { it?.id == idPosteActuel }
        vue.texteNomJoueur.text = joueur.nom()
        vue.texteInfosJoueur.text =
            getString(
                R.string.infos_joueur,
                joueur.age,
                joueur.sante(),
                equipe?.nomEquipe ?: getString(R.string.sans_equipe),
                poste?.nomPoste ?: getString(R.string.sans_poste),
            )
        val couleur = if (joueur.blesse) R.color.erreur else R.color.texte_principal
        vue.texteInfosJoueur.setTextColor(requireContext().getColor(couleur))

        vue.texteVitesse.text = getString(R.string.sm_points, joueur.vitesse)
        vue.jaugeVitesse.progress = joueur.vitesse

        vue.texteEndurance.text = getString(R.string.sm_points, joueur.endurance)
        vue.jaugeEndurance.progress = joueur.endurance

        vue.texteForce.text = getString(R.string.sm_points, joueur.force)
        vue.jaugeForce.progress = joueur.force

        vue.texteTechnique.text = getString(R.string.sm_points, joueur.technique)
        vue.jaugeTechnique.progress = joueur.technique
    }

    private fun configurerAffectations(vue: FragmentDetailJoueurBinding, joueur: Joueur) {
        remplirChoixAffectations(vue)

        val selection =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    item: View?,
                    position: Int,
                    id: Long,
                ) {
                    actualiserBoutons(vue)
                }

                override fun onNothingSelected(parent: AdapterView<*>) = Unit
            }
        vue.choixEquipe.onItemSelectedListener = selection
        vue.choixPoste.onItemSelectedListener = selection
        actualiserBoutons(vue)

        vue.boutonSauvegarderAffectations.setOnClickListener {
            val equipe = choixEquipes.getOrNull(vue.choixEquipe.selectedItemPosition)
            val poste = choixPostes.getOrNull(vue.choixPoste.selectedItemPosition)

            executerRequete(lecture = false) {
                verrouillerFormulaire(vue, true)
                try {
                    enregistrerAffectations(equipe, poste)
                    remplirChoixAffectations(vue)
                    afficherEtat(vue, R.string.sm_enregistre)
                } finally {
                    if (view != null) {
                        verrouillerFormulaire(vue, false)
                        afficherProfil(vue, joueur)
                        actualiserBoutons(vue)
                    }
                }
            }
        }
    }

    private fun remplirChoixAffectations(vue: FragmentDetailJoueurBinding) {
        // Si un joueur est sans club ou poste, ne pas sélectionner le premier choix à sa place.
        choixEquipes = choixEquipes.filterNotNull()
        choixPostes = choixPostes.filterNotNull()
        if (choixEquipes.none { it?.id == idEquipeActuelle })
            choixEquipes = listOf(null) + choixEquipes
        if (choixPostes.none { it?.id == idPosteActuel }) choixPostes = listOf(null) + choixPostes

        remplirListe(
            vue.choixEquipe,
            choixEquipes.map { it?.nomEquipe ?: getString(R.string.sans_equipe) },
        )
        remplirListe(
            vue.choixPoste,
            choixPostes.map { it?.nomPoste ?: getString(R.string.sans_poste) },
        )
        vue.choixEquipe.setSelection(
            choixEquipes.indexOfFirst { it?.id == idEquipeActuelle }.coerceAtLeast(0)
        )
        vue.choixPoste.setSelection(
            choixPostes.indexOfFirst { it?.id == idPosteActuel }.coerceAtLeast(0)
        )

        remplirListe(vue.choixPartenaire, partenaires.map { it.nom() })
    }

    private fun actualiserBoutons(vue: FragmentDetailJoueurBinding) {
        val equipe = choixEquipes.getOrNull(vue.choixEquipe.selectedItemPosition)
        val poste = choixPostes.getOrNull(vue.choixPoste.selectedItemPosition)
        val modificationEnAttente =
            (equipe != null && equipe.id != idEquipeActuelle) ||
                (poste != null && poste.id != idPosteActuel)
        vue.boutonSauvegarderAffectations.isEnabled = modificationEnAttente
        vue.boutonSauvegarderAffectations.alpha = if (modificationEnAttente) 1f else 0.55f
        vue.boutonEchangerPostes.isEnabled =
            !modificationEnAttente && partenaires.isNotEmpty() && idPosteActuel != null
        vue.boutonEchangerPostes.alpha = if (vue.boutonEchangerPostes.isEnabled) 1f else 0.55f
        vue.texteMinimumPoste.text =
            if (poste == null) "" else getString(R.string.minimum_poste, poste.exigences())
        if (modificationEnAttente) vue.texteEtatSauvegarde.isVisible = false
    }

    private suspend fun enregistrerAffectations(equipe: Equipe?, poste: Poste?) {
        // Vérifier le poste en premier pour éviter un transfert si les compétences sont
        // insuffisantes.
        var posteEnregistre = false
        if (poste != null && poste.id != idPosteActuel) {
            api.affecterPoste(identifiantFiche, poste.id)
            idPosteActuel = poste.id
            posteEnregistre = true
        }

        if (equipe == null || equipe.id == idEquipeActuelle) return

        // Chaque PATCH est indépendant. Le poste peut déjà être enregistré si le transfert échoue.
        try {
            api.affecterEquipe(identifiantFiche, equipe.id)
            idEquipeActuelle = equipe.id
        } catch (annulation: kotlinx.coroutines.CancellationException) {
            throw annulation
        } catch (erreur: Exception) {
            if (posteEnregistre && view != null) afficherMessage(getString(R.string.sm_partiel))
            throw erreur
        }
    }

    private fun preparerEchange(vue: FragmentDetailJoueurBinding) {
        // L'échange modifie deux joueurs. Il reste séparé des affectations individuelles.

        vue.boutonEchangerPostes.setOnClickListener {
            val partenaire =
                partenaires.getOrNull(vue.choixPartenaire.selectedItemPosition)
                    ?: return@setOnClickListener

            executerRequete(lecture = false) {
                vue.texteEtatSauvegarde.isVisible = false
                verrouillerFormulaire(vue, true)
                try {
                    api.echangerPostes(identifiantFiche, partenaire.id)
                    vue.boutonEchangerPostes.isEnabled = false
                    chargerFiche(vue)
                    afficherEtat(vue, R.string.sm_echange_ok)
                } finally {
                    if (view != null) verrouillerFormulaire(vue, false)
                }
            }
        }
    }

    private fun verrouillerFormulaire(vue: FragmentDetailJoueurBinding, actif: Boolean) {
        vue.choixEquipe.isEnabled = !actif
        vue.choixPoste.isEnabled = !actif
        vue.choixPartenaire.isEnabled = !actif
        vue.boutonModifierJoueur.isEnabled = !actif
        vue.boutonSupprimerJoueur.isEnabled = !actif
    }

    private fun afficherEtat(vue: FragmentDetailJoueurBinding, texte: Int) {
        vue.texteEtatSauvegarde.setText(texte)
        vue.texteEtatSauvegarde.isVisible = true
    }
}
