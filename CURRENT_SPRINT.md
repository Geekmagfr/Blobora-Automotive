# CURRENT_SPRINT.md — LCH-02 Launcher

**Ouverture :** 2026-12-07  
**État :** LCH-02 en cours depuis le 10/12/2026.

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

Le lot initial Core est terminé : CORE-01 à CORE-11 sont fusionnées et leurs critères sont archivés dans `ACCEPTANCE_TESTS.md`. Le CI post-fusion de CORE-08 est vert (PR #35).

---

## Prochaine planification

### LCH-02 — Socle Launcher et démarrage

- **Branche :** `feature/lch-02-launcher-foundation`
- **Dépend de :** CORE-04 ☑, CORE-05 ☑
- **Fichiers prévus :** `apps/launcher/`, `apps/core/android-diagnostic/probe/build.sh`, `.github/workflows/android-diagnostic.yml`, `docs/components/launcher/ROADMAP.md`, `apps/launcher/README.md`, `CURRENT_SPRINT.md`, `ACCEPTANCE_TESTS.md`
- **Fini quand :** démarrage dans un profil léger conservateur après diagnostic local ; navigation de base et gestion visible des erreurs ; aucun accès véhicule/réseau ; build et tests CI Android applicables réussis ; limites matérielles distinguées.

