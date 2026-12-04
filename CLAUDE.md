# CLAUDE.md — Projet TP Android (Kotlin + Jetpack Compose)

> **Lis SPEC.md avant toute tâche** (fiche du projet Fightory, validée par l'enseignant le 04/12/2026).

## Qui je suis et comment m'aider

- Étudiant en 5e année, niveau **débutant** en Kotlin et Compose. Réponds **en français**.
- Explique chaque morceau de code en quelques phrases simples, en le reliant au cours
  (« Cours Android », slides citées entre parenthèses).
- Avance par **petites étapes** : une fonctionnalité à la fois, qui compile et se teste avant de passer à la suivante.
- Avant une tâche de plus de ~3 fichiers : propose d'abord un **plan** (quels fichiers, dans quelle couche), attends mon accord, puis code.
- Quand tu ajoutes une dépendance : dis pourquoi, et vérifie la version actuelle (Context7 ou doc officielle). Jamais de bibliothèque ou d'API inventée.

## Contexte du projet

- App Android, sujet libre (option A du TP). Rendu : janvier 2027, dépôt GitHub.
- Contraintes du TP : ≥ 3 écrans, navigation avec passage d'information entre écrans, ≥ 1 appel API (Retrofit),
  base Room utile, interactions (favoris, formulaire…), gestion de **tous** les cas d'erreur, architecture cohérente.
- minSdk 28 (Android 9). L'UI doit s'adapter téléphone ET tablette.
- OS de dev : Windows. Build en ligne de commande : `.\gradlew.bat assembleDebug`, tests : `.\gradlew.bat testDebugUnitTest`.

## Architecture imposée : MVVM + UDF (cours, slide 51 « Architecture cible du TP »)

```
Compose (écrans + composants)
   │  affiche uiState ▲   │ envoie des événements (intents) ▼
ViewModel (UiState + intents)
   │
Repository (orchestration + cache)
   │
Data sources : Retrofit • Room • DataStore
   │
External / local : API • SQLite • préférences
```

Règles (une couche ne parle qu'à la couche juste en dessous) :

1. **UI (Compose)** : affiche un état, remonte des événements. Aucun appel réseau, aucun DAO, aucune logique métier.
   Les écrans reçoivent `uiState` + des lambdas (`onFavoriteClick: (Id) -> Unit`) : state hoisting.
   **Textes affichés** (libellés, titres, boutons, messages d'erreur, `contentDescription`) : toujours dans
   `res/values/strings.xml`, lus avec `stringResource(R.string.xxx)` (convention vue en cours).
   Le ViewModel ne manipule pas de `Context` : pour un message d'erreur, l'UiState porte un `@StringRes Int`
   que l'écran traduit avec `stringResource(...)`.
2. **ViewModel** : un par écran. Expose `val uiState: StateFlow<XUiState>` (via `MutableStateFlow` privé + `asStateFlow()`),
   reçoit des événements par des fonctions publiques (`onSearchChange(query)`, `onRetry()`).
   Lance les coroutines avec `viewModelScope`. Ne connaît ni HTTP ni SQL (slide « Repository »).
3. **UiState** : `sealed interface` Loading / Success / Error (cours, slide UiState) ou `data class` immuable.
   Toujours un état d'erreur affichable avec un bouton « Réessayer ».
4. **Repository** : interface + implémentation. Décide d'où vient la donnée (réseau, cache Room, DataStore),
   convertit les modèles, attrape les exceptions et renvoie un résultat que le ViewModel sait afficher.
5. **Sources de données** : Retrofit (`XApi`), Room (`@Entity`, `@Dao`, `RoomDatabase`), DataStore (petits réglages).
   « Petit réglage » → DataStore ; « données métier structurées » → Room.
6. **Trois modèles séparés** : DTO (JSON de l'API) ≠ Entity (table Room) ≠ modèle de l'app/UI. Fonctions de conversion
   `toEntity()`, `toModel()` dans `data/`.
7. **Injection de dépendances manuelle** : une classe `AppContainer` créée dans la classe `Application`, qui construit
   Retrofit, la base Room et les repositories. Les ViewModels les reçoivent par leur constructeur (factory).
   Pas de Hilt/Koin sauf décision notée dans JOURNAL.md.
8. **Navigation** : Navigation Compose, un seul `NavHost` dans `ui/navigation/`. On passe un **id** entre écrans,
   jamais un objet entier ; l'écran de détail recharge l'objet via son ViewModel.

## Arborescence attendue

```
app/src/main/java/com.example.tp_dev_android/
  MainActivity.kt
  <NomApp>Application.kt        // crée AppContainer
  di/AppContainer.kt
  ui/
    navigation/AppNavHost.kt
    theme/
    components/                 // composables réutilisables
    <ecran>/<Ecran>Screen.kt, <Ecran>ViewModel.kt, <Ecran>UiState.kt
  data/
    repository/<X>Repository.kt (interface) + Default<X>Repository.kt
    remote/<X>Api.kt, remote/dto/
    local/AppDatabase.kt, local/dao/, local/entity/
    prefs/SettingsDataStore.kt
  model/                        // modèles de l'app
app/src/main/res/values/strings.xml   // tous les textes affichés
app/src/test/                   // tests unitaires (ViewModel, Repository avec faux)
```

## Interdits (cours, slide 55 « Anti-patterns »)

- Appel Retrofit depuis un composable. DAO ou Repository utilisé directement dans l'UI.
- Singleton global mutable (`object` avec `var`). État caché.
- `runBlocking` ou appel réseau sur le thread UI.
- `!!` : utiliser `?.`, `?:` ou un état d'erreur.
- Texte affiché écrit en dur dans un composable (`Text("Réessayer")`) : il va dans `strings.xml` (convention du cours).
- Dépendance ou API inventée, API dépréciée, mélange Compose / anciennes Views XML.
- Versions de dépendances écrites en dur dans `build.gradle.kts` : elles vont dans `gradle/libs.versions.toml`.

## Workflow à suivre à chaque tâche (cours, slide 54 : Générer → Compiler → Tester → Relire)

1. Expliquer le plan (couches touchées).
2. Écrire le code minimal.
3. Compiler : `.\gradlew.bat assembleDebug`. Corriger jusqu'à ce que ça passe.
4. Tests unitaires concernés : `.\gradlew.bat testDebugUnitTest`. Un ViewModel = au moins un test « événement → état attendu ».
5. Me dire quoi vérifier à la main sur l'émulateur dans Android Studio.
6. **Mettre à jour `JOURNAL.md`** (format ci-dessous) avant de dire que c'est terminé.

## Journal de bord : JOURNAL.md (obligatoire)

- Une entrée par session de travail ou par fonctionnalité, **la plus récente en haut**, sous la ligne `<!-- entrées -->`.
- Format exact (ne pas inventer de résultat de test : écrire « non lancé » si c'est le cas) :

```
## AAAA-MM-JJ — <titre court>
- **Objectif** : …
- **Fait** : …
- **Fichiers** : …
- **Décisions** : … (pourquoi)
- **Tests** : build ✅/❌ · tests unitaires ✅/❌/non lancés · émulateur : à vérifier par Nico
- **Problèmes rencontrés** : … (erreur + solution)
- **Part de l'IA** : ce que Claude a généré / ce que Nico doit relire et comprendre
- **Prochaine étape** : …
```

- La commande `/journal` (skill du projet) rédige l'entrée à partir des changements en cours.
