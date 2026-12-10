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

## SIM-09 — Simulation dynamique moteur/transmission · ◐

**Branche :** `sim-09-modele-mecanique`  
**Dépend de :** SIM-01 ☑, SIM-04 ☑. Activé à la demande d'Eric le 10/12/2026.

**Fichiers prévus**
- `simulator/powertrain.py`, serveur et interface.
- Tests unitaires, HTTP et navigateur, documentation.

**Fini quand**
- [x] Profils mécaniques séparés et provenance explicite ; modèle générique sans dépendance Peugeot.
- [x] Corrélation reproductible vitesse/régime/rapport, embrayage ouvert/point mort indépendants, patinage, accélération/freinage.
- [x] Calage, redémarrage et régime hors plage traités explicitement ; observations synthétiques conformes.
- [x] Mode manuel préservé ; export dynamique non disponible explicitement, scénarios dynamiques et conseil hors lot.
- [ ] Tests unitaires, HTTP et navigateur exécutés et consignés.

Contrôles locaux : 30 tests Python réussis (6 nouveaux), syntaxe JavaScript OK ; CI Chrome à confirmer, inspection visuelle non effectuée.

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

