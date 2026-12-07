# INFRA-AI — Outillage local pour le développement assisté

**Statut :** A1 en cours de réalisation  
**Périmètre :** outillage transversal, indépendant des jalons produit CORE, LCH, CMP, CLD, BBX et SIM.

## Objectif

Déporter vers l'environnement local les opérations déterministes, répétitives et vérifiables afin de réduire le contexte transmis à Claude Code et ChatGPT, sans réduire la qualité du raisonnement, du code, des tests ou des revues.

Les assistants restent responsables de l'architecture, des décisions, de la conception, de l'analyse des anomalies et des changements non déterministes. Les outils locaux exécutent les contrôles reproductibles et renvoient des rapports compacts, sourcés et vérifiables.

## Principes

- Ne jamais remplacer une analyse d'architecture par un simple contrôle automatique.
- Ne jamais réduire ou omettre les tests pour économiser des tokens.
- Les outils locaux ne modifient pas les sources métier ou les contrats sans commande explicite.
- Toute sortie générée est reproductible et conservée sous \`.local/\`, jamais commitée.
- Les rapports distinguent erreur, avertissement, information et limite de couverture.
- Les outils utilisent en priorité la bibliothèque standard Python et restent compatibles Python 3.11+.
- Chaque outil possède des tests automatisés et une documentation de ses limites.
- Les données véhicule réelles, secrets, identifiants et journaux privés ne sont jamais collectés dans un rapport par défaut.

## Phases

| Phase | Objet | État |
|---|---|---|
| A0 | Socle, règles, inventaire local du dépôt et tests | ✓ Fusionnée |
| A1 | CLI commune, rapports JSON/Markdown et validation documentaire | ◐ En revue |
| A2 | Contrats Vehicle API, JSON Schema, fixtures et cohérence des profils | ☐ Planifiée |
| A3 | Simulateur : validation des scénarios, replay, exports et tests déterministes | ☐ Planifiée |
| A4 | Android/Launcher : contrôles de configuration, build, tests et rapports ciblés | ☐ Planifiée |
| A5 | CI GitHub Actions, contrôles de PR et rapports synthétiques | ☐ Planifiée |

Les phases A2 à A4 seront adaptées à l'état réel du code lorsqu'elles seront engagées. Aucun framework, langage ou outil de build n'est imposé avant inspection des composants.

## A0 — critères de sortie

- [x] Règles d'outillage local documentées.
- [x] Répertoire \`.local/\` ignoré par Git.
- [x] Inventaire local du dépôt disponible sans dépendance externe.
- [x] Inventaire déterministe, compact et non destructif.
- [x] Tests unitaires de l'inventaire.
- [x] Commandes et limites documentées.
- [x] Aucun changement dans les tâches produit ni validation artificielle d'un jalon.

## A1 — CLI et documentation

- [x] Entrée CLI unique et stable (\`cli.py\`) avec sous-commandes.
- [x] Résumé Markdown court par défaut et JSON détaillé sur demande.
- [x] Rapports écrits uniquement dans \`.local/\`.
- [x] Validation des liens Markdown internes, références et ancres.
- [x] Codes de sortie stables pour intégration ultérieure à la CI.
- [x] Tests unitaires couvrant liens valides, liens cassés, ancres, code et références.
- [ ] Exécution des tests sur macOS et revue des rapports par le propriétaire.

## A2 — contrats et données véhicule

- Valider les contrats versionnés et leurs exemples.
- Détecter les champs obligatoires absents, unités incohérentes et valeurs impossibles selon les schémas.
- Contrôler les références entre Vehicle API, profils véhicule, fournisseurs et signaux.
- Vérifier que les fixtures synthétiques sont explicitement marquées.
- Ne jamais inférer un brochage, un PID, un mapping VAN/CAN ou une compatibilité véhicule.

## A3 — simulateur

- Valider les scénarios et leur séquencement.
- Vérifier import/export, déterminisme et compatibilité avec les contrats.
- Lancer les tests unitaires et d'intégration ciblés.
- Produire des rapports de couverture fonctionnelle des scénarios.
- Garder les données simulées distinctes des données réelles.

## A4 — Android et composants

- Détecter les outils réellement requis par les projets.
- Encapsuler les commandes Gradle/Android SDK uniquement si ces technologies sont retenues.
- Exécuter lint, tests, builds et contrôles de ressources selon le composant touché.
- Produire des rapports compacts ; ne pas prétendre qu'un émulateur valide un autoradio ou un véhicule.

## A5 — CI

- Réutiliser exactement les commandes locales.
- Exécuter les contrôles adaptés aux fichiers modifiés.
- Publier des rapports utiles sans exposer de secrets ni de données véhicule privées.
- Ne pas rendre les contrôles coûteux obligatoires à chaque changement documentaire si leur portée ne le justifie pas.

## Règle de progression

Une phase n'est validée qu'après exécution réelle des tests, revue des sorties et validation explicite du propriétaire. La présence d'un outil ou d'une documentation ne suffit pas.
