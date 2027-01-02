package com.allandelcuse.sportmanager.api

import com.allandelcuse.sportmanager.modeles.Composition
import com.allandelcuse.sportmanager.modeles.Equipe
import com.allandelcuse.sportmanager.modeles.Joueur
import com.allandelcuse.sportmanager.modeles.Match
import com.allandelcuse.sportmanager.modeles.Poste
import com.allandelcuse.sportmanager.modeles.SaisieEquipe
import com.allandelcuse.sportmanager.modeles.SaisieJoueur
import com.allandelcuse.sportmanager.modeles.Simulation
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Équipes et composition
    @GET("equipes")
    suspend fun recupererEquipes(@Query("page") page: Int): List<Equipe>

    @GET("equipes/{id}")
    suspend fun recupererEquipe(@Path("id") id: Int): Equipe

    @POST("equipes")
    suspend fun creerEquipe(@Body saisie: SaisieEquipe)

    @Headers("Content-Type: application/merge-patch+json")
    @PATCH("equipes/{id}")
    suspend fun modifierEquipe(@Path("id") id: Int, @Body saisie: SaisieEquipe)

    @DELETE("equipes/{id}")
    suspend fun supprimerEquipe(@Path("id") id: Int)

    @PUT("equipes/{id}/composition")
    suspend fun enregistrerComposition(
        @Path("id") equipeId: Int,
        @Body composition: Composition,
    ): Composition

    // Joueurs
    @GET("joueurs")
    suspend fun recupererJoueurs(@Query("page") page: Int): List<Joueur>

    @GET("joueurs/{id}")
    suspend fun recupererJoueur(@Path("id") id: Int): Joueur

    @POST("joueurs")
    suspend fun creerJoueur(@Body saisie: SaisieJoueur)

    @Headers("Content-Type: application/merge-patch+json")
    @PATCH("joueurs/{id}")
    suspend fun modifierJoueur(@Path("id") id: Int, @Body saisie: SaisieJoueur)

    @DELETE("joueurs/{id}")
    suspend fun supprimerJoueur(@Path("id") id: Int)

    // Postes et affectations
    @GET("postes")
    suspend fun recupererPostes(@Query("page") page: Int): List<Poste>

    @PATCH("joueur/{id}/affecterEquipe/{cible}")
    suspend fun affecterEquipe(@Path("id") idJoueur: Int, @Path("cible") idEquipe: Int)

    @PATCH("joueur/{id}/affecterPoste/{cible}")
    suspend fun affecterPoste(@Path("id") idJoueur: Int, @Path("cible") idPoste: Int)

    @PATCH("joueur/{id}/swapPoste/{cible}")
    suspend fun echangerPostes(@Path("id") idJoueur: Int, @Path("cible") idPartenaire: Int)

    // Matchs
    @GET("match_equipes")
    suspend fun recupererMatchs(@Query("page") page: Int): List<Match>

    @POST("MatchEquipe/{domicile}/Jouer/{exterieur}")
    suspend fun simulerMatch(
        @Path("domicile") domicile: Int,
        @Path("exterieur") exterieur: Int,
    ): Simulation
}
