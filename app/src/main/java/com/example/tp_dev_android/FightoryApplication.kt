package com.example.tp_dev_android

import android.app.Application
import com.example.tp_dev_android.di.AppContainer

/**
 * Classe Application : créée par Android une seule fois, avant tout écran.
 * Elle construit le conteneur de dépendances (injection manuelle, règle 7 de CLAUDE.md).
 * Déclarée dans AndroidManifest.xml avec android:name=".FightoryApplication".
 */
class FightoryApplication : Application() {

    // lateinit : la valeur est donnée dans onCreate(), pas à la construction.
    // private set : seule cette classe peut la remplacer (pas d'état global modifiable de l'extérieur).
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
