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

## SIM-01 — Socle du simulateur web · ◐

**Branche :** `sim-01-simulateur-web-socle`  
**Dépend de :** CORE-01 ☑ (contrat validé avant implémentation du consommateur).

**Fichiers prévus**
- `simulator/` : structure du service, interface web et documentation d'exécution.
- `docs/SIMULATOR.md`
- Fixtures, tests d'intégration et adaptation CI.

**Fini quand**
- [x] Le simulateur démarre localement selon une procédure documentée.
- [ ] L'interface permet de visualiser et modifier les états synthétiques prévus ; vitesse et régime sont affichés simultanément sous forme de compteurs à aiguille et de valeurs numériques, avec un état visuel distinct pour donnée indisponible.
- [x] Les événements sont transmis selon le contrat Vehicle API versionné.
- [x] Les données simulées sont toujours identifiées comme telles.
- [x] Export/import JSON d'un scénario minimal fonctionne.
- [x] Les tests automatisés couvrent au moins une séquence porte + warnings.
- [x] Le simulateur fonctionne sans véhicule ni connexion à une voiture réelle.

Contrôles SIM-01 : PR #17 fusionnée et CI HTTP verte. Test navigateur headless ajouté pour vérifier les compteurs et les commandes ; résultat CI à confirmer avant clôture. Inspection visuelle ergonomique distincte.

## CORE-06 — Service de diagnostic des capacités Android · ☐

**Branche :** `core-06-diagnostic-capacites-android`  
**Dépend de :** CORE-01 ☑ pour le format de rapport partagé. Cette tâche est indépendante du Capability Manager : elle collecte et qualifie les informations système.

**Fichiers prévus**
- `apps/launcher/` ou module Core dédié selon l'architecture retenue après inspection.
- `docs/ANDROID_COMPATIBILITY.md`
- Tests unitaires et fixtures de profils Android simulés.

**Fini quand**
- [ ] Le diagnostic distingue les valeurs déclarées par le firmware des valeurs réellement exposées par les API Android.
- [ ] SDK/API, version RELEASE, fabricant/modèle et ABI sont collectés avec la méthode de lecture.
- [ ] RAM, stockage, résolution/densité, WebView et capacités graphiques sont collectés lorsque l'API le permet.
- [ ] Une capacité inconnue ou inaccessible est indiquée comme inconnue, jamais devinée.
- [ ] Un rapport JSON conforme au format défini est produit.
- [ ] Les tests couvrent un profil cohérent, un profil incohérent et une capacité indisponible.
- [ ] Les résultats sont vérifiés sur émulateur/BlueStacks ou appareil ; le niveau de validation est consigné dans la PR.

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

