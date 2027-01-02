package com.allandelcuse.sportmanager.api

import com.allandelcuse.sportmanager.modeles.Match
import com.allandelcuse.sportmanager.modeles.Resultat
import com.allandelcuse.sportmanager.modeles.identifiantRelation

// Les matchs référencent les clubs par leur adresse API. On lit la liste des clubs une seule fois.
suspend fun chargerHistorique(): List<Resultat> {
    val api = RetrofitClient.api
    val matchs = toutesLesPages(api::recupererMatchs)
    if (matchs.isEmpty()) return emptyList()
    val equipes = toutesLesPages(api::recupererEquipes).associateBy { it.id }
    val resultats = mutableListOf<Resultat>()
    val ordre = compareByDescending<Match> { it.dateMatch }.thenByDescending { it.id }
    for (match in matchs.sortedWith(ordre)) {
        val domicile = equipes[identifiantRelation(match.equipeDomicile)]
        val exterieur = equipes[identifiantRelation(match.equipeExterieure)]
        resultats.add(
            Resultat(
                match.dateMatch,
                domicile?.nomEquipe,
                exterieur?.nomEquipe,
                match.scoreDomicile,
                match.scoreExterieur,
            )
        )
    }
    return resultats
}
