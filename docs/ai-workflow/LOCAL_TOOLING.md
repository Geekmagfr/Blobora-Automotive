# Outillage local et répartition IA / scripts

## Pourquoi déporter des tâches ?

Le contexte envoyé à un assistant doit contenir les décisions, les exigences et les résultats utiles, pas des listings volumineux ni des vérifications mécaniques que l'ordinateur peut refaire exactement.

Le but est de réduire les tokens consommés sans dégrader la qualité. Les tests, les contrôles de sécurité, la revue du code et l'analyse des cas limites restent obligatoires.

## Répartition des responsabilités

| Travail | Assistant IA | Outil local |
|---|---|---|
| Vision produit, architecture et arbitrages | Responsable | Fournit des mesures et constats |
| Analyse des besoins et conception des contrats | Responsable | Valide mécaniquement les schémas |
| Implémentation et refactoring | Responsable | Exécute les commandes et tests |
| Recherche de causes complexes | Analyse et décide | Reproduit, collecte et réduit les traces |
| Inventaire du dépôt | Interprète le résultat | Parcourt et classe les fichiers |
| Liens Markdown et cohérence simple | Traite les anomalies | Détecte les erreurs reproductibles |
| Tests, lint et build | Interprète les échecs | Exécute localement |
| Validation véhicule réel | Prépare et analyse | Ne peut pas la simuler |

## Règle de transmission du contexte

Pour une tâche, l'assistant reçoit :
1. l'identifiant et les critères d'acceptation ;
2. les documents de référence strictement nécessaires ;
3. le résumé de l'état Git et les fichiers concernés ;
4. le rapport local ciblé ;
5. les erreurs et extraits pertinents, pas la totalité des logs.

Après exécution locale, transmettre un résumé comprenant la commande, le statut, les compteurs, les anomalies et le chemin du rapport. Ne transmettre un extrait de log que s'il est nécessaire au diagnostic.

## Stockage local

- Tous les rapports et caches sont placés sous `.local/`.
- `.local/` est ignoré par Git et ne doit jamais être ajouté à une PR.
- Ne pas y stocker de clés, tokens, mots de passe ou dumps contenant des données personnelles.
- Les outils doivent refuser une sortie qui résout en dehors de `.local/`.
- Les données générées sont supprimables et reproductibles.

## Conventions des outils

- Python 3.11+ ; bibliothèque standard en priorité.
- Chemins relatifs à la racine du dépôt.
- Aucun accès réseau implicite.
- Aucune modification des fichiers source par défaut.
- Sorties stables et triées pour faciliter les comparaisons.
- Une erreur d'outil doit être distincte d'une anomalie détectée dans le dépôt.
- Chaque commande doit documenter son périmètre, ses exclusions et ses limites.

## A0 disponible

```bash
python3 scripts/ai-tools/inventory.py
python3 scripts/ai-tools/inventory.py --format json
python3 scripts/ai-tools/inventory.py --format json --output .local/reports/inventory.json
python3 -m unittest discover -s scripts/ai-tools/tests -v
```

Le format Markdown est le résumé destiné à une lecture humaine et au contexte IA. Le JSON contient l'inventaire détaillé exploitable par les phases suivantes.

## Limites

L'inventaire décrit les fichiers présents dans le checkout courant. Il ne prouve ni la qualité du code, ni la complétude d'une fonctionnalité, ni la validité d'une documentation. Les répertoires exclus sont explicitement listés dans le script.
