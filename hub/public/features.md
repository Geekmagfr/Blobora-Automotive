# Une architecture modulaire

Les éléments ci-dessous décrivent le périmètre visé. Ils ne constituent pas une annonce de fonctionnalités déjà disponibles.

## Core et Vehicle API

Un noyau minimal chargé du cycle de vie, des événements, des permissions, de la configuration, des capacités et des contrats de données véhicule. Les extensions consomment des états sémantiques, pas des trames propres à un constructeur.

## Profils véhicule et adaptateurs

Séparer la description d'un véhicule du moyen technique d'acquisition. Une même voiture peut utiliser plusieurs fournisseurs ; un adaptateur peut servir plusieurs profils compatibles.

## Extensions et thèmes

Les fonctions facultatives — affichage 3D, radio, données de trajet ou intégrations — doivent pouvoir être installées, activées ou désactivées indépendamment lorsque l'architecture le permet.

## Compatibilité réelle

L'Alpha doit caractériser l'environnement Android observé : SDK, version, ABI, mémoire, WebView, OpenGL ES et capacités utiles. Les valeurs annoncées par un firmware ne sont pas considérées comme des preuves.

## Sécurité véhicule

La lecture précède l'écriture. Les permissions d'écriture OBD/CAN et les commandes véhicule restent désactivées par défaut. Les données absentes ou périmées ne doivent jamais être présentées comme des mesures valides.

## État

La roadmap maître et les roadmaps de composants constituent les références de progression. À ce stade, le projet est en cadrage et aucune fonction applicative n'est déclarée livrée.
