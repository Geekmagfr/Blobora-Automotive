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
    │   └── blobbox/          # Matériel, firmware et intégrations périphériques
    ├── contracts/             # Schémas/API/événements partagés et versionnés
    ├── docs/
    │   ├── components/        # Cahiers des charges et documentation par brique
    │   └── ...                # Architecture, sécurité, roadmap, validation
    ├── blobora-automotive-mini-site/  # Site de présentation existant
    └── CAHIER_DES_CHARGES.md  # Cahier des charges plateforme

Les dossiers apps/launcher, apps/companion, services/cloud et hardware/blobbox sont des points d'accueil documentaires. Ils ne prétendent pas fixer un langage, un framework, une carte ou un protocole.\n\nLa cible immédiate du Launcher est l'autoradio sous Android. Un portage futur sur un système dédié de la Blobbox (ordinateur de type Raspberry Pi sous Android AOSP ou GNU/Linux) devra garder les fonctions métier indépendantes des API de plateforme. Les sous-projets AOSP/Linux ne seront ajoutés qu'après validation de cette orientation et du matériel.

## Règles de placement

- Le code d'un composant vit dans son répertoire ; éviter les dépendances directes aux fichiers internes d'un autre composant.
- Les interfaces consommées par plusieurs composants vivent dans contracts/, sont documentées, versionnées et testées.
- Les choix transversaux et flux résident dans docs/. La documentation fonctionnelle détaillée réside dans docs/components/<composant>/.
- Les profils véhicule et adaptateurs restent séparés du Core, conformément au cahier des charges global.
- Les exemples, simulateurs et jeux de données doivent être identifiés comme synthétiques ou réels et respecter les règles de confidentialité.
- Ne pas créer de dossier générique common ou shared sans propriétaires et périmètre définis.

## Roadmap et suivi

docs/ROADMAP.md porte les jalons d'intégration de la plateforme. Chaque composant peut maintenir un plan détaillé dans son propre espace si son travail devient autonome. Le statut des tâches reste dans un seul système de suivi (par exemple issues) ; les documents de roadmap référencent les issues au lieu de dupliquer leur état.