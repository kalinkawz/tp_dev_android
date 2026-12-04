package com.example.tp_dev_android.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.tp_dev_android.ui.connexion.ConnexionScreen
import com.example.tp_dev_android.ui.detailexercice.DetailExerciceScreen
import com.example.tp_dev_android.ui.detailseance.DetailSeanceScreen
import com.example.tp_dev_android.ui.favoris.FavorisScreen
import com.example.tp_dev_android.ui.inscription.InscriptionScreen
import com.example.tp_dev_android.ui.nouvelleseance.NouvelleSeanceScreen
import com.example.tp_dev_android.ui.prepa.PrepaScreen
import com.example.tp_dev_android.ui.seances.SeancesScreen

/**
 * Le seul NavHost de l'app (règle 8 de CLAUDE.md) : il associe chaque route à son écran.
 *
 * - navController : garde la pile des écrans (back stack). rememberNavController() la sauvegarde
 *   automatiquement, donc une rotation d'écran ne fait pas revenir au début.
 * - Le Scaffold place la barre du bas, affichée seulement une fois connecté.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    // Écran affiché en ce moment. « by ... AsState() » : Compose redessine quand on change d'écran.
    val entreeCourante by navController.currentBackStackEntryAsState()
    val destinationCourante = entreeCourante?.destination

    // Pas de barre du bas sur Connexion / Inscription (utilisateur pas encore connecté)
    val barreVisible = destinationCourante != null &&
        !destinationCourante.hasRoute<Route.Connexion>() &&
        !destinationCourante.hasRoute<Route.Inscription>()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (barreVisible) {
                BarreDuBas(
                    destinationCourante = destinationCourante,
                    onOngletClick = { onglet -> navController.naviguerVersOnglet(onglet) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            // Provisoire : à l'É4, on choisira Connexion ou Mes séances selon la session
            startDestination = Route.Connexion,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<Route.Connexion> {
                ConnexionScreen(
                    onSeConnecter = { navController.naviguerVersAccueil() },
                    onAllerInscription = { navController.navigate(Route.Inscription) },
                )
            }
            composable<Route.Inscription> {
                // L'inscription connecte automatiquement (SPEC §4)
                InscriptionScreen(onCreerCompte = { navController.naviguerVersAccueil() })
            }
            composable<Route.Seances> {
                SeancesScreen(
                    onNouvelleSeance = { navController.navigate(Route.NouvelleSeance) },
                    onOuvrirSeance = { id -> navController.navigate(Route.DetailSeance(seanceId = id)) },
                    onSeDeconnecter = { navController.seDeconnecter() },
                )
            }
            composable<Route.NouvelleSeance> {
                NouvelleSeanceScreen(
                    // Après l'enregistrement ou l'annulation : retour à Mes séances
                    onEnregistrer = { navController.popBackStack() },
                    onAnnuler = { navController.popBackStack() },
                )
            }
            composable<Route.DetailSeance> { entree ->
                // toRoute() relit l'argument de la route (ici seanceId)
                val route = entree.toRoute<Route.DetailSeance>()
                DetailSeanceScreen(
                    seanceId = route.seanceId,
                    onAllerPrepa = { navController.naviguerVersOnglet(Onglet.PREPA) },
                )
            }
            composable<Route.Prepa> {
                PrepaScreen(
                    onOuvrirExercice = { id -> navController.navigate(Route.DetailExercice(exerciceId = id)) },
                )
            }
            composable<Route.Favoris> {
                FavorisScreen(
                    onOuvrirExercice = { id -> navController.navigate(Route.DetailExercice(exerciceId = id)) },
                )
            }
            composable<Route.DetailExercice> { entree ->
                val route = entree.toRoute<Route.DetailExercice>()
                DetailExerciceScreen(
                    exerciceId = route.exerciceId,
                    onAjouterASeance = { seanceId ->
                        navController.navigate(Route.DetailSeance(seanceId = seanceId))
                    },
                )
            }
        }
    }
}

/**
 * Après connexion / inscription : aller à Mes séances et retirer Connexion (et Inscription)
 * de la pile, pour que le bouton retour ne ramène pas à l'écran de connexion.
 */
private fun NavHostController.naviguerVersAccueil() {
    navigate(Route.Seances) {
        popUpTo<Route.Connexion> { inclusive = true }
    }
}

/**
 * Déconnexion : vider toute la pile (popUpTo du graphe entier) puis aller à Connexion (SPEC §5).
 */
private fun NavHostController.seDeconnecter() {
    navigate(Route.Connexion) {
        popUpTo(graph.id) { inclusive = true }
    }
}

/**
 * Clic sur un onglet de la barre du bas (comportement standard recommandé par Google) :
 * - popUpTo(Mes séances) + saveState : on ne crée pas une pile infinie en changeant d'onglet,
 *   et on mémorise l'état de l'onglet quitté ;
 * - launchSingleTop : pas deux fois le même écran si on re-clique sur l'onglet actif ;
 * - restoreState : on retrouve l'onglet comme on l'avait laissé.
 */
private fun NavHostController.naviguerVersOnglet(onglet: Onglet) {
    navigate(onglet.route) {
        popUpTo<Route.Seances> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
