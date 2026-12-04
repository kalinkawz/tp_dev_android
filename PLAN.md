# PLAN.md — Fightory

> Le **comment** de SPEC.md : étapes de 1 à 2 h, dans l'ordre. Rédigé le 04/12/2026.
> Cocher une étape ([x]) quand elle est finie et notée dans JOURNAL.md.

## Contexte

SPEC.md (validée le 04/12/2026) décrit **quoi** construire ; il manque le **comment** : PLAN.md.
Le projet est encore vierge (MainActivity + thème, aucune dépendance Navigation/Room/Retrofit).
But : découper F1–F7 en étapes de 1 à 2 h, chacune compile, se teste et finit par une entrée JOURNAL.md,
dans l'ordre demandé : squelette → Room + comptes → séances → API wger + cache → favoris → erreurs/finitions.

## Résultats de la vérification wger (04/12/2026, requêtes réelles)

| Point « à vérifier » | Résultat |
|---|---|
| Endpoint | **`GET /api/v2/exerciseinfo/`** (liste) et **`/exerciseinfo/{id}/`** (détail, 404 si inconnu). Tout est dedans : `category{id,name}`, `muscles[]`/`muscles_secondary[]` (`name` latin, `name_en` parfois vide), `equipment[]{id,name}`, `images[]`, `translations[]{language,name,description}`. Pas besoin de `exercise/` + `exercise-translation/`. Sans clé. |
| Langue | **français = 12**, anglais = 2. Abdos : 73 % ont une trad. FR, 100 % une trad. EN → repli EN confirmé. |
| Images | Seulement ~25 % des exercices en ont. URL absolue `image` + `thumbnails.small` (200×200) / `thumbnails.medium` (400×400). Formats png/jpg/webp → Coil OK. Image de remplacement **indispensable**. |
| Description | HTML (`<p>…</p>`, `\n`) → nettoyage nécessaire (`HtmlCompat.fromHtml(...).toString()` ou regex dans le mapper). |
| Temps de réponse | 0,1–0,25 s pour 20 éléments ; 0,6 s pour 100 (735 Ko !). ≈ 7 Ko par exercice → **pages de 20**. |
| Filtres | `?category=<id>` et `?muscles=<id>` fonctionnent ; pagination `limit/offset/count/next` confirmée. |
| Recherche | **`/exercise/search/` → 404 (supprimé)**. Décision (validée par Nico) : chargement par pages + **recherche locale dans le cache Room**. |
| Catégories « combat » | Abs **10** (118), Back **12** (175), Cardio **15** (53), Legs **9** (235), Shoulders **13** (125). Exclues : Arms 8, Calves 14, Chest 11. |
| JSON | Beaucoup de champs inutiles (licence, auteurs…) → `Json { ignoreUnknownKeys = true }` + champs optionnels avec valeur par défaut. |

## Étapes (une étape = une conversation, 1 à 2 h)

Chaque étape suit le workflow CLAUDE.md : plan → code → `.\gradlew.bat assembleDebug` → `.\gradlew.bat testDebugUnitTest` → test émulateur → JOURNAL.md.
Base : `app/src/main/java/com/example/tp_dev_android/`.

### Bloc 1 — Squelette

