package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.view.View
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.api.toutesLesPages
import com.allandelcuse.sportmanager.databinding.FragmentFormulaireMatchBinding
import com.allandelcuse.sportmanager.modeles.identifiantRelation

class FormulaireMatchFragment : Ecran(R.layout.fragment_formulaire_match) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vue = FragmentFormulaireMatchBinding.bind(view)

        vue.boutonAnnuler.setOnClickListener { parentFragmentManager.popBackStack() }
        vue.boutonSimulerMatch.isEnabled = false

        executerRequete {
            val equipes = toutesLesPages(api::recupererEquipes)
            val noms = equipes.map { it.nomEquipe }
            remplirListe(vue.choixEquipeDomicile, noms)
            remplirListe(vue.choixEquipeExterieure, noms)

            if (equipes.size < 2) {
                afficherMessage(getString(R.string.equipes_min))
                return@executerRequete
            }
            vue.choixEquipeExterieure.setSelection(1)
            vue.boutonSimulerMatch.isEnabled = true

            vue.boutonSimulerMatch.setOnClickListener {
                val domicile = equipes[vue.choixEquipeDomicile.selectedItemPosition]
                val exterieur = equipes[vue.choixEquipeExterieure.selectedItemPosition]
                if (domicile.id == exterieur.id)
                    afficherMessage(getString(R.string.equipes_distinctes))
                else simuler(domicile.id, exterieur.id)
            }
        }
    }

    private fun simuler(domicile: Int, exterieur: Int) {

        executerRequete(lecture = false) {
            // Les valeurs avant le POST sont indispensables pour mesurer les écarts.
            val joueurs = toutesLesPages(api::recupererJoueurs)
            val joueursAvantMatch =
                joueurs.filter {
                    val idEquipe = identifiantRelation(it.equipe)
                    // Symfony décrémente aussi les absences des autres équipes.
                    idEquipe == domicile || idEquipe == exterieur || it.blesse
                }
            val resultat = api.simulerMatch(domicile, exterieur).match
            val page = ResultatMatchFragment()
            page.joueursAvantMatch = joueursAvantMatch
            val parametres = Bundle()
            // Le score est gardé sous forme de données, sans découper un texte formaté.
            parametres.putString("date", resultat?.date)
            parametres.putString("domicile", resultat?.equipeDomicile)
            parametres.putString("exterieur", resultat?.equipeExterieure)
            parametres.putInt("butsDomicile", resultat?.scoreDomicile ?: -1)
            parametres.putInt("butsExterieur", resultat?.scoreExterieur ?: -1)
            page.arguments = parametres
            // Le retour depuis le score ne doit pas rouvrir le formulaire validé.
            parentFragmentManager.popBackStack()
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.conteneur_ecran, page)
                .addToBackStack(null)
                .commit()
        }
    }
}
