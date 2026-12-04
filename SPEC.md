# SPEC.md — Fightory

> Fiche projet du TP « Développement mobile Android » (I5, 2026-2027), sujet libre (option A).
> **Sujet présenté et validé par l'enseignant le 04/12/2026.**
> Ce fichier décrit **quoi** construire. Le **comment** (ordre des étapes) ira dans PLAN.md.
> Toute modification du périmètre doit être notée ici et dans JOURNAL.md.

## 1. Le problème

Un pratiquant de sport de combat n'a pas d'outil simple pour noter ses entraînements et sa préparation physique, ni pour voir sa progression :

- ses notes sont éparpillées (carnet papier, notes du téléphone, messages) ;
- les applis de musculation ne connaissent ni les rounds, ni le sparring, ni les disciplines de combat ;
- il est difficile de voir sa régularité et ce qu'on a vraiment travaillé.

**Fightory** est un carnet d'entraînement pour les sports de combat (MMA, kickboxing, muay thaï, karaté, boxe), avec un catalogue d'exercices de préparation physique adaptés au combat.

## 2. Le public cible

- Pratiquants amateurs de sports de combat, du débutant au compétiteur amateur.
- 1 à 5 entraînements par semaine, souvent complétés par de la préparation physique.
- Usage : juste après la séance, au vestiaire, sur téléphone. Aussi utilisable sur tablette.

## 3. Les fonctionnalités

### Indispensables (le TP est validé avec elles)

| # | Fonctionnalité | Détail |
|---|----------------|--------|
| F1 | Compte utilisateur | Inscription, connexion, déconnexion. Comptes stockés **sur le téléphone** (pas de serveur). Chaque utilisateur ne voit que ses données. |
| F2 | Journal des séances | Créer, lister, consulter, supprimer une séance : discipline, type (technique, sparring, prépa physique), date, durée, nombre de rounds, intensité (1 à 5), notes. |
| F3 | Prépa physique | Catalogue d'exercices venant de l'API wger, filtré « combat », avec recherche par nom et filtre par catégorie/muscle. |
| F4 | Détail d'un exercice | Description, image, muscles ciblés, matériel. |
| F5 | Exercices dans une séance | Ajouter un exercice wger à une de ses séances avec séries, répétitions, charge. Le retirer. |
| F6 | Favoris | Ajouter / retirer un exercice des favoris, voir la liste de ses favoris. |
| F7 | Hors-ligne | Séances, favoris et exercices déjà consultés restent lisibles sans réseau. |

### Bonus (seulement si F1 à F7 sont finies et sans bug)

- Minuteur de rounds (durée du round, repos, nombre de rounds).
- Statistiques par discipline (heures par semaine, nombre de séances).
- Tests d'interface, README, CI GitHub Actions.

### Hors périmètre (on ne le fait pas)

- Comptes en ligne, synchronisation entre téléphones, serveur à nous (Firebase…).
- Suivi GPS, montre connectée, vidéos de techniques.
- Réseau social, partage, classement.

## 4. Les écrans (7)

| Écran | Contenu | Actions |
|-------|---------|---------|
| **Connexion** | Email, mot de passe | Se connecter, aller à Inscription |
| **Inscription** | Nom, email, mot de passe, confirmation | Créer le compte (connecte automatiquement) |
| **Mes séances** (accueil) | Liste des séances de l'utilisateur, la plus récente en haut | Ouvrir une séance, bouton + (nouvelle séance), supprimer, se déconnecter |
| **Nouvelle séance** | Formulaire F2 | Enregistrer, annuler |
| **Détail d'une séance** | Infos de la séance + exercices ajoutés | Retirer un exercice, supprimer la séance, aller vers Prépa physique |
| **Prépa physique** | Liste des exercices wger filtrés combat, recherche, filtres, onglet Favoris | Ouvrir un exercice, mettre en favori |
| **Détail d'un exercice** | F4 | Favori ⭐, « Ajouter à une séance » (choix de la séance + séries/répétitions/charge) |

