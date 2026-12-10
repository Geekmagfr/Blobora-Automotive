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

## CORE-08 — Mise à jour et récupération du Core · ◐

**Branche :** `core-08-update-recovery`

**Dépend de :** CORE-07 ☑ (PR #34 fusionnée, CI verte). Démarrage autorisé par Eric après fusion de CORE-07 le 10/12/2026.

**Fichiers prévus**
- Référence hôte sous `apps/core/updates`, tests Python et documentation.
- Mise à jour du sprint, des roadmaps, des critères d'acceptation et du changelog.

**Fini quand**
- [ ] Le manifeste de mise à jour est validé strictement : version, cible et empreinte attendue du paquet.
- [ ] L'empreinte est recalculée sur le contenu reçu et une mise à jour n'est acceptée que si un vérificateur de signature de confiance la valide ; aucun vérificateur permissif ni aucune clé embarquée ne sont fournis par cette référence.
- [ ] Compatibilité et politique de version sont contrôlées avant staging ; rollback uniquement selon une décision explicite et vérifiée.
- [ ] Les transitions de transaction (préparation, staging, activation, validation de santé, commit ou rollback) sont atomiques et testées avec fautes injectées ; l'échec préserve la version active.
- [x] Tests locaux dédiés (13) et documentation exécutés ; aucun téléchargement réseau, remplacement de fichiers système ni déploiement Android réel n'est revendiqué. Suite Python complète : 94 tests réussis.
- [x] CI complète verte (PR #35, workflow Vehicle API contract) ; gestion des clés et intégration de production hors lot.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

