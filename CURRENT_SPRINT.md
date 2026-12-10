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

## SIM-02 — Événements et scénarios temporisés · ◐

**Branche :** `sim-02-scenarios-temporises`  
**Dépend de :** CORE-01 ☑, SIM-01 ☑. Activé à la suite de la demande d'Eric du 10/12/2026 de poursuivre un chantier indépendant en attendant son diagnostic terrain.

**Fichiers prévus**
- `simulator/server.py`, interface et fixture synthétique.
- Tests HTTP et navigateur, documentation de format.

**Fini quand**
- [x] Format v2 avec offsets temporels absolus, validation intégrale avant modification et compatibilité v1.
- [x] Séquence non bloquante, ordre stable à offset égal, arrêt et réinitialisation sans événement résiduel.
- [x] Export du scénario v2 complet ; aucune confusion entre scénario et journal exécuté.
- [x] Démonstration synthétique « Sapin de Noël » avec les signaux déjà disponibles ; aucune nouvelle donnée véhicule.
- [ ] Vérification navigateur de démarrage, arrêt et retour au mode manuel (CI à confirmer).

Contrôles : 22 tests Python locaux réussis (4 nouveaux), syntaxe JavaScript OK. Inspection visuelle ergonomique non effectuée.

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