Barre de navigation en bas une fois connecté : **Séances · Prépa physique · Favoris**.
Mise en page adaptative : une colonne sur téléphone, liste + détail côte à côte sur tablette si le temps le permet (au minimum : rien de coupé ni d'étiré sur tablette).

## 5. Navigation et informations transmises

| De | Vers | Information transmise |
|----|------|-----------------------|
| Connexion | Inscription | aucune |
| Connexion / Inscription | Mes séances | aucune dans la route : l'**id utilisateur** est gardé dans la session (DataStore) |
| Mes séances | Nouvelle séance | aucune |
| Nouvelle séance | Mes séances | retour arrière après enregistrement |
| Mes séances | Détail d'une séance | **`seanceId: Long`** (argument de route) |
| Prépa physique / Favoris | Détail d'un exercice | **`exerciceId: Int`** (id wger, argument de route) |
| Détail d'un exercice | Détail d'une séance | **`seanceId`** de la séance choisie, après l'ajout |
| Toute page connectée | Connexion | déconnexion : session effacée, pile de navigation vidée |

Règle du projet (CLAUDE.md) : on passe un **id**, jamais un objet entier ; l'écran de détail recharge l'objet via son ViewModel.
Au démarrage : si une session existe → Mes séances, sinon → Connexion.

## 6. Source de données externe : API wger

- **wger** (https://wger.de/api/v2/) : base d'exercices open source. Les endpoints publics (liste des exercices…) sont lisibles **sans clé et sans authentification** (doc : https://wger.readthedocs.io/en/latest/api/api.html).
- Pagination : 20 éléments par défaut, `?limit=` et `?offset=`, réponse avec `count`, `next`, `previous`.
- Filtres : `?<champ>=<valeur>`, une seule valeur par champ.
- Ce qu'elle apporte : tout le contenu du catalogue (nom, description, images, muscles, matériel, catégorie). Sans elle, la partie Prépa physique est vide.
- **Le filtre « combat » est fait par l'appli** (wger n'a pas cette catégorie) : une liste fixe de catégories/muscles utiles (abdos/gainage, épaules, jambes, cardio, dos) définie dans le code.
- **Vérifié le 04/12/2026** (requêtes réelles, détail dans PLAN.md) :
  - endpoint **`exerciseinfo/`** (liste, filtres `?category=` / `?muscles=`) et **`exerciseinfo/{id}/`** (détail, 404 si inconnu) : regroupe catégorie, muscles, matériel, images et traductions ;
  - langue : **français = 12**, anglais = 2 (≈ 73 % des exercices ont une traduction FR, tous ont l'anglais) ;
  - images : URL absolues png/jpg/webp avec miniatures 200×200 et 400×400, mais seulement ≈ 25 % des exercices en ont ;
  - descriptions en HTML (à nettoyer) ; temps de réponse 0,1–0,25 s pour 20 exercices (≈ 7 Ko par exercice) ;
  - catégories retenues pour le filtre « combat » : Abs 10, Back 12, Cardio 15, Legs 9, Shoulders 13 (≈ 700 exercices).
- **Recherche par nom** : l'endpoint `exercise/search/` de wger n'existe plus (404). Décision du 04/12 : le catalogue est chargé **par pages de 20** (bouton « Charger plus ») et mis en cache Room ; la recherche filtre **le cache Room** (elle ne trouve que les exercices déjà chargés).
- Bibliothèques : **Retrofit** + **kotlinx.serialization** (JSON), **Coil** (images). Versions vérifiées avant ajout (règle CLAUDE.md).

## 7. Données locales

### Room (base `fightory.db`)

| Table (Entity) | Champs | Pourquoi |
|----------------|--------|----------|
| `UtilisateurEntity` | `id` (auto), `nom`, `email` (unique), `motDePasseHash`, `sel` | Les comptes de l'appli |
| `SeanceEntity` | `id` (auto), `utilisateurId` → Utilisateur, `discipline`, `type`, `date`, `dureeMin`, `rounds`, `intensite`, `notes` | Le journal de chaque utilisateur |
| `ExerciceDeSeanceEntity` | `id` (auto), `seanceId` → Seance (suppression en cascade), `exerciceId` (wger), `nomExercice`, `series`, `repetitions`, `chargeKg` (optionnel) | Une séance contient plusieurs exercices |
| `FavoriEntity` | clé (`utilisateurId`, `exerciceId`), `nom`, `imageUrl` | Les favoris de chaque utilisateur |
| `ExerciceCacheEntity` | `id` (wger), `nom`, `description` (texte nettoyé), `categorie`, `muscles`, `imageUrl`, `majLe` | Copie de l'API pour le hors-ligne |

- Les DAO renvoient des `Flow` (lecture) et des fonctions `suspend` (écriture).
- Room est utile : les données survivent à la fermeture de l'appli, restent lisibles sans réseau, et la relation séance → exercices est une vraie donnée métier.

### DataStore

- `utilisateurConnecteId` : qui est connecté (session). Petit réglage → DataStore (règle CLAUDE.md).

### Sécurité du mot de passe

- Jamais stocké en clair : haché avec un sel aléatoire (`MessageDigest` SHA-256 de la bibliothèque standard, suffisant pour un TP ; limite notée dans la doc technique).

## 8. Gestion des erreurs

| Cas | Comportement attendu |
|-----|----------------------|
| Pas de réseau à l'ouverture de Prépa physique | Afficher le cache Room + bandeau « Hors-ligne » ; si cache vide : message + bouton **Réessayer** |
| API lente / timeout / erreur serveur (5xx) | État Erreur avec message clair + **Réessayer**, jamais de crash |
| Réponse inattendue (JSON invalide, champ manquant) | Exercice ignoré ou état Erreur, jamais de crash |
| Exercice sans traduction française | Afficher la version anglaise |
| Image absente ou qui ne charge pas | Image de remplacement |
| Identifiants incorrects | Message « Email ou mot de passe incorrect » (sans dire lequel) |
| Email déjà utilisé à l'inscription | Message sous le champ |
| Formulaire invalide (champ vide, durée ≤ 0, rounds < 0, intensité hors 1-5, mots de passe différents, email mal formé) | Erreur sous le champ, bouton Enregistrer désactivé |
| Listes vides (aucune séance, aucun favori, aucun résultat de recherche) | Message d'état vide avec une action (« Ajoute ta première séance ») |
| Séance supprimée pendant qu'on l'affiche / id introuvable | Message + retour à la liste |
| Rotation d'écran / retour arrière | Aucun état perdu (état dans le ViewModel) |

Chaque écran qui charge des données a un `UiState` Loading / Success / Error (règle CLAUDE.md). Tous les messages sont dans `strings.xml`.

## 9. Architecture et choix techniques

- Kotlin + Jetpack Compose (Material 3), minSdk 28 (Android 9).
- **MVVM + UDF** (cours, slide 51) : Compose → ViewModel (StateFlow) → Repository → Retrofit / Room / DataStore. Anti-patterns interdits : slide 55.
- Repositories : `AuthRepository`, `SeanceRepository`, `ExerciceRepository` (réseau + cache), `FavoriRepository`.
- Navigation Compose, un seul `NavHost`. Injection manuelle via `AppContainer`. Détails et arborescence : CLAUDE.md.
- Tests unitaires : au moins un test par ViewModel (événement → état) et des tests du Repository avec de faux DAO/API.

## 10. Difficultés et risques anticipés

| Difficulté | Réponse prévue |
|------------|----------------|
| Débutant en Kotlin/Compose | Une étape par conversation, chaque étape compile et se teste, explications reliées au cours |
| Connexion : sécurité et session | Hash + sel, session DataStore, écran de démarrage qui choisit la destination |
| Relation séance ↔ exercices dans Room | Clé étrangère + `@Relation` ou requête dédiée, construites pas à pas |
| Données wger : HTML dans les descriptions, traductions FR partielles, pagination | Nettoyage du texte, repli sur l'anglais, chargement par pages |
| Hors-ligne | Room comme source de vérité, l'API rafraîchit le cache |
| Responsive tablette | Tester tôt sur un émulateur tablette |
| Délai (janvier 2027, en parallèle d'un travail) | Bonus seulement à la fin ; périmètre F1–F7 figé |

## 11. Conformité aux contraintes du sujet libre

| Contrainte du TP | Dans Fightory |
|------------------|---------------|
| Au moins 3 interfaces | 7 écrans |
| Navigation entre écrans | Navigation Compose + barre du bas |
| Information communiquée entre écrans | `seanceId`, `exerciceId` en argument de route |
| Au moins un appel API | wger (catalogue d'exercices) |
| Base Room utile | 5 tables : utilisateurs, séances, exercices de séance, favoris, cache |
| Interactions utilisateur | Connexion/inscription, formulaire de séance, favoris, recherche, filtres, ajout à une séance |
| Gestion des erreurs | Section 8 |
| Architecture cohérente | MVVM + UDF du cours |
| Android 9 minimum, responsive | minSdk 28, téléphone + tablette |

## 12. Livrables (rappel du sujet)

Code source compilable sur GitHub · documentation technique (sujet, fonctionnalités, architecture, bibliothèques, API, difficultés, améliorations) · lien GitHub envoyé par mail à l'enseignant.
