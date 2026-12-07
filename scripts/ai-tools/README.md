# Outils locaux pour le workflow IA

Les scripts de ce répertoire automatisent les tâches déterministes du dépôt. Ils ne remplacent ni les décisions d'architecture, ni la revue, ni les tests fonctionnels.

## Prérequis

- Python 3.11 ou supérieur.
- Aucune dépendance tierce pour A0.

## Inventaire A0

Depuis la racine du dépôt :

```bash
python3 scripts/ai-tools/inventory.py
python3 scripts/ai-tools/inventory.py --format json
python3 scripts/ai-tools/inventory.py --format json --output .local/reports/inventory.json
```

Options :
- `--root PATH` : racine du dépôt à inventorier (par défaut, racine déduite de l'emplacement du script).
- `--format markdown|json` : format de sortie (Markdown par défaut).
- `--output PATH` : écrit le rapport sous `.local/`. Sans cette option, le rapport est envoyé sur la sortie standard.

Le rapport Markdown donne un résumé compact, les catégories de fichiers et les documents d'entrée utiles. Le JSON conserve la liste détaillée des chemins et tailles.

## Tests

```bash
python3 -m unittest discover -s scripts/ai-tools/tests -v
```

## Sécurité et limites

- Lecture seule : aucun fichier source n'est modifié.
- Aucun accès réseau.
- Les répertoires `.git`, `.local`, environnements virtuels, caches et dépendances installées sont exclus.
- Les rapports écrits sont limités à `.local/` après résolution des chemins.
- Les fichiers binaires sont inventoriés par nom et taille, jamais lus.
- L'inventaire ne valide pas le contenu des fichiers.
