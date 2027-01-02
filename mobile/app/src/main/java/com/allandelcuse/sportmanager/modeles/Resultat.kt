package com.allandelcuse.sportmanager.modeles

data class Simulation(val match: Resultat?)

data class Resultat(
    val date: String?,
    val equipeDomicile: String?,
    val equipeExterieure: String?,
    val scoreDomicile: Int?,
    val scoreExterieur: Int?,
) {
    fun afficher(): String {
        val domicile = equipeDomicile ?: "Domicile"
        val exterieur = equipeExterieure ?: "Extérieur"
        if (scoreDomicile == null || scoreExterieur == null) return "Score indisponible"
        var issue = "Match nul"
        if (scoreDomicile > scoreExterieur) issue = "Victoire de $domicile"
        if (scoreExterieur > scoreDomicile) issue = "Victoire de $exterieur"
        return "${date?.take(10).orEmpty()}\n$domicile\n$scoreDomicile   –   $scoreExterieur\n$exterieur\n$issue"
    }
}
