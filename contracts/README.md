# Contrats partagés

Ce répertoire contient et accueillera les interfaces versionnées échangées entre le Launcher, le Companion, le Cloud et la Blobbox : schémas de télémétrie, API, événements, erreurs et métadonnées de mise à jour.

Le contrat d'observation et le contrat d'événement sémantique initiaux sont [Vehicle API v1](vehicle-api/v1/README.md). Aucun transport réseau n'est fixé par ces contrats. Les premiers contrats doivent être décidés au jalon J0/J1 de la roadmap, documenter les producteurs et consommateurs, et inclure des exemples/fixtures synthétiques.

Le [vocabulaire d'erreurs partagé v1](errors/v1/README.md) définit les codes sémantiques communs sans statut HTTP, identifiant de corrélation ni règle de reprise. Les règles d'identité et d'autorisation Cloud restent décrites dans [ACCESS_CONTROL.md](../docs/components/cloud/ACCESS_CONTROL.md) et les permissions véhicule dans [Vehicle API](../docs/VEHICLE_API.md).

## Règles

- Toute interface consommée par plusieurs composants doit avoir une version et une politique de compatibilité.
- Décrire unités, horodatage, provenance, valeurs manquantes, erreurs et sensibilité des données.
- Ne pas publier de secrets ni de données véhicule identifiantes dans les exemples.
- Valider les changements par des tests de compatibilité des producteurs et consommateurs.
- Documenter les ruptures et coordonner les versions des composants concernés.

- [Rapport Android v1 (CORE-06, proposition)](android-diagnostic/v1/README.md).

- [Manifeste de pack véhicule v1 (CORE-10, proposition)](vehicle-profile-pack/v1/README.md).
