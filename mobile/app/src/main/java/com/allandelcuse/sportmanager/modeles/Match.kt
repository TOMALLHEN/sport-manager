package com.allandelcuse.sportmanager.modeles

import com.google.gson.JsonElement

data class Match(
    val id: Int,
    val dateMatch: String?,
    val equipeDomicile: JsonElement?,
    val equipeExterieure: JsonElement?,
    val scoreDomicile: Int?,
    val scoreExterieur: Int?,
)
