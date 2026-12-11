# CURRENT_SPRINT.md — CLD-02 en cours

**Ouverture :** 2026-12-07  
**État :** CLD-01 fusionné le 10/12/2026 ; CLD-02 démarré le 11/12/2026.

## Règles du sprint

- 3 à 6 tâches maximum ; chaque tâche a un identifiant, une branche, ses dépendances, les fichiers prévus et des critères « fini quand ».
- Claude travaille en priorité, une tâche à la fois.
- Une tâche absente de ce fichier ne démarre pas sans accord explicite d'Eric. Ne jamais enchaîner automatiquement sur la tâche suivante.
- Au démarrage, passer la tâche à ◐ ici et dans sa roadmap de composant.
- À la fin, les critères doivent refléter les tests réellement exécutés. La tâche passe ☑ dans sa roadmap et dans la roadmap maître uniquement après fusion de la PR ; elle est ensuite retirée de ce fichier et archivée dans `ACCEPTANCE_TESTS.md`.
- Une tâche bloquée porte [!] et la raison précise. Une dépendance normale est notée « Dépend de : … ».
- Ne pas coder une intégration véhicule réelle avant validation du banc, du matériel, du câblage et des règles de sécurité.

---

## État

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts. CLD-01 est fusionné (PR #39) et ses critères sont archivés ; CI PR et CI post-fusion verts. CLD-02 est autorisé par Eric et démarre sur une branche dédiée dans Automotive et Portal.

---

## Prochaine planification

### CLD-02 — Intégration à Blobora Portal et première maquette · ◐

- **Branche Automotive :** `cld-02-cloud-portal`
- **Branche Portal :** `cld-02-portal-integration`
- **Dépend de :** CLD-01 ☑ (modèle d'accès documenté ; aucune implémentation d'accès véhicule)
- **Fichiers prévus :** module Portal `src/Modules/Cloud/`, documentation Portal `modules/cloud/`, `docs/components/cloud/`, `CURRENT_SPRINT.md`, `ROADMAP.md`, `CHANGELOG.md`, tests d'accès et de parcours.
- **Fini quand :** module Portal privé intégré ; icône autoradio et page Hello World ; ouverture/retour du Mode Autoradio ; accès protégé côté serveur ; aide en ligne ; tests Portal passés ; aucune donnée véhicule ou intégration réelle exposée.

Les autres tâches des roadmaps composants restent hors sprint. Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé.

