# Outils locaux pour le workflow IA

Les scripts automatisent les tâches déterministes du dépôt. Ils ne remplacent ni les décisions d'architecture, ni la revue, ni les tests fonctionnels.

## Prérequis

- Python 3.11 ou supérieur.
- Aucune dépendance tierce : bibliothèque standard uniquement.

## CLI commune A1

Depuis la racine du dépôt :

\`\`\`bash
python3 scripts/ai-tools/cli.py --help
python3 scripts/ai-tools/cli.py inventory
python3 scripts/ai-tools/cli.py docs-check
python3 scripts/ai-tools/cli.py docs-check docs
python3 scripts/ai-tools/cli.py docs-check --format json
python3 scripts/ai-tools/cli.py docs-check --format json --output .local/reports/docs-check.json
\`\`\`

Sous-commandes :
- \`inventory\` : reprend l'inventaire A0 ; \`inventory.py\` reste utilisable directement.
- \`docs-check\` : contrôle les liens locaux des documents Markdown du dépôt, ou des chemins fournis.

Options : \`--root PATH\`, \`--format markdown|json\`, \`--output PATH\` (uniquement sous \`.local/\`).

Codes de sortie : \`0\` aucun problème ; \`1\` anomalies documentaires ; \`2\` erreur d'utilisation ou d'exécution.

## Contrôle documentaire

- Vérifie les liens relatifs vers les fichiers du dépôt et les fragments des fichiers Markdown.
- Prend en charge les liens inline et les références définies (\`[label][ref]\`).
- Calcule les ancres à partir des titres Markdown, des identifiants HTML et des titres dupliqués.
- Ignore les URL externes, les blocs de code et le code inline.
- Aucun accès réseau et aucune modification documentaire.

Limites : URL externes non vérifiées ; syntaxe Markdown imbriquée complexe et références sans définition non interprétées ; fragments des fichiers non Markdown ignorés ; calcul des ancres proche des règles GitHub, avec possibles différences liées aux extensions Markdown.

## Inventaire A0

\`\`\`bash
python3 scripts/ai-tools/inventory.py
python3 scripts/ai-tools/inventory.py --format json
python3 scripts/ai-tools/inventory.py --format json --output .local/reports/inventory.json
\`\`\`

## Tests

\`\`\`bash
python3 -m unittest discover -s scripts/ai-tools/tests -v
\`\`\`

## Sécurité générale

- Lecture seule : aucun fichier source n'est modifié ; aucun accès réseau.
- Les répertoires \`.git\`, \`.local\`, environnements virtuels, caches et dépendances installées sont exclus de l'inventaire.
- Les rapports écrits sont limités à \`.local/\` après résolution des chemins.
- Les fichiers binaires sont inventoriés par nom et taille, jamais lus.
