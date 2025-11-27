package com.isetr.menufragapp.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Configuration de l'API
 */
// Port de votre API Spring Boot locale
private const val API_PORT = 8080

// Pour ÉMULATEUR ANDROID - Utilise 10.0.2.2 pour accéder au localhost du PC
private const val BASE_URL = "http://10.0.2.2:$API_PORT/"

// Pour APPAREIL PHYSIQUE - Décommentez et utilisez l'IP de votre PC
// private const val LOCAL_IP = "192.168.1.5"  // Trouvez avec: ipconfig
// private const val BASE_URL = "http://$LOCAL_IP:$API_PORT/"

// Pour API DISTANTE - Décommentez pour utiliser l'API en ligne
// private const val BASE_URL = "https://gestetudiants.onrender.com/"




/**
 * Objet singleton pour gérer l'instance Retrofit.
 * Utilise le pattern lazy pour initialiser Retrofit une seule fois.
 */
object RetrofitInstance {
    
    /**
     * Intercepteur de logs pour le débogage des requêtes HTTP
     * Affiche les détails des requêtes et réponses dans Logcat
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    

    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
