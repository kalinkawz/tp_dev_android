package com.example.tp_dev_android.di

import android.content.Context

/**
 * Conteneur de dépendances (injection manuelle, règle 7 de CLAUDE.md).
 * Il construira, au fil des étapes : la base Room (É3), la session DataStore (É3),
 * Retrofit (É8) et les repositories. Les ViewModels les recevront par leur constructeur.
 *
 * Vide pour l'instant (étape É2). On garde le contexte de l'application
 * (et non celui d'une Activity) : il vit aussi longtemps que l'app, donc pas de fuite mémoire.
 */
class AppContainer(private val context: Context)