- [x] **É1. Dépendances** — Ajouter, versions vérifiées sur la doc officielle (Context7 non connecté pour l'instant) et notées dans `gradle/libs.versions.toml` : Navigation Compose, lifecycle-viewmodel-compose, Room (+ plugin **KSP**), DataStore Preferences, Retrofit + convertisseur kotlinx.serialization, OkHttp, plugin kotlinx.serialization, Coil 3 (+ réseau), material-icons, kotlinx-coroutines-test.
- Fichiers : `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml` (permission INTERNET).
- Risque : AGP 9.5 utilise le Kotlin intégré → vérifier la compatibilité KSP / plugin serialization avec Kotlin 2.2.10.
- Tester : Sync Gradle dans Android Studio sans erreur ; l'app « Hello Android » se lance toujours.

- [ ] **É2. Architecture vide + navigation** — `FightoryApplication` (déclarée dans le manifest) qui crée `di/AppContainer` (vide pour l'instant) ; `ui/navigation/AppNavHost.kt` + `Routes.kt` (routes typées, arguments `seanceId: Long`, `exerciceId: Int`) ; 7 écrans « placeholder » (`ui/connexion/ConnexionScreen.kt`, …) avec juste un titre ; barre du bas Séances · Prépa physique · Favoris ; textes dans `strings.xml`.
- Tester : naviguer entre tous les écrans à la main (boutons temporaires), barre du bas visible uniquement après « Connexion », retour arrière cohérent, rotation OK. Lancer aussi un émulateur **tablette** dès maintenant.

### Bloc 2 — Room + comptes locaux (F1)

- [ ] **É3. Données des comptes** — `data/local/AppDatabase.kt` (`fightory.db`), `entity/UtilisateurEntity` (email unique), `dao/UtilisateurDao`, `data/prefs/SessionDataStore.kt` (`utilisateurConnecteId`), `data/security/MotDePasseHasher.kt` (SHA-256 + sel), `data/repository/AuthRepository` + `DefaultAuthRepository` (inscrire, connecter, déconnecter, `session: Flow<Long?>`), `model/Utilisateur.kt`. Brancher dans `AppContainer`.
- Tests unitaires : hasher (même mot de passe + sel → même hash ; sel différent → hash différent), `DefaultAuthRepository` avec faux DAO / fausse session (email déjà utilisé, mauvais mot de passe).
- Tester : tests verts ; App Inspection → Database Inspector montre la table vide.

- [ ] **É4. Écrans Connexion / Inscription** — `ui/connexion/` et `ui/inscription/` (Screen + ViewModel + UiState), validation (email mal formé, mots de passe différents, champs vides), message « Email ou mot de passe incorrect », inscription = connexion auto ; démarrage : session → Mes séances sinon Connexion ; bouton Déconnexion (vide la pile). Factory des ViewModels via `AppContainer`.
- Tests VM : « clic Se connecter avec mauvais mdp → état erreur », « mdp différents → bouton désactivé ».
- Tester : créer 2 comptes, se déconnecter, se reconnecter, fermer/rouvrir l'app (reste connecté), Database Inspector : mot de passe haché.

### Bloc 3 — Séances (F2)

- [ ] **É5. Données des séances** — `SeanceEntity` (FK → utilisateur), `ExerciceDeSeanceEntity` (FK → séance, `onDelete = CASCADE`), DAO (`Flow` en lecture, `suspend` en écriture), modèles `Seance`, `ExerciceDeSeance`, enums `Discipline`, `TypeSeance`, conversions `toEntity()/toModel()`, `SeanceRepository` + `Default…` (filtré par utilisateur connecté). Version de base Room incrémentée (migration destructive acceptable en dev, noté au journal).
- Tests : repository avec faux DAO (ne renvoie que les séances de l'utilisateur).

- [ ] **É6. Mes séances + Nouvelle séance** — `ui/seances/` (liste récente en haut, état vide « Ajoute ta première séance », supprimer avec confirmation, FAB +) ; `ui/nouvelleseance/` (formulaire : discipline, type, date, durée, rounds, intensité 1–5, notes ; erreurs sous les champs ; Enregistrer désactivé si invalide).
- Tests VM : durée 0 → erreur + bouton désactivé ; enregistrer valide → événement de retour.
- Tester : créer 3 séances, les voir triées, en supprimer une, changer de compte → listes séparées, rotation pendant la saisie sans perte.

- [ ] **É7. Détail d'une séance** — `ui/detailseance/` (charge via `seanceId` de la route), infos + liste des exercices (vide pour l'instant), supprimer la séance, bouton « Prépa physique » ; id introuvable → message + retour liste.
- Tests VM : id inexistant → état erreur.
- Tester : ouvrir une séance, la supprimer depuis le détail, rotation.

### Bloc 4 — API wger + cache (F3, F4, F5, F7)

- [ ] **É8. Client wger** — `data/remote/WgerApi.kt` (`exerciseinfo/?category=&limit=20&offset=`, `exerciseinfo/{id}/`), DTOs `data/remote/dto/` (champs optionnels), `Json { ignoreUnknownKeys = true }`, timeouts OkHttp, mapper `toModel()` : traduction FR (12) sinon EN (2), HTML nettoyé, image = `thumbnails.medium` ou `null`, muscles `name_en` sinon `name` ; `model/Exercice.kt` ; `model/CategorieCombat.kt` (liste fixe 10/12/15/9/13 avec libellé `@StringRes`).
- Tests : parsing d'un petit JSON réel copié dans `app/src/test/resources/` (FR présent, FR absent → EN, pas d'image, champ manquant → ignoré sans crash).
- Tester : test unitaire vert ; (optionnel) Logcat avec un appel temporaire.

- [ ] **É9. Cache + écran Prépa physique** — `ExerciceCacheEntity` + DAO (recherche `LIKE` sur le nom, filtre catégorie), `ExerciceRepository` + `Default…` : **Room = source de vérité**, l'API remplit le cache page par page ; erreurs réseau converties en résultat affichable. `ui/prepa/` : puces de catégories, champ de recherche (filtre le cache), liste avec miniature Coil + image de remplacement, bouton « Charger plus », bandeau « Hors-ligne » si erreur réseau avec cache, sinon message + Réessayer.
- Tests : repository avec fausse API (succès → cache rempli ; IOException → cache conservé + indicateur hors-ligne) ; VM recherche → liste filtrée.
- Tester : parcourir les catégories, charger plus, rechercher ; **mode avion** puis relancer → cache affiché + bandeau ; cache vide + mode avion → Réessayer.

- [ ] **É10. Détail d'un exercice** — `ui/detailexercice/` (via `exerciceId`) : image (Coil, remplacement), description, catégorie, muscles, matériel ; recharge `exerciseinfo/{id}` et met le cache à jour, repli sur le cache hors-ligne.
- Tester : ouvrir plusieurs exercices (avec / sans image, sans FR), mode avion sur un exercice déjà vu, tablette.

- [ ] **É11. Ajouter / retirer un exercice d'une séance (F5)** — Bouton « Ajouter à une séance » → dialogue (choix de la séance, séries, répétitions, charge optionnelle, validation) → enregistrement `ExerciceDeSeanceEntity` → navigation vers Détail séance (`seanceId`). Dans Détail séance : liste des exercices + retirer.
- Tests VM : séries ≤ 0 → erreur ; ajout valide → événement de navigation.
- Tester : ajouter 2 exercices à une séance, en retirer un, supprimer la séance (cascade : exercices supprimés, vérifier dans Database Inspector).

### Bloc 5 — Favoris (F6)

- [ ] **É12. Favoris** — `FavoriEntity` (clé `utilisateurId` + `exerciceId`), DAO, `FavoriRepository` + `Default…`, étoile ⭐ dans Détail exercice et dans la liste Prépa, écran `ui/favoris/` (onglet de la barre du bas, état vide avec action « Parcourir la prépa physique »).
- Tests : repository (bascule ajout/retrait, isolé par utilisateur) ; VM favoris.
- Tester : mettre 3 favoris, en retirer un, changer de compte, mode avion → favoris toujours visibles.

### Bloc 6 — Erreurs et finitions

- [ ] **É13. Passe « erreurs »** — Reprendre le tableau SPEC §8 ligne par ligne et cocher chaque cas sur l'émulateur (timeout simulé, JSON inattendu, rotation sur chaque écran, retour arrière, listes vides). Vérifier : aucun texte en dur (recherche `Text("`), aucun `!!`, chaque écran de données a Loading/Success/Error + Réessayer.
- [ ] **É14. Tablette + nettoyage** — Mise en page adaptative (largeur max des contenus, grille ou liste + détail si le temps le permet), icône et nom d'app, README / documentation technique (sujet, archi, bibliothèques, API, difficultés).
- Tester : émulateur tablette (paysage et portrait), `.\gradlew.bat assembleDebug testDebugUnitTest` complet.

### Bonus (seulement si É1–É14 sans bug)
Minuteur de rounds · Statistiques par discipline · Tests d'interface Compose · CI GitHub Actions.

## Reproduire les mesures wger

Dans un navigateur : https://wger.de/api/v2/exerciseinfo/?category=10&limit=2
