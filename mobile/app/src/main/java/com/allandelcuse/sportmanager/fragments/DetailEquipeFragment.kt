package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentDetailEquipeBinding
import com.allandelcuse.sportmanager.databinding.ItemMaillotBinding
import com.allandelcuse.sportmanager.modeles.Composition
import com.allandelcuse.sportmanager.modeles.Joueur
import com.allandelcuse.sportmanager.modeles.Poste
import com.allandelcuse.sportmanager.modeles.identifiantRelation

class DetailEquipeFragment : Ecran(R.layout.fragment_detail_equipe) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentDetailEquipeBinding.bind(view)

        vue.boutonVoirEffectif.setOnClickListener {
            ouvrirEcran(JoueursFragment(), identifiantFiche)
        }

        vue.boutonModifierEquipe.setOnClickListener {
            ouvrirEcran(FormulaireEquipeFragment(), identifiantFiche)
        }

        vue.boutonSupprimerEquipe.setOnClickListener {
            confirmerSuppression {
                executerRequete(lecture = false) {
                    api.supprimerEquipe(identifiantFiche)
                    revenirAvecMessage(getString(R.string.equipe_supprimee))
                }
            }
        }

        executerRequete {
            val equipe = api.recupererEquipe(identifiantFiche)
            vue.texteNomEquipe.text = equipe.nomEquipe
            vue.texteInfosEquipe.text =
                getString(
                    R.string.infos_equipe,
                    equipe.coach,
                    equipe.niveauGlobal?.toString() ?: "—",
                    equipe.nbMatchs,
                    equipe.nbVictoires,
                    equipe.nbDefaites,
                )
            val joueurs =
                toutesLesPages(api::recupererJoueurs).filter {
                    identifiantRelation(it.equipe) == identifiantFiche
                }
            val postes = toutesLesPages(api::recupererPostes).associateBy { it.id }
            afficherComposition(vue, joueurs, postes)
        }
    }

    private fun afficherComposition(
        vue: FragmentDetailEquipeBinding,
        joueurs: List<Joueur>,
        postes: Map<Int, Poste>,
    ) {
        // Une nouvelle tentative ne doit pas ajouter les mêmes maillots deux fois.
        for (zone in
            listOf(
                vue.zoneGardiens,
                vue.zoneDefenseurs,
                vue.zoneMilieux,
                vue.zoneAttaquants,
                vue.zoneHorsTerrain,
                vue.zoneRemplacants,
            )) {
            zone.removeAllViews()
        }
        // Un serveur sans le champ titulaire ne permet pas de distinguer terrain et banc.

        if (joueurs.any { it.titulaire == null }) {
            vue.texteBlocages.setText(R.string.banc_api_absente)
            vue.texteBlocages.isVisible = true
            vue.boutonChoisirTitulaires.isEnabled = false
            vue.terrainEquipe.isVisible = false
            return
        }
        val titulaires = joueurs.filter { it.titulaire == true }
        val banc = joueurs.filter { it.titulaire == false }
        afficherMaillots(vue.zoneRemplacants, banc)
        vue.texteTitreBanc.isVisible = banc.isNotEmpty()
        vue.boutonChoisirTitulaires.isEnabled = joueurs.isNotEmpty()

        vue.boutonChoisirTitulaires.setOnClickListener { choisirTitulaires(vue, joueurs, postes) }

        val motifsBlocage = mutableListOf<String>()
        if (titulaires.isEmpty() && joueurs.isNotEmpty())
            motifsBlocage.add(getString(R.string.banc_manque))
        for (joueur in titulaires) {
            if (joueur.blesse) motifsBlocage.add(joueur.nom() + " · " + joueur.sante())
            else if (identifiantRelation(joueur.poste) == null) {
                motifsBlocage.add(joueur.nom() + " · " + getString(R.string.sans_poste))
            }
        }
        vue.texteBlocages.isVisible = motifsBlocage.isNotEmpty()
        vue.texteBlocages.text = getString(R.string.sm_blocages, motifsBlocage.joinToString("\n"))
        placerTitulaires(vue, titulaires, postes)

        if (joueurs.isEmpty()) {
            vue.texteHorsTerrain.isVisible = true
            vue.texteHorsTerrain.setText(R.string.effectif_vide)
        }
    }

    private fun placerTitulaires(
        vue: FragmentDetailEquipeBinding,
        titulaires: List<Joueur>,
        postes: Map<Int, Poste>,
    ) {
        // Ces noms servent seulement au placement. Les postes proposés viennent de Symfony.
        val defense = mutableListOf<Joueur>()
        val lateraux = mutableListOf<Joueur>()
        val joueursHorsTerrain = mutableListOf<Joueur>()
        val zones =
            titulaires.groupBy { postes[identifiantRelation(it.poste)]?.nomPoste?.lowercase() }
        for ((poste, groupe) in zones) {
            when (poste) {
                "gardien" -> afficherMaillots(vue.zoneGardiens, groupe)
                "milieu de terrain" -> afficherMaillots(vue.zoneMilieux, groupe)
                "attaquant" -> afficherMaillots(vue.zoneAttaquants, groupe)
                "défenseur central" -> defense.addAll(groupe)
                "latéral" -> lateraux.addAll(groupe)
                else -> joueursHorsTerrain.addAll(groupe)
            }
        }
        for ((index, lateral) in lateraux.withIndex()) {
            if (index % 2 == 0) defense.add(0, lateral) else defense.add(lateral)
        }
        afficherMaillots(vue.zoneDefenseurs, defense)
        afficherMaillots(vue.zoneHorsTerrain, joueursHorsTerrain)
        vue.terrainEquipe.isVisible = titulaires.size > joueursHorsTerrain.size
        vue.texteHorsTerrain.isVisible = joueursHorsTerrain.isNotEmpty()
        vue.texteHorsTerrain.setText(R.string.banc_hors)
    }

    private fun choisirTitulaires(
        vue: FragmentDetailEquipeBinding,
        joueurs: List<Joueur>,
        postes: Map<Int, Poste>,
    ) {
        // Les blessés et les joueurs sans poste restent au club, sur le banc.
        val joueursDisponibles =
            joueurs.filter { !it.blesse && identifiantRelation(it.poste) != null }

        if (joueursDisponibles.isEmpty()) {
            afficherMessage(getString(R.string.banc_vide))
            return
        }
        val noms =
            joueursDisponibles.map { joueur ->
                val poste =
                    postes[identifiantRelation(joueur.poste)]?.nomPoste ?: getString(R.string.poste)
                "${joueur.nom()} · $poste"
            }
        val casesCochees =
            BooleanArray(joueursDisponibles.size) { joueursDisponibles[it].titulaire == true }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.banc_selection)
            .setMultiChoiceItems(noms.toTypedArray(), casesCochees) { _, position, choix ->
                casesCochees[position] = choix
            }
            .setNegativeButton(R.string.sm_annuler, null)
            .setPositiveButton(R.string.enregistrer) { _, _ ->
                val identifiantsTitulaires = mutableListOf<Int>()
                for (index in joueursDisponibles.indices) {
                    if (casesCochees[index])
                        identifiantsTitulaires.add(joueursDisponibles[index].id)
                }
                if (identifiantsTitulaires.isEmpty()) {
                    afficherMessage(getString(R.string.banc_min))
                } else {
                    sauvegarderComposition(vue, joueurs, postes, identifiantsTitulaires)
                }
            }
            .show()
    }

    private fun sauvegarderComposition(
        vue: FragmentDetailEquipeBinding,
        joueurs: List<Joueur>,
        postes: Map<Int, Poste>,
        identifiantsTitulaires: List<Int>,
    ) {

        executerRequete(lecture = false) {
            // Le serveur renvoie les identifiants acceptés. On ne confirme pas une sélection
            // différente.
            val reponse =
                api.enregistrerComposition(identifiantFiche, Composition(identifiantsTitulaires))

            if (reponse.titulaires.toSet() != identifiantsTitulaires.toSet()) {
                afficherMessage(getString(R.string.composition_non_confirmee))
                return@executerRequete
            }
            val effectif = joueurs.map { it.copy(titulaire = it.id in reponse.titulaires) }
            afficherComposition(vue, effectif, postes)
            afficherMessage(getString(R.string.banc_ok))
        }
    }

    private fun afficherMaillots(zone: LinearLayout, joueurs: List<Joueur>) {
        // Au-delà de quatre maillots on ajoute une rangée, sans superposition.
        for (groupe in joueurs.chunked(4)) {
            val rangee = LinearLayout(requireContext())
            zone.addView(rangee, -1, -2)
            for (joueur in groupe) {
                val vue = ItemMaillotBinding.inflate(layoutInflater, rangee, false)
                vue.texteNom.text = joueur.nomJoueur
                vue.root.contentDescription = joueur.nom() + " · " + joueur.sante()
                if (joueur.blesse) {
                    vue.imageMaillot.setColorFilter(requireContext().getColor(R.color.erreur))
                    vue.texteNom.text = getString(R.string.blesse, joueur.nomJoueur)
                }
                vue.root.setOnClickListener { ouvrirEcran(DetailJoueurFragment(), joueur.id) }
                rangee.addView(vue.root, LinearLayout.LayoutParams(0, -2, 1f))
            }
        }
    }
}
