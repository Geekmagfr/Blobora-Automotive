# CURRENT_SPRINT.md — CLD-01 Cloud

**Ouverture :** 2026-12-07  
**État :** CLD-01 en cours depuis le 10/12/2026.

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

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts.

---

## Prochaine planification

### CLD-01 — Accès privé, identité et rôles

- **Branche :** `docs/cld-01-cloud-access-model`
- **Dépend de :** aucune ; suit les règles d'identité du Blobora Portal et les frontières Core existantes.
- **Fichiers prévus :** `docs/components/cloud/ACCESS_CONTROL.md`, `docs/components/cloud/README.md`, `docs/components/cloud/ROADMAP.md`, `CURRENT_SPRINT.md`
- **Fini quand :** identité et session Portal sans compte parallèle ; accès privé ; rôles et permissions par véhicule définis ; séparation des données et révocation décrites ; limites d'implémentation et vérifications ultérieures documentées.

Aucune intégration véhicule réelle ni commande de bus n'est autorisée par ce sprint.

