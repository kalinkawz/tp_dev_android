package com.example.tp_dev_android.ui.seances

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tp_dev_android.R
import com.example.tp_dev_android.ui.components.EcranProvisoire

/**
 * Écran « Seances » — version provisoire (étape É2).
 * State hoisting : l'écran ne connaît pas la navigation, il reçoit des lambdas
 * et les appelle quand on clique. C'est AppNavHost qui décide où aller.
 */
@Composable
fun SeancesScreen(
    onNouvelleSeance: () -> Unit,
    onOuvrirSeance: (seanceId: Long) -> Unit,
    onSeDeconnecter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EcranProvisoire(titre = stringResource(R.string.titre_seances), modifier = modifier) {
        Button(onClick = onNouvelleSeance) { Text(stringResource(R.string.action_nouvelle_seance)) }
        // Id de test : de vraies séances arriveront avec Room (É5-É6)
        Button(onClick = { onOuvrirSeance(SEANCE_TEST_ID) }) {
            Text(stringResource(R.string.action_ouvrir_seance, SEANCE_TEST_ID))
        }
        OutlinedButton(onClick = onSeDeconnecter) { Text(stringResource(R.string.action_se_deconnecter)) }
    }
}

/** Id fictif utilisé par le bouton temporaire (étape É2). */
private const val SEANCE_TEST_ID = 1L
