# Journal de bord — Projet Android

Projet : TP_dev_android · Auteur : Nico · Rendu : janvier 2027
Architecture : MVVM + UDF (Compose → ViewModel → Repository → Retrofit / Room / DataStore)

<!-- entrées : la plus récente en haut -->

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
