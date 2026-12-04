package com.example.tp_dev_android.ui.favoris

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tp_dev_android.R
import com.example.tp_dev_android.ui.components.EcranProvisoire

/**
 * Écran « Favoris » — version provisoire (étape É2).
 * State hoisting : l'écran ne connaît pas la navigation, il reçoit des lambdas
 * et les appelle quand on clique. C'est AppNavHost qui décide où aller.
 */
@Composable
fun FavorisScreen(
    onOuvrirExercice: (exerciceId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    EcranProvisoire(titre = stringResource(R.string.titre_favoris), modifier = modifier) {
        // Id de test : les vrais favoris arrivent à l'É12
        Button(onClick = { onOuvrirExercice(EXERCICE_TEST_ID) }) {
            Text(stringResource(R.string.action_ouvrir_exercice, EXERCICE_TEST_ID))
        }
    }
}

/** Id fictif utilisé par le bouton temporaire (étape É2). */
private const val EXERCICE_TEST_ID = 2
