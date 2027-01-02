package com.allandelcuse.sportmanager.modeles

// Les formulaires n'envoient ni les relations ni les compteurs du serveur.
data class SaisieEquipe(val nomEquipe: String, val coach: String, val niveauGlobal: Int)

data class SaisieJoueur(
    val nomJoueur: String,
    val prenomJoueur: String,
    val age: Int,
    val vitesse: Int,
    val endurance: Int,
    val force: Int,
    val technique: Int,
)
