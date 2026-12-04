# Journal de bord — Projet Android

Projet : TP_dev_android · Auteur : Nico · Rendu : janvier 2027
Architecture : MVVM + UDF (Compose → ViewModel → Repository → Retrofit / Room / DataStore)

<!-- entrées : la plus récente en haut -->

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
