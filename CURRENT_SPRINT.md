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

## SIM-04 — Profils véhicule et réseaux logiques · ◐

**Branche :** `sim-04-profils-logiques`  
**Dépend de :** SIM-01 ☑ (activé sur accord d'Eric le 10/12/2026).

**Fichiers prévus**
- `simulator/profiles.py`, serveur et interface.
- Tests HTTP et navigateur, documentation de catalogue.

**Fini quand**
- [x] Catalogue sélectionnable générique, Peugeot et générique CAN ; hypothèses explicites, origine SIMULATED.
- [x] Cartographie logique des signaux sans prétendre décoder une trame physique ; source inconnue explicite.
- [x] Observations et événements portent le profil actif, provider SIMULATOR ; changement réinitialise le banc sans événement résiduel.
- [x] API et scénarios v1/v2 compatibles avec profil sélectionné, rejet atomique d'un identifiant inconnu.
- [ ] Tests HTTP, contrat et navigateur exécutés et consignés.

## LCH-01 — Écran de diagnostic Android · ☐

**Branche :** `lch-01-ecran-diagnostic-android`  
**Dépend de :** CORE-06 ☑.

**Fichiers prévus**
- `apps/launcher/` : écran de consultation du rapport de diagnostic.
- `docs/ANDROID_COMPATIBILITY.md`
- Tests d'interface ou tests de présentation adaptés à la pile retenue.

**Fini quand**
- [ ] L'écran présente les informations du rapport sans confondre valeurs déclarées, observées et inconnues.
- [ ] Les informations sont regroupées de façon lisible et adaptées à l'écran embarqué.
- [ ] Les capacités non disponibles sont présentées explicitement sans valeur inventée.
- [ ] L'utilisateur peut exporter le rapport JSON produit par le service Core.
- [ ] Les tests disponibles sont exécutés et leurs résultats consignés.
- [ ] L'écran est vérifié sur émulateur/BlueStacks ou appareil ; le niveau de validation est indiqué.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

