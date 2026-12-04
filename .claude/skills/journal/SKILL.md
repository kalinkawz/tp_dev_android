---
name: journal
description: Rédige une nouvelle entrée de JOURNAL.md à partir des changements en cours. Utiliser quand Nico tape /journal, demande de mettre le journal à jour, ou à la fin d'une fonctionnalité.
---

# Mettre à jour le journal de bord

1. Lance `git status` et `git diff --stat` pour voir ce qui a changé depuis le dernier commit.
2. Relis la conversation pour retrouver l'objectif, les décisions prises et les erreurs rencontrées.
3. Ajoute UNE entrée juste sous la ligne `<!-- entrées : la plus récente en haut -->` de `JOURNAL.md`,
   au format exact donné dans `CLAUDE.md` (section « Journal de bord »). Date du jour au format AAAA-MM-JJ.
4. Section **Tests** : n'écris ✅ que pour une commande réellement lancée dans cette session et qui a réussi.
   Sinon écris « non lancé ». La vérification sur émulateur est toujours « à vérifier par Nico » tant qu'il ne l'a pas confirmée.
5. Section **Part de l'IA** : liste ce que tu as généré et 1 à 3 points que Nico doit relire et savoir expliquer.
6. Écris en français, phrases courtes, pas plus de 15 lignes par entrée.
7. Montre l'entrée à Nico et propose un message de commit qui la résume.
