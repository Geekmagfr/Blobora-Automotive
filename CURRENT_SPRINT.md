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

## CORE-07 — Extension Manager et cycle de vie · ◐

**Branche :** `core-07-extension-manager`

**Dépend de :** CORE-04 ☑, CORE-05 ☑ (PR #32 et #33 fusionnées, CI verte). Démarrage autorisé par Eric après fusion de CORE-05 le 10/12/2026.

**Fichiers prévus**
- Référence hôte sous `apps/core/extensions`, tests Python et documentation.
- Mise à jour du sprint, des roadmaps, des critères d'acceptation et du changelog.

**Fini quand**
- [ ] Le manifeste strict valide identité, versions, licence, prérequis et permissions sans accepter d'identifiants inconnus.
- [ ] L'activation exige des prérequis compatibles et des permissions explicitement approuvées ; refus par défaut et écritures véhicule toujours désactivées.
- [ ] Les transitions enregistrée, activée, désactivée et supprimée sont explicites, cohérentes et testées, y compris les refus et révocations.
- [ ] Aucune extension n'est chargée ni exécutée sans adaptateur de runtime de confiance ; ce prototype ne prétend pas fournir une sandbox OS.
- [x] Tests locaux dédiés (11) et documentation exécutés ; aucune intégration Android ni exécution d'extension réelle n'est revendiquée. Suite Python complète : 81 tests réussis.
- [x] CI complète verte (PR #34, workflow Vehicle API contract) ; l'isolation OS et l'intégration Android restent hors lot.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

