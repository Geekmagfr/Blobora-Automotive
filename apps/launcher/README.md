# Blobora Automotive Launcher

**Rôle :** interface d'accueil embarquée, widgets, navigation vers les applications et affichage des données véhicule disponibles.

Le Launcher consomme des états sémantiques depuis la Vehicle API et des contrats partagés. Il ne contient pas de logique spécifique à un véhicule ou de décodage direct de trames CAN. Les contraintes d'appareils Android peu puissants et le fonctionnement dégradé hors ligne restent prioritaires.

- Cadrage fonctionnel : [documentation du Launcher](../../docs/components/launcher/README.md)
- Architecture : [architecture](../../docs/ARCHITECTURE.md)
- Contrats : [répertoire partagé](../../contracts/README.md)

La cible prioritaire est un autoradio sous Android. À terme, le Launcher pourrait être porté sur un système dédié tournant sur la Blobbox, dont le matériel pourrait être un ordinateur de type Raspberry Pi sous Android AOSP ou une distribution GNU/Linux. Le choix technique et la séparation des couches portables restent à étudier.

## LCH-01 — Prototype de paramètres

Le Launcher de qualification ouvre une page Paramètres, puis le même écran diagnostic et le même collecteur que l'APK autonome. Aucun code de collecte dupliqué. Le fournisseur de rapports utilise une autorité propre à chaque application ; aucune permission réseau, véhicule ou stockage étendue. Ne remplace pas l'accueil Android. Build : `bash apps/core/android-diagnostic/probe/build.sh /tmp/blobora-launcher launcher`. CI API 28/36 : installation, navigation aller-retour et présence des actions ; export et matériel à vérifier manuellement. Aucun minSdk produit définitif.
