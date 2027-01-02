package com.allandelcuse.sportmanager

import com.allandelcuse.sportmanager.modeles.Joueur
import com.allandelcuse.sportmanager.modeles.Resultat
import com.allandelcuse.sportmanager.modeles.comparerStatistiques
import com.allandelcuse.sportmanager.modeles.identifiantRelation
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTest {
    private val avant = Joueur(5, "Martin", "Léo", 20, 70, 60, 80, 90)

    @Test
    fun variationsReelles() {
        val apres = avant.copy(vitesse = 72, force = 79)
        assertEquals("Léo Martin\nVitesse +2\nForce -1", comparerStatistiques(avant, apres))
    }

    @Test
    fun aucunChangement() {
        assertEquals("", comparerStatistiques(avant, avant))
    }

    @Test
    fun blessurePuisRetour() {
        val blesse = avant.copy(blesse = true, matchAbsence = 3)
        assertTrue(comparerStatistiques(avant, blesse).contains("Nouvelle blessure"))
        assertTrue(comparerStatistiques(avant, blesse).contains("3"))
        assertTrue(comparerStatistiques(blesse, avant).contains("Retour de blessure"))
    }

    @Test
    fun relationsApiPlatform() {
        val json = """{"equipe":"/api/equipes/12","poste":{"id":3}}"""
        val joueur = Gson().fromJson(json, Joueur::class.java)
        assertEquals(12, identifiantRelation(joueur.equipe))
        assertEquals(3, identifiantRelation(joueur.poste))
        assertNull(identifiantRelation(null))
    }

    @Test
    fun scoreNulEtScoreAbsent() {
        val match = Resultat("2026-12-30", "Nord", "Sud", 0, 0)
        assertTrue(match.afficher().contains("Match nul"))
        assertEquals("Score indisponible", match.copy(scoreDomicile = null).afficher())
    }
}
