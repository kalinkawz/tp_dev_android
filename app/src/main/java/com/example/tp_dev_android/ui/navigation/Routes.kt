package com.example.tp_dev_android.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Toutes les destinations de l'app (« routes typées » de Navigation Compose).
 *
 * Chaque route est une classe marquée @Serializable : Navigation la transforme elle-même
 * en adresse texte. Avantage : le compilateur vérifie le type des arguments
 * (impossible d'envoyer un texte là où on attend un Long).
 *
 * - data object : écran sans argument.
 * - data class  : écran avec argument. On passe un **id**, jamais un objet entier (règle 8 de CLAUDE.md) :
 *   l'écran de détail rechargera l'objet lui-même via son ViewModel.
 */
sealed interface Route {

    @Serializable
    data object Connexion : Route

    @Serializable
    data object Inscription : Route

    @Serializable
    data object Seances : Route

    @Serializable
    data object NouvelleSeance : Route

    /** Détail d'une séance : id Room de la séance. */
    @Serializable
    data class DetailSeance(val seanceId: Long) : Route

    @Serializable
    data object Prepa : Route

    @Serializable
    data object Favoris : Route

    /** Détail d'un exercice : id de l'exercice dans l'API wger. */
    @Serializable
    data class DetailExercice(val exerciceId: Int) : Route
}
