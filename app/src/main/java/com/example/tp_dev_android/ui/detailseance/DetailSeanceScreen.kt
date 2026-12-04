package com.example.tp_dev_android.ui.detailseance

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tp_dev_android.R
import com.example.tp_dev_android.ui.components.EcranProvisoire

/**
 * Écran « DetailSeance » — version provisoire (étape É2).
 * State hoisting : l'écran ne connaît pas la navigation, il reçoit des lambdas
 * et les appelle quand on clique. C'est AppNavHost qui décide où aller.
 */
@Composable
fun DetailSeanceScreen(
    seanceId: Long,
    onAllerPrepa: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EcranProvisoire(titre = stringResource(R.string.titre_detail_seance, seanceId), modifier = modifier) {
        // Le titre affiche l'id reçu par la route : preuve du passage d'information entre écrans
        Button(onClick = onAllerPrepa) { Text(stringResource(R.string.action_aller_prepa)) }
    }
}
