package com.example.tp_dev_android.ui.detailexercice

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tp_dev_android.R
import com.example.tp_dev_android.ui.components.EcranProvisoire

/**
 * Écran « DetailExercice » — version provisoire (étape É2).
 * State hoisting : l'écran ne connaît pas la navigation, il reçoit des lambdas
 * et les appelle quand on clique. C'est AppNavHost qui décide où aller.
 */
@Composable
fun DetailExerciceScreen(
    exerciceId: Int,
    onAjouterASeance: (seanceId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    EcranProvisoire(titre = stringResource(R.string.titre_detail_exercice, exerciceId), modifier = modifier) {
        // Plus tard (É11) : choix de la séance dans un dialogue. Ici, séance fictive.
        Button(onClick = { onAjouterASeance(SEANCE_TEST_ID) }) {
            Text(stringResource(R.string.action_ajouter_a_seance, SEANCE_TEST_ID))
        }
    }
}

/** Id fictif utilisé par le bouton temporaire (étape É2). */
private const val SEANCE_TEST_ID = 1L
