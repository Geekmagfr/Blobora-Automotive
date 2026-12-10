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

## CORE-04 — Permissions et frontière de sécurité · ◐

**Branche :** `core-04-permissions-security`

**Dépend de :** CORE-01 ☑, CORE-03 ☑ (PR #31 fusionnée, CI verte). Démarrage autorisé par Eric le 10/12/2026.

**Fichiers prévus**
- Référence hôte sous `apps/core/security`, documentation Vehicle API et critères d'acceptation.
- Mise à jour du sprint, des roadmaps et du changelog.

**Fini quand**
- [x] Catalogue fermé de permissions et refus par défaut pour chaque extension.
- [x] Les extensions ne peuvent recevoir que les permissions qu'elles ont demandées et qui leur ont été explicitement accordées.
- [x] `vehicle.write`, `obd.write` et `can.write` restent refusées ; l'accès véhicule exposé est sémantique et médiatisé, sans bus brut.
- [x] Tests locaux dédiés (7) et documentation des limites ; le contrôle de permission ne prétend pas isoler le processus d'une extension. Suite Python complète : 62 tests réussis.
- [x] CI complète verte (PR #32, workflow Vehicle API contract) ; sandbox OS et intégration Android hors lot.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

