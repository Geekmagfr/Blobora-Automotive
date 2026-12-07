# Structure du dépôt

Blobora Automotive utilise un monorepo pour partager les contrats, décisions et validations d'intégration entre les composants. Les composants gardent des responsabilités et des cycles de livraison distincts.

## Arborescence de pilotage

    /
    ├── ROADMAP.md                 # Vue maître et progression par composant
    ├── CURRENT_SPRINT.md          # Seules tâches autorisées à démarrer
    ├── IDEES.md                   # Idées non engagées
    ├── AI_WORKFLOW.md             # Règles communes des assistants IA
    ├── CLAUDE.md                  # Instructions détaillées, Claude prioritaire
    ├── AGENTS.md                  # ChatGPT / Codex / agents compatibles
    ├── GEMINI.md                  # Instructions Gemini
    ├── ACCEPTANCE_TESTS.md        # Historique des critères validés
    ├── CHANGELOG.md
    ├── apps/
    │   ├── launcher/              # Application embarquée
    │   └── companion/             # Application compagnon
    ├── services/cloud/            # Application Cloud intégrée à Portal
    ├── hardware/blobbox/          # Matériel et périphériques
    ├── contracts/                 # Schémas/API/événements partagés
    ├── simulator/                 # Banc de test web officiel
    ├── docs/
    │   ├── core/ROADMAP.md
    │   ├── simulator/ROADMAP.md
    │   ├── components/<composant>/ROADMAP.md
    │   ├── adapters/              # Documentation des fournisseurs/adaptateurs
    │   ├── vehicles/              # Profils véhicules
    │   └── ...                    # Architecture, sécurité, décisions, validation
    └── blobora-automotive-mini-site/

Les dossiers d'implémentation des composants restent des points d'accueil documentaires tant qu'aucun code n'y est présent. Les roadmaps sont regroupées dans `docs/` pour séparer clairement la documentation de pilotage du futur code applicatif.

## Règles de placement

- Le code d'un composant vit dans son répertoire ; éviter les dépendances directes aux fichiers internes d'un autre composant.
- Les interfaces consommées par plusieurs composants vivent dans `contracts/`, sont documentées, versionnées et testées.
- Les choix transversaux et flux résident dans `docs/`.
- Les profils véhicule vivent dans `docs/vehicles/` au stade documentaire, puis dans le répertoire de profils défini avec le contrat d'implémentation.
- Les adaptateurs et fournisseurs sont documentés dans `docs/adapters/`.
- Un profil décrit véhicule, réseaux, signaux, mappings et priorités ; un adaptateur décrit accès matériel, transport et conversion.
- Les exemples, simulateurs et jeux de données doivent être identifiés comme synthétiques ou réels et respecter la confidentialité.
- Ne pas créer de dossier générique `common` ou `shared` sans propriétaires et périmètre définis.

## Documents de référence

- [Roadmap maître](../ROADMAP.md) : progression par composant et jalons.
- [Sprint courant](../CURRENT_SPRINT.md) : tâches autorisées.
- [Boîte à idées](../IDEES.md) : idées non engagées.
- [Architecture](ARCHITECTURE.md), [Vehicle API](VEHICLE_API.md), [Réseaux véhicule](VEHICLE_NETWORKS.md).
- [Roadmap transversale détaillée](ROADMAP.md).
