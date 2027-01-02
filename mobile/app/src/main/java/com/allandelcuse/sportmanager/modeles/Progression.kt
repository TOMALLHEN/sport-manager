package com.allandelcuse.sportmanager.modeles

fun comparerStatistiques(avant: Joueur, apres: Joueur): String {
    val changements = mutableListOf<String>()
    fun ajouter(nom: String, difference: Int) {
        if (difference > 0) changements.add("$nom +$difference")
        if (difference < 0) changements.add("$nom $difference")
    }
    ajouter("Vitesse", apres.vitesse - avant.vitesse)
    ajouter("Endurance", apres.endurance - avant.endurance)
    ajouter("Force", apres.force - avant.force)
    ajouter("Technique", apres.technique - avant.technique)
    if (!avant.blesse && apres.blesse) changements.add("Nouvelle blessure")
    if (apres.blesse) changements.add(apres.sante())
    if (avant.blesse && !apres.blesse) changements.add("Retour de blessure")
    if (changements.isEmpty()) return ""
    return apres.nom() + "\n" + changements.joinToString("\n")
}
