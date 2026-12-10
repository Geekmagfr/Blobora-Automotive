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

## CORE-05 — Capability Manager · ◐

**Branche :** `core-05-capability-manager`

**Dépend de :** CORE-01 ☑, CORE-04 ☑ (PR #32 fusionnée, CI verte). Démarrage autorisé par Eric après fusion de CORE-04 le 10/12/2026.

**Fichiers prévus**
- Référence hôte sous `apps/core/capabilities`, tests Python et documentation.
- Mise à jour du sprint, des roadmaps, des critères d'acceptation et du changelog.

**Fini quand**
- [ ] Le manifeste exprime des prérequis matériels et logiciels requis ou facultatifs avec validation stricte.
- [ ] Seules des capacités explicitement observées satisfont un prérequis ; une déclaration firmware seule reste une information non vérifiée.
- [ ] Le résultat est déterministe : incompatible si un prérequis requis est absent ou inconnu, dégradé si seuls des prérequis facultatifs sont absents/inconnus, compatible si tous sont observés disponibles.
- [ ] Chaque décision expose des raisons stables et lisibles, sans données véhicule sensibles.
- [x] Tests locaux dédiés (8) et documentation exécutés ; aucune détection matérielle réelle n'est revendiquée. Suite Python complète : 70 tests réussis.
- [x] CI complète verte (PR #33, workflow Vehicle API contract) ; intégration Android et activation d'extension hors lot.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

