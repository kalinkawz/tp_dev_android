#!/usr/bin/env bash
# Hook "Stop" : avant que Claude rende la main, vérifie que JOURNAL.md a été mis à jour
# si du code ou de la config Gradle a changé depuis le dernier commit.
input=$(cat)

# Si Claude continue déjà à cause de ce hook, on ne bloque pas une 2e fois (évite une boucle).
if echo "$input" | grep -q '"stop_hook_active": *true'; then
  exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
changes=$(git status --porcelain -uall 2>/dev/null) || exit 0
[ -z "$changes" ] && exit 0

code_changed=$(echo "$changes" | grep -E '\.(kt|kts|toml|xml)"?$')
journal_changed=$(echo "$changes" | grep 'JOURNAL.md')

if [ -n "$code_changed" ] && [ -z "$journal_changed" ]; then
  echo '{"decision": "block", "reason": "Du code a change depuis le dernier commit mais JOURNAL.md est intact. Ajoute une entree en haut de JOURNAL.md au format decrit dans CLAUDE.md (resultats de tests reels uniquement), puis termine."}'
fi
exit 0
