package com.isetr.menufragapp.network

import com.isetr.menufragapp.data.Etudiant
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface définissant les endpoints de l'API REST pour la gestion des étudiants.
 * Retrofit génère automatiquement l'implémentation de cette interface.
 */
interface ApiService {
    
    /**
     * Récupère la liste complète des étudiants
     * @return Response contenant une liste d'étudiants
     */
    @GET("api/etudiants")
    suspend fun getEtudiants(): Response<List<Etudiant>>
    
    /**
     * Ajoute un nouvel étudiant
     * @param etudiant L'objet Etudiant à ajouter
     * @return Response contenant l'étudiant créé avec son ID
     */
    @POST("api/addEtudiant")
    suspend fun addEtudiant(@Body etudiant: Etudiant): Response<Etudiant>
    
    /**
     * Met à jour les informations d'un étudiant existant
     * @param etudiant L'objet Etudiant avec les nouvelles informations
     * @return Response contenant l'étudiant mis à jour
     */
    @PUT("api/update")
    suspend fun updateEtudiant(@Body etudiant: Etudiant): Response<Etudiant>
    
    /**
     * Récupère un étudiant spécifique par son CIN
     * @param cin Le numéro CIN de l'étudiant
     * @return Response contenant l'étudiant trouvé
     */
    @GET("api/etudiant/{cin}")
    suspend fun getEtudiantByCin(@Path("cin") cin: Int): Response<Etudiant>
    
    /**
     * Supprime un étudiant par son CIN
     * @param cin Le numéro CIN de l'étudiant à supprimer
     * @return Response vide en cas de succès
     */
    @DELETE("api/delete/{cin}")
    suspend fun deleteEtudiant(@Path("cin") cin: Int): Response<Void>
}
