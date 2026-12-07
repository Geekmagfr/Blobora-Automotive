# CURRENT_SPRINT.md — Sprint actif

**Ouverture :** 2026-12-07  
**Objectif :** poser les premiers contrats techniques exécutables et les deux premiers bancs de validation, sans engager prématurément l'intégration sur la Peugeot.

## Règles du sprint

- 3 à 6 tâches maximum ; chaque tâche a un identifiant, une branche, ses dépendances, les fichiers prévus et des critères « fini quand ».
- Claude travaille en priorité, une tâche à la fois.
- Une tâche absente de ce fichier ne démarre pas sans accord explicite d'Eric. Ne jamais enchaîner automatiquement sur la tâche suivante.
- Au démarrage, passer la tâche à ◐ ici et dans sa roadmap de composant.
- À la fin, les critères doivent refléter les tests réellement exécutés. La tâche passe ☑ dans sa roadmap et dans la roadmap maître uniquement après fusion de la PR ; elle est ensuite retirée de ce fichier et archivée dans `ACCEPTANCE_TESTS.md`.
- Une tâche bloquée porte [!] et la raison précise. Une dépendance normale est notée « Dépend de : … ».
- Ne pas coder une intégration véhicule réelle avant validation du banc, du matériel, du câblage et des règles de sécurité.

---

## CORE-01 — Contrat machine-readable Vehicle API v1 · ☐

**Branche :** `core-01-vehicle-api-contract-v1`  
**Dépend de :** cadrage existant dans `docs/VEHICLE_API.md`, `docs/VEHICLE_NETWORKS.md` et `contracts/README.md`.

**Fichiers prévus**
- `contracts/README.md`
- `contracts/vehicle-api/v1/` (schéma, exemples et documentation de version)
- `docs/VEHICLE_API.md`
- Tests de validation du schéma et exemples synthétiques.

**Fini quand**
- [ ] Les champs obligatoires et facultatifs sont définis et validés par un schéma versionné.
- [ ] Validité, qualité, unité, fournisseur, origine, profil, horodatage et TTL sont explicitement définis.
- [ ] Une donnée absente, invalide ou périmée ne peut pas être confondue avec zéro.
- [ ] Les exemples couvrent au moins régime moteur, porte, coffre et valeur indisponible.
- [ ] Les exemples sont identifiés comme synthétiques ; aucune donnée véhicule n'est inventée.
- [ ] Les tests de validation du schéma passent et leur commande/résultat figurent dans la PR.
- [ ] La documentation décrit la compatibilité et la règle de versionnement.

## SIM-01 — Socle du simulateur web · ☐

**Branche :** `sim-01-simulateur-web-socle`  
**Dépend de :** CORE-01 ☑ (contrat validé avant implémentation du consommateur).

**Fichiers prévus**
- `simulator/` : structure du service, interface web et documentation d'exécution.
- `docs/SIMULATOR.md`
- Fixtures et tests d'intégration.

**Fini quand**
- [ ] Le simulateur démarre localement selon une procédure documentée.
- [ ] L'interface permet de visualiser et modifier les états synthétiques prévus.
- [ ] Les événements sont transmis selon le contrat Vehicle API versionné.
- [ ] Les données simulées sont toujours identifiées comme telles.
- [ ] Export/import JSON d'un scénario minimal fonctionne.
- [ ] Les tests automatisés couvrent au moins une séquence porte + warnings.
- [ ] Le simulateur fonctionne sans véhicule ni connexion à une voiture réelle.

## LCH-01 — Diagnostic réel de l'environnement Android · ☐

**Branche :** `lch-01-diagnostic-android`  
**Dépend de :** cadrage du diagnostic dans `CAHIER_DES_CHARGES.md` et règles de compatibilité dans `docs/ANDROID_COMPATIBILITY.md`.

**Fichiers prévus**
- `apps/launcher/` : premier module diagnostic et modèle de rapport.
- `docs/ANDROID_COMPATIBILITY.md`
- Tests unitaires et fixtures de profils Android simulés.

**Fini quand**
- [ ] Le diagnostic distingue les valeurs déclarées par le firmware des valeurs réellement exposées par les API Android.
- [ ] SDK/API, version RELEASE, fabricant/modèle et ABI sont collectés avec la méthode de lecture.
- [ ] RAM, stockage, résolution/densité, WebView et capacités graphiques sont collectés lorsque l'API le permet.
- [ ] Une capacité inconnue ou inaccessible est indiquée comme inconnue, jamais devinée.
- [ ] Un export JSON est disponible.
- [ ] Les tests couvrent un profil cohérent, un profil incohérent et une capacité indisponible.
- [ ] La fonction est vérifiée sur émulateur/BlueStacks ou appareil ; le résultat réel est consigné dans la PR.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.
