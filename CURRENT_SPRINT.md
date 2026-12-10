# CURRENT_SPRINT.md — Aucune tâche active

**Ouverture :** 2026-12-07  
**État :** LCH-02 fusionné le 10/12/2026 ; aucun nouveau chantier actif.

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

Le lot initial Core est terminé : CORE-01 à CORE-11 sont fusionnées et leurs critères sont archivés dans `ACCEPTANCE_TESTS.md`. Le CI post-fusion de CORE-08 est vert (PR #35). LCH-02 est fusionné (PR #37) ; la qualification Android API 28/36 et le CI post-fusion du contrat sont verts. Ses critères sont archivés dans `ACCEPTANCE_TESTS.md`.

---

## Prochaine planification

Les tâches restantes des roadmaps composants sont hors sprint et nécessitent une sélection explicite avant démarrage. Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

