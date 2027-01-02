package com.allandelcuse.sportmanager.modeles

import com.google.gson.JsonElement

// API Platform peut envoyer une adresse IRI ou directement l'objet lié.
fun identifiantRelation(relation: JsonElement?): Int? {
    if (relation == null || relation.isJsonNull) return null
    if (relation.isJsonObject) {
        val objet = relation.asJsonObject
        return identifiantRelation(objet.get("id") ?: objet.get("@id"))
    }
    if (!relation.isJsonPrimitive) return null
    return relation.asString.substringAfterLast('/').toIntOrNull()
}
