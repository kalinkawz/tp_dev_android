package com.example.tp_dev_android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tp_dev_android.R
import com.example.tp_dev_android.ui.theme.TP_dev_androidTheme

/**
 * Gabarit commun des écrans provisoires de l'étape É2 : un titre, une phrase d'info,
 * puis les boutons temporaires passés dans [contenu].
 * Il sera remplacé écran par écran dans les étapes suivantes.
 *
 * verticalScroll : en paysage (rotation), les boutons restent atteignables même s'ils dépassent.
 */
@Composable
fun EcranProvisoire(
    titre: String,
    modifier: Modifier = Modifier,
    contenu: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(text = titre, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.provisoire_info),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        contenu()
    }
}

@Preview(showBackground = true)
@Composable
private fun EcranProvisoirePreview() {
    TP_dev_androidTheme {
        EcranProvisoire(titre = stringResource(R.string.titre_connexion))
    }
}
