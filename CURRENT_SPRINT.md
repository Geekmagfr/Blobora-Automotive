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

## CORE-02 — Interfaces DataProvider et cycle de vie · ◐

**Branche :** `core-02-dataprovider`  
**Dépend de :** CORE-01 ☑. Reprise autorisée par Eric le 10/12/2026 après fusion #27.

**Fichiers prévus**
- Référence hors véhicule sous apps/core/dataprovider, tests de cycle de vie, documentation Vehicle API.

**Fini quand**
- [x] Connexion, découverte, lecture sémantique bornée et déconnexion avec état explicite.
- [x] Validation atomique, erreurs sans données brutes, nettoyage et reconnexion.
- [x] Tests locaux de référence exécutés (7 réussis).
- [ ] CI complète verte ; portage natif et matériel hors lot.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

