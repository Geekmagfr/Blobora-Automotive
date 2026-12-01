# Launcher — cadrage fonctionnel

## Rôle
Gérer l'écran d'accueil de l'équipement Android embarqué, afficher les widgets, permettre la navigation entre les applications et présenter les informations véhicule accessibles.

## Fonctions décrites à ce stade
- écran d'accueil et widgets ;
- navigation entre applications ;
- affichage d'informations récupérées par bus véhicule ou OBD-II.

## Dépendances et frontières
Le Launcher consomme des états sémantiques depuis la Vehicle API et les adaptateurs disponibles. Il ne décode pas directement de trames CAN constructeur. Il doit rester utilisable dans les limites de performances et de connectivité de l'équipement cible.

## À compléter depuis le cahier des charges individuel
Écrans et parcours, personnalisation, widgets, permissions, sources véhicule exactes, compatibilité Android, fonctionnement au démarrage, modes dégradés, critères d'acceptation et tests.

La cible exacte doit préciser si « Android Auto » désigne un autoradio sous Android, la projection Android Auto depuis un téléphone ou Android Automotive OS.