package com.allandelcuse.sportmanager.modeles

import com.google.gson.JsonElement

data class Joueur(
    val id: Int,
    val nomJoueur: String,
    val prenomJoueur: String,
    val age: Int,
    val vitesse: Int,
    val endurance: Int,
    val force: Int,
    val technique: Int,
    val blesse: Boolean = false,
    val matchAbsence: Int = 0,
    val equipe: JsonElement? = null,
    val poste: JsonElement? = null,
    val titulaire: Boolean? = null,
) {
    fun nom() = "$prenomJoueur $nomJoueur"

    fun sante(): String {
        if (blesse) return "Blessé · Absence (matchs) : $matchAbsence"
        return "Disponible"
    }
}
