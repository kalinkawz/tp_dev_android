package com.example.tp_dev_android.ui.connexion

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tp_dev_android.R
import com.example.tp_dev_android.ui.components.EcranProvisoire

/**
 * Écran « Connexion » — version provisoire (étape É2).
 * State hoisting : l'écran ne connaît pas la navigation, il reçoit des lambdas
 * et les appelle quand on clique. C'est AppNavHost qui décide où aller.
 */
@Composable
fun ConnexionScreen(
    onSeConnecter: () -> Unit,
    onAllerInscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EcranProvisoire(titre = stringResource(R.string.titre_connexion), modifier = modifier) {
        Button(onClick = onSeConnecter) { Text(stringResource(R.string.action_se_connecter)) }
        OutlinedButton(onClick = onAllerInscription) { Text(stringResource(R.string.action_aller_inscription)) }
    }
}
