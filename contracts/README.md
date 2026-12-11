# Contrats partagés

Ce répertoire contient et accueillera les interfaces versionnées échangées entre le Launcher, le Companion, le Cloud et la Blobbox : schémas de télémétrie, API, événements, erreurs et métadonnées de mise à jour.

Le contrat d'observation et le contrat d'événement sémantique initiaux sont [Vehicle API v1](vehicle-api/v1/README.md). Les schémas Vehicle API v1 définissent le sens des observations et événements, sans transport réseau. J1 couvre ces contrats sémantiques ; J2 définit les formats filaires et transports. Chaque contrat documente producteurs et consommateurs, avec exemples/fixtures synthétiques.

Le [transfert Launcher → Cloud des GPX v1](trip-gpx-upload/v1/README.md) définit l'upload HTTPS authentifié d'un fichier GPX 1.1 avec consentement, digest et idempotence ; aucun endpoint de production n'est encore disponible. Le [package de configuration Launcher v1](vehicle-configuration/v1/README.md) définit un document JWS hors ligne/en ligne limité aux raccourcis existants ; les transferts et vérifications restent à implémenter. Le [vocabulaire d'erreurs partagé v1](errors/v1/README.md) définit les codes sémantiques communs sans statut HTTP, identifiant de corrélation ni règle de reprise. Le [contrat Cloud–Companion v1](cloud-companion/v1/README.md) décide le transport HTTPS/JSON de même origine et la correspondance HTTP du parcours PWA. Le [canal de télécommande du simulateur v1](simulator-control/v1/README.md) utilise des commandes HTTPS/JSON et des snapshots lus par polling ; ses commandes ne pilotent que des états synthétiques. Le [contrat d'appairage Launcher–Cloud v1](device-pairing/v1/README.md) retient le flux OAuth d'autorisation d'appareil, sous réserve d'une évolution du Portal ; le contrat est synthétique et aucun accès réel n'est implémenté. Les règles d'identité et d'autorisation Cloud restent décrites dans [ACCESS_CONTROL.md](../docs/components/cloud/ACCESS_CONTROL.md) et les permissions véhicule dans [Vehicle API](../docs/VEHICLE_API.md).

## Règles

- Toute interface consommée par plusieurs composants doit avoir une version et une politique de compatibilité.
- Décrire unités, horodatage, provenance, valeurs manquantes, erreurs et sensibilité des données.
- Ne pas publier de secrets ni de données véhicule identifiantes dans les exemples.
- Valider les changements par des tests de compatibilité des producteurs et consommateurs.
- Documenter les ruptures et coordonner les versions des composants concernés.

- [Rapport Android v1 (CORE-06, proposition)](android-diagnostic/v1/README.md).

- [Manifeste de pack véhicule v1 (CORE-10, proposition)](vehicle-profile-pack/v1/README.md).
