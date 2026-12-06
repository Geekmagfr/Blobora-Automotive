# Blobora Automotive — vision de la plateforme

Blobora Automotive est une plateforme d'info-divertissement et de services embarqués pour l'automobile. Elle relie une interface sur autoradio, une application mobile, des services cloud et un matériel complémentaire.

La cible prioritaire est un autoradio sous Android. À terme, la plateforme pourrait aussi être portée sur un système dédié tournant sur Blobbox, dont le matériel envisagé est un ordinateur de type Raspberry Pi sous Android AOSP ou GNU/Linux. Ce portage reste une orientation future à cadrer.

Le projet conserve les principes du cahier des charges global : légèreté sur les autoradios modestes, fonctionnement dégradé hors ligne, architecture modulaire, séparation entre données sémantiques et accès matériel, et testabilité sans véhicule réel.

## Composants

### Launcher
Interface principale sur l'équipement embarqué : écran d'accueil, widgets, navigation vers les applications et affichage des informations véhicule. Il consomme les données fournies par les DataProviders via la Vehicle API. Il ne dépend pas directement d'un protocole constructeur.

### Companion
Application Android associée. Elle récupère et présente les paramètres de bord autorisés, et peut servir d'interface mobile selon les contrats à définir.

### Cloud
Application de la suite Blobora Automotive intégrée à Blobora Portal, sans accès public anonyme. Elle reçoit et stocke les données produites par le système embarqué, permet leur consultation et leur saisie, et distribue des éléments de mise à jour vérifiables.

### Blobbox
Équipement matériel complémentaire reliant des périphériques (par exemple des caméras) et fournissant des capacités de calcul supplémentaires. Les traitements envisagés comprennent la reconnaissance et l'interprétation de panneaux. Le matériel, les interfaces, le calcul et la stratégie de mise à jour restent à spécifier.

## Données véhicule

La chaîne d'acquisition est indépendante de l'interface :

1. un réseau ou une interface expose des données (VAN, CAN, CAN FD, OBD-II, MCU ou simulateur) ;
2. un DataProvider acquiert et normalise ces données ;
3. le profil véhicule définit les signaux, mappings et priorités ;
4. le Data Hub contrôle validité, fraîcheur et provenance ;
5. la Vehicle API expose des états sémantiques au Launcher et aux autres consommateurs autorisés.

La prise OBD-II est une interface de diagnostic normalisée. Elle ne donne pas automatiquement accès à toutes les données de carrosserie ni à tous les bus du véhicule.

## Premier profil : Peugeot 307 SW 2004

La stratégie de développement du premier véhicule est :
- **VAN-first** via PSAVanCanBridge, passerelle candidate pour les états BSI et carrosserie ;
- **OBD-II en complément** pour les paramètres moteur standardisés ;
- **CAN-ready** pour les véhicules plus récents et les autres architectures.

La documentation PSAVanCanBridge cite la 307 SW 2004 et décrit une génération PSA AEE2001 combinant VAN et CAN. La compatibilité exacte, le câblage, les calculateurs et les signaux disponibles restent à valider sur l'exemplaire réel.

## Flux logiques

1. Les adaptateurs embarqués et/ou Blobbox produisent des données typées.
2. Le Launcher affiche les informations utiles sous forme d'états et de widgets.
3. Le système embarqué transmet au Cloud les données prévues, suivant les réglages et politiques de confidentialité.
4. Le Companion consulte les paramètres et données auxquels il est autorisé.
5. Le Cloud peut publier des mises à jour ; chaque cible vérifie authenticité et intégrité avant installation.

Ces flux expriment l'intention produit, pas un protocole déjà choisi. Les contrats, transports, formats, fréquences, rétention, identité et stratégie OTA sont à documenter avant implémentation.

## Périmètre et sécurité

- Les données véhicule sont en lecture seule par défaut ; aucune commande de conduite ou écriture CAN n'est impliquée côté Blobora.
- Une passerelle tierce peut elle-même émettre des messages sur les bus : son comportement doit être audité.
- La Blobbox apporte du calcul et des interfaces, mais ne contourne pas les permissions du système.
- Les données envoyées au Cloud sont minimisées, configurables et protégées en transit et au repos.
- Les mises à jour sont signées/vérifiées et permettent un retour arrière documenté.
- L'assistance à la conduite et la reconnaissance de panneaux ne remplacent pas l'attention du conducteur ni les systèmes homologués du véhicule.
- Les fonctions critiques de présentation ne dépendent pas du réseau.

## Documents associés
- [Cahier des charges global](../CAHIER_DES_CHARGES.md)
- [Architecture](ARCHITECTURE.md)
- [Réseaux véhicule](VEHICLE_NETWORKS.md)
- [Vehicle API](VEHICLE_API.md)
- [Roadmap commune](ROADMAP.md)
- [Structure du dépôt](REPOSITORY_STRUCTURE.md)
- [Contrats partagés](../contracts/README.md)
- [Cahiers des charges des composants](components/README.md)
