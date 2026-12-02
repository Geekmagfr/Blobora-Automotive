# Architecture de la plateforme

Blobora Automotive est organisé en quatre composants qui coopèrent au moyen de contrats explicites. Le monorepo facilite les changements coordonnés ; il ne signifie pas que les composants partagent un même processus, une même pile technique ou un même rythme de publication.

## Vue d'ensemble

    ┌──────────────────────────────────────────┐
    │          Blobora Automotive              │
    └──────────────────────────────────────────┘
         │                                │
 Launcher│ données véhicule              │Cloud
         ▼                                ▲
    Vehicle API / Adapters                │ données, mises à jour
         ▲                                │
         │ résultats                Companion Android
         │
    Blobbox + périphériques
    (caméras, calcul complémentaire)

Les flèches représentent des échanges logiques. Les transports, formats, règles de synchronisation et mécanismes d'identité ne sont pas encore figés : ils doivent être spécifiés et versionnés dans contracts/ avant d'être implémentés.

## Responsabilités

- **Launcher** : interface embarquée, widgets et navigation ; présente les états du véhicule exposés par des adaptateurs et les fonctions accessibles.
- **Companion** : consultation mobile des paramètres de bord et des données autorisées.
- **Cloud** : application intégrée à Blobora Portal, avec accès privé ; ingestion, conservation et consultation contrôlée des données, ainsi que distribution des éléments de mise à jour.
- **Blobbox** : connexion de périphériques externes et exécution de traitements nécessitant du matériel ou des ressources complémentaires ; expose des résultats documentés.

Chaque composant possède son propre cycle de vie, sa configuration, ses tests et sa documentation. Les détails d'implémentation restent dans son dossier.

## Principes transverses

- Le Core embarqué reste léger, testable sans véhicule et indépendant d'une marque de voiture.
- Séparer l'API sémantique du véhicule, le profil véhicule et l'adaptateur matériel.
- Le Launcher consomme des états sémantiques ; il ne décode pas directement des trames CAN spécifiques.
- Le Companion et le Cloud n'accèdent qu'aux données autorisées par les contrats et politiques de sécurité.
- Le Cloud ne commande pas directement les fonctions du véhicule.
- Les mises à jour sont authentifiées, vérifiées et déployées avec une stratégie de récupération documentée.
- Les fonctions essentielles doivent rester utilisables hors ligne lorsque c'est pertinent.

## Architecture embarquée existante

    UI / thèmes
        ↓
    Extensions / SDK
        ↓
    Core minimal
     ├─ événements
     ├─ Vehicle API
     ├─ permissions et capacités
     └─ gestion des mises à jour
        ↓
    Profils véhicule ←→ adaptateurs matériels
        ↓
    OBD / CAN / MCU / Blobbox

Règle : UI → Vehicle API → Adapter → matériel, jamais UI → trame CAN constructeur.

Une rupture d'un contrat partagé doit être versionnée et coordonnée avec les composants consommateurs. Les schémas et décisions d'interopérabilité sont suivis dans contracts/README.md et docs/DECISIONS.md.

## Cadrage technique à confirmer

La cible prioritaire est un autoradio sous Android, souvent ancien et peu puissant. À terme, un système dédié pourrait tourner sur la Blobbox, sur du matériel de type Raspberry Pi sous Android AOSP ou une distribution GNU/Linux. Le Launcher devra isoler les fonctions métier des API propres à une plateforme pour rendre un portage possible.