# Architecture de la plateforme

Blobora Automotive est organisé en quatre composants qui coopèrent au moyen de contrats explicites. Le monorepo facilite les changements coordonnés ; il ne signifie pas que les composants partagent un même processus, une même pile technique ou un même rythme de publication.

## Vue d'ensemble

    ┌──────────────────────────────────────────┐
    │          Blobora Automotive              │
    └──────────────────────────────────────────┘
         │                                │
    Launcher                         Cloud
         │ données véhicule               ▲
         ▼                                │ données autorisées
    Vehicle API / Data Hub                │
         ▲                                │
         │                                │
    Vehicle Profiles + DataProviders   Companion
         ▲
         │
    VAN / CAN / OBD-II / MCU / Blobbox

Les flèches représentent des échanges logiques. Les transports, formats, règles de synchronisation et mécanismes d'identité sont spécifiés et versionnés dans contracts/ avant implémentation.

## Responsabilités

- **Launcher** : interface embarquée, widgets et navigation ; présente les états exposés par les fournisseurs.
- **Companion** : consultation mobile des paramètres de bord et des données autorisées.
- **Cloud** : application intégrée à Blobora Portal, avec accès privé ; ingestion, conservation et consultation contrôlée des données, ainsi que distribution des mises à jour.
- **Blobbox** : connexion de périphériques externes et exécution de traitements nécessitant du matériel ou des ressources complémentaires.

Chaque composant possède son propre cycle de vie, sa configuration, ses tests et sa documentation.

## Architecture embarquée

    UI / thèmes / extensions
              |
              v
       Vehicle API sémantique
              |
              v
        Vehicle Data Hub
        - validation
        - fraîcheur / TTL
        - provenance
        - arbitrage des sources
              |
              v
       DataProvider abstrait
         /      |       \
        /       |        \
      OBD2    PSA VAN    CAN / CAN FD
        |       |        |
      OBD      passerelle  adaptateur
              externe

Le profil véhicule configure les fournisseurs, les signaux attendus, les mappings et les priorités. Le DataProvider gère le transport et la conversion. La Vehicle API présente des états métier stables.

Règle : UI → Vehicle API → Data Hub → DataProvider → matériel, jamais UI → trame CAN/VAN constructeur.

## Principes transverses

- Le Core embarqué reste léger, testable sans véhicule et indépendant d'une marque.
- Séparer Vehicle API, Vehicle Profile, DataProvider et matériel.
- Le Launcher ne décode jamais directement des trames constructeur.
- Les données ont une provenance, une unité, une qualité, un horodatage et une durée de validité.
- Plusieurs sources peuvent fournir le même signal ; l'arbitrage est défini par signal et par profil.
- Le Companion et le Cloud n'accèdent qu'aux données autorisées.
- Le Cloud ne commande pas directement les fonctions du véhicule.
- Les mises à jour sont authentifiées, vérifiées et déployées avec une stratégie de récupération.
- Les fonctions essentielles restent utilisables hors ligne lorsque pertinent.

## Synchronisation des données applicatives — futur jalon J9

La [spécification de synchronisation Launcher–Auto Cloud](LAUNCHER_CLOUD_SYNC.md) prépare un service transversal offline-first indépendant du matériel et de l'UI. Priorité à HTTPS direct sur les routes IP disponibles, relais smartphone facultatif si qualifié, puis conservation durable et reprise. Les données applicatives, leur file d'intentions, les révisions et conflits relèvent des futurs contrats versionnés ; les packages signés, GPX, identités Portal et états synthétiques conservent leurs contrats distincts. Aucune commande ni accès véhicule supplémentaire.

## Stratégie réseau du premier véhicule

La Peugeot 307 SW phase 1 2004 est le premier profil concret :
- VAN via PSAVanCanBridge comme passerelle candidate pour les états BSI/carrosserie ;
- OBD-II en complément pour les PID moteur standardisés ;
- CAN générique pour les véhicules futurs.

La documentation amont décrit une génération PSA AEE2001 VAN + CAN et cite la 307 SW 2004. Cela reste une hypothèse de compatibilité à valider sur le véhicule exact. L'année seule ne suffit pas à fixer le faisceau, le BSI ou les calculateurs.

PSAVanCanBridge est intégré initialement comme fournisseur HTTP/JSON externe. Son firmware et son matériel sont audités séparément ; il ne doit pas être supposé passif.

## Sécurité et frontières

Le prototype est en lecture seule côté Blobora. vehicle.write, obd.write et can.write sont désactivés. Aucune extension ne reçoit le bus brut. Les éventuelles émissions de messages par une passerelle tierce sont analysées au niveau de cette passerelle et de son installation.

Une rupture de contrat partagé est versionnée et coordonnée avec les composants consommateurs. Les schémas et décisions d'interopérabilité sont suivis dans contracts/README.md et docs/DECISIONS.md.

## Cadrage technique à confirmer

La cible prioritaire est un autoradio Android souvent ancien et peu puissant. À terme, un système dédié pourrait tourner sur Blobbox, sur du matériel de type Raspberry Pi sous Android AOSP ou GNU/Linux. Le Launcher isole les fonctions métier des API propres à une plateforme pour rendre un portage possible.

## Documents associés

- [Réseaux véhicule](VEHICLE_NETWORKS.md)
- [Vehicle API](VEHICLE_API.md)
- [Profil Peugeot 307 SW 2004](vehicles/peugeot-307-2004-aee2001.md)
- [Fiche technique 307 1.6 HDi et boîte BE4R/5L](vehicles/peugeot-307-1-6-hdi-fiche-technique.md)
- [Adaptateur PSAVanCanBridge](adapters/psa-vancanbridge.md)
