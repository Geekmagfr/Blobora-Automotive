# Blobora Automotive Launcher

**Rôle :** interface d'accueil embarquée, widgets, navigation vers les applications et affichage des données véhicule disponibles.

Le Launcher consomme des états sémantiques depuis la Vehicle API et des contrats partagés. Il ne contient pas de logique spécifique à un véhicule ou de décodage direct de trames CAN. Les contraintes d'appareils Android peu puissants et le fonctionnement dégradé hors ligne restent prioritaires.

- Cadrage fonctionnel : [documentation du Launcher](../../docs/components/launcher/README.md)
- Architecture : [architecture](../../docs/ARCHITECTURE.md)
- Contrats : [répertoire partagé](../../contracts/README.md)

La cible prioritaire est un autoradio sous Android. À terme, le Launcher pourrait être porté sur un système dédié tournant sur la Blobbox, dont le matériel pourrait être un ordinateur de type Raspberry Pi sous Android AOSP ou une distribution GNU/Linux. Le choix technique et la séparation des couches portables restent à étudier.