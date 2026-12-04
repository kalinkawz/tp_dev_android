# Journal de bord — Projet Android

Projet : TP_dev_android · Auteur : Nico · Rendu : janvier 2027
Architecture : MVVM + UDF (Compose → ViewModel → Repository → Retrofit / Room / DataStore)

<!-- entrées : la plus récente en haut -->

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
