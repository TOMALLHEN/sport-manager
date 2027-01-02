package com.allandelcuse.sportmanager

import com.allandelcuse.sportmanager.api.ApiService
import com.allandelcuse.sportmanager.modeles.Composition
import com.allandelcuse.sportmanager.modeles.Joueur
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CompositionTest {
    private val gson = Gson()

    @Test
    fun verifierLesSignaturesRetrofit() {
        // Retrofit vérifie les annotations dès la création, sans appeler Symfony.
        Retrofit.Builder()
            .baseUrl("http://localhost/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .validateEagerly(true)
            .build()
            .create(ApiService::class.java)
    }

    @Test
    fun envoyerEtLireLesIdentifiantsDesTitulaires() {
        val composition = Composition(listOf(6, 7, 8, 10, 12))
        val json = """{"titulaires":[6,7,8,10,12]}"""

        assertEquals(json, gson.toJson(composition))
        assertEquals(composition, gson.fromJson(json, Composition::class.java))
    }

    @Test
    fun distinguerUnRemplacantEtUnStatutAbsent() {
        val remplacant = gson.fromJson("""{"titulaire":false}""", Joueur::class.java)
        val sansStatut = gson.fromJson("{}", Joueur::class.java)

        assertEquals(false, remplacant.titulaire)
        assertNull(sansStatut.titulaire)
    }
}
