package com.allandelcuse.sportmanager.modeles

data class Poste(
    val id: Int,
    val nomPoste: String,
    val descriptionPoste: String,
    val minVitesse: Int,
    val minEndurance: Int,
    val minForce: Int,
    val minTechnique: Int,
) {
    fun exigences() =
        "Vitesse $minVitesse · Endurance $minEndurance\nForce $minForce · Technique $minTechnique"
}
