package com.example.tp_dev_android.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.tp_dev_android.R

/** Les 3 onglets de la barre du bas : route de destination, libellé et icône. */
enum class Onglet(
    val route: Route,
    @param:StringRes val libelle: Int,
    @param:DrawableRes val icone: Int,
) {
    SEANCES(Route.Seances, R.string.onglet_seances, R.drawable.ic_seances),
    PREPA(Route.Prepa, R.string.onglet_prepa, R.drawable.ic_prepa),
    FAVORIS(Route.Favoris, R.string.onglet_favoris, R.drawable.ic_favoris),
}

/**
 * Barre de navigation du bas (Material 3).
 * Elle ne navigue pas elle-même : elle affiche l'onglet actif et remonte le clic (state hoisting).
 *
 * @param destinationCourante l'écran affiché, pour savoir quel onglet surligner.
 */
@Composable
fun BarreDuBas(
    destinationCourante: NavDestination?,
    onOngletClick: (Onglet) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        Onglet.entries.forEach { onglet ->
            // hasRoute compare la classe de la route (ex. Route.Prepa) à celle de l'écran affiché
            val selectionne = destinationCourante?.hierarchy
                ?.any { it.hasRoute(onglet.route::class) } == true
            NavigationBarItem(
                selected = selectionne,
                onClick = { onOngletClick(onglet) },
                // Le libellé est déjà affiché à côté : pas de contentDescription en double pour TalkBack
                icon = { Icon(painterResource(onglet.icone), contentDescription = null) },
                label = { Text(stringResource(onglet.libelle)) },
            )
        }
    }
}
