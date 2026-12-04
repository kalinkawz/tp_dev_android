# Journal de bord — Projet Android

Projet : TP_dev_android · Auteur : Nico · Rendu : janvier 2027
Architecture : MVVM + UDF (Compose → ViewModel → Repository → Retrofit / Room / DataStore)

<!-- entrées : la plus récente en haut -->

## 2026-12-04 — É2 : architecture vide et navigation

- **Objectif** : poser le squelette de l'app (Application + AppContainer) et pouvoir naviguer entre tous les écrans prévus par SPEC §4-§5.
- **Fait** : `FightoryApplication` déclarée dans le manifest, qui crée un `AppContainer` vide ; routes typées (`Route.DetailSeance(seanceId: Long)`, `Route.DetailExercice(exerciceId: Int)`, …) ; un seul `NavHost` ; 8 écrans provisoires (titre + boutons temporaires) basés sur un gabarit commun `EcranProvisoire` ; barre du bas Séances · Prépa physique · Favoris cachée sur Connexion/Inscription ; connexion/inscription retirent Connexion de la pile ; déconnexion vide toute la pile ; les écrans de détail affichent l'id reçu par la route. `MainActivity` n'affiche plus « Hello Android » mais le `NavHost`.
- **Fichiers** : FightoryApplication.kt, di/AppContainer.kt, ui/navigation/Routes.kt, ui/navigation/AppNavHost.kt, ui/navigation/BarreDuBas.kt, ui/components/EcranProvisoire.kt, ui/{connexion,inscription,seances,nouvelleseance,detailseance,prepa,favoris,detailexercice}/*Screen.kt, MainActivity.kt, AndroidManifest.xml, res/values/strings.xml, res/drawable/ic_seances.xml, ic_prepa.xml, ic_favoris.xml, PLAN.md, JOURNAL.md
- **Décisions** :
  - Routes **typées** (`@Serializable`, Navigation 2.10) plutôt que des chaînes `"detail/{id}"` : le compilateur vérifie le type des arguments ; regroupées dans une `sealed interface Route`.
  - **8 destinations** et non 7 : la barre du bas a un onglet Favoris et l'É12 prévoit `ui/favoris/`, donc un écran Favoris provisoire dès maintenant.
  - Écrans **sans NavController** : ils reçoivent des lambdas (state hoisting) ; toute la logique de navigation est dans `AppNavHost`.
  - Onglets : comportement standard (`popUpTo(Mes séances) { saveState }`, `launchSingleTop`, `restoreState`) pour ne pas empiler les onglets à l'infini.
  - Barre du bas visible sur tous les écrans connectés (pas seulement les 3 onglets), comme écrit dans PLAN.md.
  - Icônes Material copiées en **vecteurs XML** (`list`, `fitness_center`, `star`), car material-icons n'est plus publiée (voir É1).
  - Pas de ViewModel à cette étape (aucune donnée) ; ids de test fixes dans les écrans provisoires.
- **Tests** : build ✅ (`assembleDebug`, sans avertissement) · tests unitaires ✅ (`testDebugUnitTest`, seulement le test d'exemple : aucun ViewModel à tester) · émulateur : à vérifier par Nico (téléphone + tablette)
- **Problèmes rencontrés** : avertissement Kotlin « This annotation is currently applied to the value parameter only » sur `@StringRes val` / `@DrawableRes val` dans l'enum `Onglet` → cible précisée avec `@param:StringRes` / `@param:DrawableRes`.
- **Part de l'IA** : Claude a écrit tous les fichiers. Nico doit relire et comprendre : (1) le rôle de la classe `Application` et de l'`AppContainer` ; (2) les routes typées et `toRoute()` pour lire un argument ; (3) les options `popUpTo` / `inclusive` / `saveState` / `launchSingleTop` dans `AppNavHost.kt` ; (4) le state hoisting (écrans qui reçoivent des lambdas).
- **Prochaine étape** : É3 — base Room, comptes (hash + sel), session DataStore, `AuthRepository`.

## 2026-12-04 — É1 : dépendances du projet

- **Objectif** : ajouter toutes les bibliothèques prévues par PLAN.md, avec des versions vérifiées et compatibles avec Kotlin 2.2.10.
- **Fait** : versions, bibliothèques et plugins déclarés dans le catalogue ; plugins `kotlin.serialization` et `ksp` appliqués ; dépendances ajoutées dans `app/build.gradle.kts` ; permission INTERNET dans le manifest. Aucun code Kotlin modifié.
- **Fichiers** : gradle/libs.versions.toml, build.gradle.kts, app/build.gradle.kts, app/src/main/AndroidManifest.xml, JOURNAL.md
- **Décisions** :
  - Versions lues dans les métadonnées officielles (Google Maven, Maven Central), car Context7 n'est pas connecté : Navigation Compose 2.10.2, lifecycle-viewmodel-compose 2.11.1 (même version que lifecycle-runtime déjà présent), Room 2.8.5 (+ room-ktx, room-compiler via KSP 2.3.15), DataStore Preferences 1.3.0, Retrofit 3.0.0 + converter-kotlinx-serialization 3.0.0, OkHttp 5.5.1, kotlinx-serialization-json 1.11.0, Coil 3.4.0 (compose + network-okhttp), kotlinx-coroutines-test 1.11.0.
  - **On garde Kotlin 2.2.10** : ce compilateur ne lit que les bibliothèques compilées avec Kotlin ≤ 2.3. On a donc pris la dernière version compatible quand la plus récente exige Kotlin 2.4 : Coil 3.4.0 (et non 3.6.3) et kotlinx-serialization 1.11.0 (et non 1.13.0). Passer à Kotlin 2.4+ reste possible plus tard (à noter ici si on le fait).
  - Plugin serialization = même version que Kotlin (obligatoire, c'est un plugin du compilateur).
  - **material-icons non ajouté** : la bibliothèque n'est plus publiée (bloquée en 1.7.8, alors que Compose est bien plus récent). On importera les quelques icônes nécessaires (barre du bas, étoile…) en vecteurs XML à l'É2, comme recommandé par Google.
- **Tests** : build ✅ (`assembleDebug`, tâche `kspDebugKotlin` exécutée) · tests unitaires ✅ (`testDebugUnitTest`, seulement le test d'exemple) · émulateur : « Hello Android! » toujours affiché (vu par Nico)
- **Problèmes rencontrés** : `Timeout waiting to lock checksums cache … in use by another process`. Le démon Gradle d'Android Studio (lancé pendant la sync) garde le verrou du dossier `.gradle`, même une fois Android Studio fermé. Solution : `.\gradlew.bat --stop` (arrête tous les démons) ou redémarrer Android Studio, puis relancer le build. Ensuite, Android Studio soulignait `libs.plugins.ksp` en rouge (« Unresolved reference 'ksp' ») alors que le build en ligne de commande passait : l'éditeur n'avait pas régénéré les accesseurs `libs` → **File › Sync Project with Gradle Files** corrige l'affichage.
- **Part de l'IA** : Claude a vérifié les versions et leur compatibilité Kotlin, puis modifié les 4 fichiers Gradle/manifest. Nico doit relire : (1) le rôle d'un catalogue de versions (`libs.versions.toml`) ; (2) ce que fait KSP (générer le code de Room) ; (3) pourquoi la version de Kotlin limite la version des bibliothèques.
- **Prochaine étape** : É2 — architecture vide et navigation.

## 2026-12-04 — Vérification API wger + PLAN.md

- **Objectif** : vérifier les endpoints wger marqués « à vérifier » dans SPEC.md et découper le projet en étapes de 1 à 2 h.
- **Fait** : requêtes réelles sur l'API wger (langues, catégories, muscles, matériel, `exerciseinfo/`, détail, recherche) ; PLAN.md rédigé (14 étapes en 6 blocs + bonus) ; SPEC.md §6 mis à jour avec les résultats.
- **Fichiers** : PLAN.md (nouveau), SPEC.md, JOURNAL.md
- **Décisions** : endpoint `exerciseinfo/` seul (tout est dedans) ; français = id 12, repli anglais = id 2 ; pages de 20 (≈ 7 Ko/exercice) ; catégories combat 10/12/15/9/13 ; la recherche wger (`exercise/search/`) renvoie 404 → **recherche locale dans le cache Room** sur les exercices déjà chargés (choix de Nico, plus simple que tout télécharger).
- **Tests** : build non lancé (aucun code modifié) · tests unitaires non lancés · émulateur : sans objet
- **Problèmes rencontrés** : endpoint de recherche supprimé côté wger (voir Décisions) ; seulement ≈ 25 % des exercices ont une image → image de remplacement obligatoire.
- **Part de l'IA** : Claude a interrogé l'API, proposé le découpage et rédigé PLAN.md. Nico doit relire PLAN.md (ordre et contenu des étapes) et le tableau « Résultats de la vérification wger ».
- **Prochaine étape** : É1 — ajout des dépendances (versions vérifiées) dans `gradle/libs.versions.toml`.

## 2026-12-04 — Sujet validé et SPEC.md

- **Objectif** : définir le sujet de l'app et le faire valider par l'enseignant.
- **Fait** : sujet « Fightory » (carnet d'entraînement sports de combat + prépa physique via l'API wger + comptes utilisateurs locaux) présenté avec un diaporama et validé ; SPEC.md rédigé ; ligne « Lis SPEC.md avant toute tâche » ajoutée en tête de CLAUDE.md.
- **Fichiers** : SPEC.md, CLAUDE.md, JOURNAL.md
- **Décisions** : API wger (gratuite, sans clé) ; filtre « combat » fait par l'appli ; comptes stockés sur le téléphone (Room + mot de passe haché, session DataStore), pas de serveur ; 7 écrans ; bonus (minuteur, stats) seulement à la fin.
- **Tests** : build non lancé (aucun code modifié) · tests unitaires non lancés · émulateur : sans objet
- **Problèmes rencontrés** : endpoints wger exacts pas encore testés (à vérifier à la première étape API).
- **Part de l'IA** : Claude a proposé les versions du sujet, fait le diaporama et rédigé SPEC.md. Nico doit relire SPEC.md en entier, surtout les sections 4 (écrans), 7 (Room) et 8 (erreurs).
- **Prochaine étape** : mode Plan → PLAN.md (une étape par conversation).

## 2026-12-04 — Convention strings.xml dans CLAUDE.md

- **Objectif** : imposer la convention du cours : tous les textes affichés vont dans `strings.xml`.
- **Fait** : règle ajoutée dans CLAUDE.md à 3 endroits : règle 1 (UI), arborescence, interdits.
- **Fichiers** : CLAUDE.md (commit 040b356), JOURNAL.md
- **Décisions** : l'UI lit les textes avec `stringResource(R.string.xxx)`. Le ViewModel ne garde pas de `Context` (risque de fuite mémoire) : pour un message d'erreur, l'UiState porte un `@StringRes Int` et l'écran le traduit.
- **Tests** : build non lancé · tests unitaires non lancés (aucun code modifié) · émulateur : sans objet
- **Problèmes rencontrés** : aucun
- **Part de l'IA** : Claude a rédigé la règle. Nico doit relire : (1) pourquoi un ViewModel ne doit pas garder de `Context` ; (2) le principe `@StringRes Int` dans l'UiState. Le numéro de slide reste à ajouter.
- **Prochaine étape** : choisir le sujet de l'app et l'API publique.

## 2026-12-04 — Mise en place de l'outillage

- **Objectif** : préparer l'environnement de travail avant de coder.
- **Fait** : extension Claude Code dans VS Code, Android CLI, plugins Android CLI, Android skills et Context7 ; CLAUDE.md et ce journal ajoutés au projet.
- **Fichiers** : CLAUDE.md, JOURNAL.md, .claude/settings.json, .claude/hooks/check-journal.sh, .claude/skills/journal/SKILL.md
- **Décisions** : architecture MVVM + UDF du cours (slide 51) ; injection manuelle via AppContainer (pas de Hilt) pour rester simple.
- **Tests** : build non lancé (pas encore de code)
- **Problèmes rencontrés** : aucun
- **Part de l'IA** : fichiers de configuration générés par Claude ; Nico doit relire CLAUDE.md.
- **Prochaine étape** : faire valider le sujet, puis créer le projet dans Android Studio.
