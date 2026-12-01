# Blobora Automotive

Plateforme open source de rétrofit numérique automobile, pensée pour relier l'expérience embarquée, les données du véhicule, les services cloud et des capacités matérielles complémentaires.

Le dépôt reste un **monorepo** : les quatre composants partagent leurs contrats, leur documentation et leur plan de livraison, tout en gardant des périmètres et des cycles de développement distincts.

## Les quatre composants

- **Launcher** — interface embarquée, écran d'accueil, navigation entre applications, widgets et affichage des données disponibles du véhicule.
- **Companion** — application Android qui consulte et présente les paramètres de bord.
- **Cloud** — services distants de réception et de stockage des données, ainsi que de distribution des éléments de mise à jour.
- **Blackbox** — matériel embarqué pour relier des périphériques (par exemple des caméras) et exécuter des traitements qui dépassent les capacités de l'autoradio, comme l'interprétation de panneaux.

Le périmètre fonctionnel détaillé de chaque composant est décrit dans son cahier des charges lorsqu'il est disponible. Les documents de cadrage actuellement présents dans le dépôt sont listés ci-dessous.

## Démarrer

- [Vision et périmètre de la plateforme](docs/PLATFORM_OVERVIEW.md)
- [Architecture et interactions](docs/ARCHITECTURE.md)
- [Structure du monorepo](docs/REPOSITORY_STRUCTURE.md)
- [Roadmap commune](docs/ROADMAP.md)
- [Cahier des charges global](CAHIER_DES_CHARGES.md)
- [Consignes de développement](CLAUDE.md)

## Documentation existante

La documentation couvre notamment la sécurité, les tests, la compatibilité Android, l'API véhicule, le simulateur, les extensions, les versions et les contributions. Voir le dossier [docs](docs/).

## État du dépôt

Le dépôt contient actuellement la documentation et le mini-site de présentation. Les dossiers des quatre composants sont des points d'accueil, pas des implémentations fonctionnelles. Les décisions de protocole et de déploiement entre composants restent à préciser dans les contrats partagés avant intégration.