# CORE-01 — Recherche et choix

10 décembre 2026. Orientation : contrat interne partagé du projet Automotive ; aucun nouveau dépôt, aucune dépendance véhicule ni nouvelle API réseau.

- [JSON Schema Draft 2020-12](https://json-schema.org/draft/2020-12/) : standard retenu pour les contraintes structurelles et les types, validation locale.
- [COVESA Vehicle Signal Specification](https://github.com/COVESA/vehicle_signal_specification) : vocabulaire automobile standardisé, licence MPL-2.0 indiquée par le dépôt ; à étudier pour un mapping ultérieur. Non adopté directement : préserver le vocabulaire déjà défini et éviter d'imposer une taxonomie complète ou de déclarer une conformité non démontrée. Aucun code ni catalogue copié.
- [python-jsonschema](https://github.com/python-jsonschema/jsonschema) : bibliothèque de validation MIT, version 4.26.0 disponible dans l'environnement de test. Utilisée uniquement en développement/CI, pas embarquée ; vérifier les dépendances transitives et leur couverture sécurité dans le chantier MCO. Le contrôle des dates civiles est explicite plutôt que dépendre d'un extra de format facultatif. Une validation maison intégrale du standard serait plus coûteuse à maintenir.

Aucun nouvel accès matériel, serveur, secret ni protocole. Les dépendances de production et le choix des bibliothèques Android restent ouverts.
