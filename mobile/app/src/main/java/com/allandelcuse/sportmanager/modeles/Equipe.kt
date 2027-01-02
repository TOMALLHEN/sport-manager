package com.allandelcuse.sportmanager.modeles

data class Equipe(
    val id: Int,
    val nomEquipe: String,
    val coach: String,
    val niveauGlobal: Int?,
    val nbMatchs: Int,
    val nbVictoires: Int,
    val nbDefaites: Int,
)
