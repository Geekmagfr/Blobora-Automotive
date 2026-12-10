# ACCEPTANCE_TESTS.md — Historique des critères validés

Ce fichier archive les critères d'acceptation réellement satisfaits par tâche après validation et fusion de la PR correspondante.

## Règles

- Copier les critères depuis la tâche de sprint sans les reformuler au point d'en changer le sens.
- Indiquer identifiant, date, PR, commit fusionné, tests exécutés et validations manuelles.
- Ne pas archiver une tâche simplement parce que le code compile ou que la documentation est écrite.
- Distinguer test automatisé, test simulateur, test émulateur, test autoradio et validation véhicule.
- Si une vérification n'a pas été faite, l'indiquer explicitement.

## Historique

## CORE-01 — Contrat machine-readable Vehicle API v1 · ☑

**Branche :** `core-01-vehicle-api-contract-v1`  
**Dépend de :** cadrage existant dans `docs/VEHICLE_API.md`, `docs/VEHICLE_NETWORKS.md` et `contracts/README.md`.

**Fichiers prévus**
- `contracts/README.md`
- `contracts/vehicle-api/v1/` (schéma, exemples et documentation de version)
- `docs/VEHICLE_API.md`
- Tests de validation du schéma et exemples synthétiques ; workflow CI dédié et dépendances de test.

**Fini quand**
- [x] Les champs obligatoires et facultatifs sont définis et validés par un schéma versionné.
- [x] Validité, qualité, unité, fournisseur, origine, profil, horodatage et TTL sont explicitement définis.
- [x] Une donnée absente, invalide ou périmée ne peut pas être confondue avec zéro.
- [x] Les exemples couvrent au moins régime moteur, porte, coffre et valeur indisponible.
- [x] Les exemples sont identifiés comme synthétiques ; aucune donnée véhicule n'est inventée.
- [x] Les tests de validation du schéma passent en environnement distant Python 3.12.16 (7 tests), commande dans la PR ; CI Python 3.11 réussie après correction Node.js 24, revue humaine et fusion confirmées.
- [x] La documentation décrit la compatibilité et la règle de versionnement.


Fusion : [PR #15](https://github.com/Geekmagfr/Blobora-Automotive/pull/15), 2026-12-10, commit 2f94fa349065fedadee45187d8d2a8e9d29f4078. [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48552314074) : 7 tests réussis, aucune validation véhicule applicable.
