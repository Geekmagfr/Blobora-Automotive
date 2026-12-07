# Blobora Automotive

Plateforme open source de rétrofit numérique automobile, pensée pour relier l'expérience embarquée, les données du véhicule, les services cloud et des capacités matérielles complémentaires.

Le dépôt reste un **monorepo** : les quatre composants partagent leurs contrats, leur documentation et leur plan de livraison, tout en gardant des périmètres et des cycles de développement distincts.

## Les quatre composants

- **Launcher** — interface embarquée, écran d'accueil, navigation, widgets et affichage des données disponibles du véhicule.
- **Companion** — application Android qui consulte et présente les paramètres de bord.
- **Cloud** — services distants de réception et de stockage des données, ainsi que de distribution des mises à jour.
- **Blobbox** — matériel embarqué pour relier des périphériques et exécuter des traitements complémentaires.

## Stratégie d'intégration véhicule

Le premier profil de référence est une Peugeot 307 SW phase 1 de 2004, motorisation déclarée 1.6 HDi 110.

La stratégie est **VAN-first, OBD-II complémentaire, CAN-ready** :
- VAN via [PSAVanCanBridge](https://github.com/morcibacsi/PSAVanCanBridge) comme passerelle candidate pour les informations BSI et carrosserie ;
- OBD-II pour les paramètres moteur et diagnostics standardisés réellement disponibles ;
- fournisseurs CAN/CAN FD génériques pour les véhicules plus récents.

La compatibilité du profil, le câblage et les signaux restent à valider sur le véhicule exact. Aucune écriture de bus n'est prévue dans le prototype Blobora.

## Démarrer

- [Vision et périmètre de la plateforme](docs/PLATFORM_OVERVIEW.md)
- [Architecture et interactions](docs/ARCHITECTURE.md)
- [Réseaux véhicule et fournisseurs](docs/VEHICLE_NETWORKS.md)
- [Vehicle API](docs/VEHICLE_API.md)
- [Profil Peugeot 307 SW 2004](docs/vehicles/peugeot-307-2004-aee2001.md)
- [Adaptateur PSAVanCanBridge](docs/adapters/psa-vancanbridge.md)
- [Idée future : remplacement de l'afficheur multifonction par un LCD couleur](docs/ideas/oem-mfd-color-display-replacement.md)
- [Structure du monorepo](docs/REPOSITORY_STRUCTURE.md)
- [Roadmap commune](docs/ROADMAP.md)
- [Cahier des charges global](CAHIER_DES_CHARGES.md)
- [Consignes de développement](CLAUDE.md)

## État du dépôt

Le dépôt contient actuellement la documentation et le mini-site de présentation. Les dossiers des quatre composants sont des points d'accueil, pas des implémentations fonctionnelles. Les intégrations VAN, OBD-II et CAN décrites dans les documents sont des objectifs et décisions d'architecture, pas des fonctions déjà livrées.

### Préparation matérielle J7.1

Le plan d'achat et d'installation de la passerelle VAN sur la 307 est documenté dans [J7.1 — Matériel et installation](docs/hardware/j7-1-peugeot-307-installation.md). Le câblage reste soumis à confirmation du connecteur et du mode télémétrie seule avant toute intervention sur le véhicule.
