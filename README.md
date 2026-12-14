# Blobora Automotive

Plateforme open source de rétrofit numérique automobile, pensée pour relier l'expérience embarquée, les données du véhicule, les services cloud et des capacités matérielles complémentaires.

Le dépôt reste un **monorepo** : les quatre composants partagent leurs contrats, leur documentation et leur plan de livraison, tout en gardant des périmètres et des cycles de développement distincts.

## Les quatre composants

- **Launcher** — interface embarquée, écran d'accueil, navigation, widgets et affichage des données disponibles du véhicule.
- **Companion** — application associée responsive/PWA pour consulter les données autorisées.
- **Cloud** — application privée intégrée à Blobora Portal, pour configuration, trajets, historique et mises à jour.
- **Blobbox** — matériel complémentaire pour périphériques et traitements nécessitant des ressources externes.

## Pilotage du projet

- [Roadmap maître et progression des composants](ROADMAP.md)
- [Sprint courant — seules tâches autorisées](CURRENT_SPRINT.md)
- [Boîte à idées](IDEES.md)
- [Règles de travail des assistants IA](AI_WORKFLOW.md)
- [Instructions Claude Code](CLAUDE.md)
- [Cahier des charges global](CAHIER_DES_CHARGES.md)
- [Roadmaps et cadrages détaillés](docs/components/README.md)
- [Roadmap des jalons transversaux](docs/ROADMAP.md)

## Stratégie d'intégration véhicule

Le premier profil de référence est une Peugeot 307 SW phase 1 de 2004, motorisation déclarée 1.6 HDi 110.

La stratégie est **VAN-first, OBD-II complémentaire, CAN-ready** :
- VAN via PSAVanCanBridge comme passerelle candidate pour les informations BSI et carrosserie ;
- OBD-II pour les paramètres moteur et diagnostics standardisés réellement disponibles ;
- fournisseurs CAN/CAN FD génériques pour les véhicules plus récents.

La compatibilité du profil, le câblage et les signaux restent à valider sur le véhicule exact. Aucune écriture de bus n'est prévue dans le prototype Blobora.

## Documentation technique

- [Vision et périmètre de la plateforme](docs/PLATFORM_OVERVIEW.md)
- [Architecture et interactions](docs/ARCHITECTURE.md)
- [Réseaux véhicule et fournisseurs](docs/VEHICLE_NETWORKS.md)
- [Vehicle API](docs/VEHICLE_API.md)
- [Profil Peugeot 307 SW 2004](docs/vehicles/peugeot-307-2004-aee2001.md)
- [Fiche technique 307 1.6 HDi et boîte BE4R/5L](docs/vehicles/peugeot-307-1-6-hdi-fiche-technique.md)
- [Adaptateur PSAVanCanBridge](docs/adapters/psa-vancanbridge.md)
- [Idée future : remplacement de l'afficheur multifonction par un LCD couleur](docs/ideas/oem-mfd-color-display-replacement.md)
- [Structure du monorepo](docs/REPOSITORY_STRUCTURE.md)

## État du dépôt

Le dépôt contient actuellement la documentation et le mini-site de présentation. Les dossiers des composants sont des points d'accueil, pas des implémentations fonctionnelles. Les intégrations VAN, OBD-II et CAN décrites dans les documents sont des objectifs et décisions d'architecture, pas des fonctions déjà livrées.

### Préparation matérielle J7.1

Le plan d'achat et d'installation de la passerelle VAN sur la 307 est documenté dans [J7.1 — Matériel et installation](docs/hardware/j7-1-peugeot-307-installation.md). Le câblage reste soumis à confirmation du connecteur et du mode télémétrie seule avant toute intervention sur le véhicule.


## Project Hub — vitrine et documentation

Le mini-site de référence est désormais organisé avec le Project Hub : vitrine publique et documentation technique locale.

```bash
python3 -m pip install -r requirements-hub.txt
python3 scripts/hub.py
```

- Prévisualisation locale : `python3 scripts/hub.py`
- Validation : `python3 scripts/hub.py validate`
- Build public : `python3 scripts/hub.py build-public`

Les pages publiques sont dans `hub/public/`, les pages techniques internes dans `hub/internal/`. L'ancien mini-site `blobora-automotive-mini-site/` est conservé comme référence de transition ; le Project Hub devient la source éditoriale active.
