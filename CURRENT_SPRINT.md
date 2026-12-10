# CURRENT_SPRINT.md — Sprint actif

**Ouverture :** 2026-12-07  
**Objectif :** poser le premier contrat Vehicle API exécutable, puis démarrer le simulateur et le diagnostic Android sur une base commune, sans engager prématurément l'intégration sur la Peugeot.

## Règles du sprint

- 3 à 6 tâches maximum ; chaque tâche a un identifiant, une branche, ses dépendances, les fichiers prévus et des critères « fini quand ».
- Claude travaille en priorité, une tâche à la fois.
- Une tâche absente de ce fichier ne démarre pas sans accord explicite d'Eric. Ne jamais enchaîner automatiquement sur la tâche suivante.
- Au démarrage, passer la tâche à ◐ ici et dans sa roadmap de composant.
- À la fin, les critères doivent refléter les tests réellement exécutés. La tâche passe ☑ dans sa roadmap et dans la roadmap maître uniquement après fusion de la PR ; elle est ensuite retirée de ce fichier et archivée dans `ACCEPTANCE_TESTS.md`.
- Une tâche bloquée porte [!] et la raison précise. Une dépendance normale est notée « Dépend de : … ».
- Ne pas coder une intégration véhicule réelle avant validation du banc, du matériel, du câblage et des règles de sécurité.

---

## CORE-03 — Vehicle Data Hub et arbitrage multi-sources · ◐

**Branche :** `core-03-vehicle-data-hub`

**Dépend de :** CORE-01 ☑, CORE-02 ☑ (PR #30 fusionnée, CI verte). Reprise CORE-03 explicitement demandée par Eric le 10/12/2026.

**Fichiers prévus**
- Référence hors véhicule sous `apps/core/datahub`, documentation Vehicle API et tests dédiés.
- Mise à jour du sprint, des roadmaps et du changelog.

**Fini quand**
- [x] Conservation indépendante de la dernière observation par profil, signal et fournisseur ; lot strictement validé de manière atomique.
- [x] Fraîcheur recalculée à la lecture selon `observedAt`/`receivedAt` et `ttlMs`, avec états courant, périmé, indisponible et inconnu.
- [x] Arbitrage configurable par profil et signal, conflits traçables, aucune moyenne ni valeur périmée présentée comme courante.
- [x] Tests locaux dédiés exécutés (7 réussis) et documentation des limites ; aucune intégration matérielle.
- [x] CI complète verte (workflow Vehicle API contract sur la PR #31) ; portage natif hors lot.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

