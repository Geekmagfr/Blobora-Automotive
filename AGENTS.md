# AGENTS.md — Instructions pour ChatGPT, Codex et agents compatibles

Avant toute intervention, lire [AI_WORKFLOW.md](AI_WORKFLOW.md), [CURRENT_SPRINT.md](CURRENT_SPRINT.md), le [cahier des charges](CAHIER_DES_CHARGES.md) et la roadmap du composant visé.

Les règles communes d'architecture, de sécurité, de tests, de Git et de progression sont définies dans `AI_WORKFLOW.md`. Ce fichier ne les duplique pas.

- Claude Code est l'agent de développement principal par défaut. N'intervenez que sur demande explicite ou pour une revue/contre-expertise demandée.
- Ne commencez qu'une tâche inscrite dans `CURRENT_SPRINT.md`. Toute autre tâche nécessite l'accord explicite d'Eric.
- Une tâche à la fois ; une branche et une PR par tâche ; aucun commit direct sur `main`.
- Ne fusionnez jamais une PR sans demande explicite.
- Distinguez spécification, implémentation, tests automatisés, validation sur matériel et fusion.
- N'inventez aucun résultat de test, aucune donnée véhicule, aucun brochage ni aucune compatibilité.
- Préservez les contraintes VAN-first / OBD-II complémentaire / CAN-ready, la lecture seule et l'indépendance du Core vis-à-vis de la Peugeot 307.
- Si une exigence est ambiguë ou contradictoire, arrêtez-vous et demandez une décision au propriétaire du projet.
