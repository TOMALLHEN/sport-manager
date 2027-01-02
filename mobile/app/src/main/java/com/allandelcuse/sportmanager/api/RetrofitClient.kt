package com.allandelcuse.sportmanager.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val URL = "http://10.0.2.2:8000/api/"

    // Une coupure après le POST ne signifie pas que le match a échoué.
    private val client =
        OkHttpClient.Builder()
            .retryOnConnectionFailure(false)
            .addInterceptor { chaine ->
                val requete =
                    chaine.request().newBuilder().header("Accept", "application/json").build()
                chaine.proceed(requete)
            }
            .build()

    // Gson transforme le JSON reçu en instances des classes Kotlin.
    val api: ApiService =
        Retrofit.Builder()
            .baseUrl(URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
}

// Une collection JSON simple ne contient pas de lien vers la page suivante.
// On arrête aussi si le serveur ignore le paramètre page.
suspend fun <T> toutesLesPages(charger: suspend (Int) -> List<T>): List<T> {
    val liste = mutableListOf<T>()
    var page = 1
    var precedente = emptyList<T>()
    while (true) {
        val elements = charger(page)
        if (elements.isEmpty() || elements == precedente) return liste
        liste.addAll(elements)
        precedente = elements
        page++
    }
}
