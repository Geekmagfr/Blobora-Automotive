# Structure du dépôt

Blobora Automotive utilise un monorepo pour partager les contrats, décisions et validations d'intégration entre les composants. Les composants gardent des responsabilités et des cycles de livraison distincts.

## Arborescence cible

    /
    ├── apps/
    │   ├── launcher/          # Application embarquée et interface
    │   └── companion/         # Application mobile Android
    ├── services/
    │   └── cloud/             # API, ingestion, stockage, mises à jour
    ├── hardware/
    │   └── blobbox/           # Matériel et intégrations périphériques
    ├── contracts/             # Schémas/API/événements partagés et versionnés
    ├── docs/
    │   ├── adapters/          # Documentation des fournisseurs/adaptateurs
    │   ├── vehicles/          # Profils véhicules
    │   ├── components/        # Cahiers des charges par brique
    │   └── ...                # Architecture, sécurité, roadmap, validation
    ├── blobora-automotive-mini-site/
    └── CAHIER_DES_CHARGES.md

Les dossiers apps/launcher, apps/companion, services/cloud et hardware/blobbox sont des points d'accueil documentaires. Ils ne fixent pas un langage, un framework, une carte ou un protocole.

## Règles de placement

- Le code d'un composant vit dans son répertoire ; éviter les dépendances directes aux fichiers internes d'un autre composant.
- Les interfaces consommées par plusieurs composants vivent dans contracts/, sont documentées, versionnées et testées.
- Les choix transversaux et flux résident dans docs/.
- Les profils véhicule vivent dans docs/vehicles/ au stade documentaire, puis dans le répertoire de profils défini avec le contrat d'implémentation.
- Les adaptateurs et fournisseurs sont documentés dans docs/adapters/.
- Un profil décrit véhicule, réseaux, signaux, mappings et priorités ; un adaptateur décrit accès matériel, transport et conversion.
- Les exemples, simulateurs et jeux de données doivent être identifiés comme synthétiques ou réels et respecter la confidentialité.
- Ne pas créer de dossier générique common ou shared sans propriétaires et périmètre définis.

## Documents de référence

- docs/VEHICLE_NETWORKS.md : architecture multi-réseaux et fournisseurs ;
- docs/VEHICLE_API.md : contrat sémantique ;
- docs/vehicles/peugeot-307-2004-aee2001.md : premier profil véhicule ;
- docs/adapters/psa-vancanbridge.md : intégration candidate PSAVanCanBridge ;
- docs/ROADMAP.md : jalons communs.

## Roadmap et suivi

docs/ROADMAP.md porte les jalons d'intégration de la plateforme. Chaque composant peut maintenir un plan détaillé dans son espace si son travail devient autonome. Le statut des tâches reste dans un seul système de suivi ; les documents de roadmap référencent les issues au lieu de dupliquer leur état.
