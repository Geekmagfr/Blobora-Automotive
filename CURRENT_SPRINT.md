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

## CORE-10 — Contrat et inspection de packs véhicule · ◐

**Branche :** `core-10-contrat-packs`  
**Dépend de :** CORE-01 ☑, SIM-04 ☑. Activé à la demande d'Eric le 10/12/2026, reprise ID-13/15.

**Fichiers prévus**
- Contrat JSON v1, exemple minimal, inspecteur hors ligne sans extraction et tests.
- Documentation et roadmaps.

**Fini quand**
- [x] Manifeste versionné, sections facultatives, identité minimale, taille, digest, licence et provenance.
- [x] Inspection non destructive avec limites, chemins exacts, refus des entrées inconnues, liens et doublons ; pas d'activation.
- [x] Fichier privé facultatif uniquement sur option explicite ; jamais affiché, export communautaire à implémenter séparément.
- [ ] Tests de contrat et sécurité exécutés et consignés.

Contrôles locaux : 41 tests Python (6 nouveaux) ; CI à confirmer.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

