# Blobora Automotive Launcher

**Rôle :** interface d'accueil embarquée, widgets, navigation vers les applications et affichage des données véhicule disponibles.

Le Launcher consomme des états sémantiques depuis la Vehicle API et des contrats partagés. Il ne contient pas de logique spécifique à un véhicule ou de décodage direct de trames CAN. Les contraintes d'appareils Android peu puissants et le fonctionnement dégradé hors ligne restent prioritaires.

- Cadrage fonctionnel : [documentation du Launcher](../../docs/components/launcher/README.md)
- Architecture : [architecture](../../docs/ARCHITECTURE.md)
- Contrats : [répertoire partagé](../../contracts/README.md)

Ce dossier est un point d'accueil documentaire ; il ne contient pas encore d'application compilable. Confirmer la cible exacte entre autoradio Android, Android Auto projeté et Android Automotive OS avant de choisir les API de lancement et d'intégration.