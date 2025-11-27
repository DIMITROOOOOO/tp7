package com.isetr.menufragapp.data

import com.google.gson.annotations.SerializedName

/**
 * Modèle de données pour un étudiant.
 * Utilise 'data class' pour obtenir automatiquement des méthodes utiles comme equals() et copy().
 * Les champs correspondent exactement à la structure JSON de l'API.
 */
data class Etudiant(
    val cin: Int = 0,
    val nom: String = "",          // Nom de famille
    val prenom: String = "",       // Prénom
    @SerializedName("mail")        // Annotation pour mapper le champ JSON "mail"
    val email: String = "",         // Adresse email
    val password: String = "",     // Mot de passe
    val classe: String = ""        // Classe ou filière
)