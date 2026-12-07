# Idée future — Remplacement de l'afficheur multifonction d'origine par un LCD couleur

**Statut :** idée documentée, étude et réalisation différées  
**Véhicule de référence :** Peugeot 307 SW phase 1, 2004 (réseau de confort VAN)  
**Emplacement visé :** logement de l'afficheur multifonction d'origine, sur le dessus du tableau de bord  
**Périmètre :** remplacement de l'écran d'origine par un véritable écran LCD couleur, et non ajout d'un écran déporté.

## 1. Intention

Étudier à terme le remplacement de l'afficheur multifonction monochrome installé au-dessus de la planche de bord par un écran LCD couleur moderne, intégré dans le logement d'origine.

L'objectif est de concevoir un afficheur Blobora Automotive qui conserve une intégration propre dans l'habitacle et présente, selon les données réellement disponibles :

- les informations de conduite (vitesse, régime, température moteur) ;
- les informations de l'ordinateur de bord (consommation, autonomie, distance) ;
- les états de carrosserie (portes, coffre, éclairage, marche arrière) ;
- les alertes et messages du véhicule ;
- éventuellement des pages complémentaires propres à Blobora.

L'écran doit reprendre autant que possible l'emplacement, l'orientation et l'encombrement visuel de l'afficheur d'origine. Les dimensions exactes, la connectique, la luminosité en plein jour, la lisibilité nocturne, la fixation et la dissipation thermique restent à relever sur le véhicule.

## 2. Décision actuelle : ne pas démarrer ce chantier

Cette idée est conservée dans la documentation comme une piste d'évolution à long terme.

Aucun écran, contrôleur, PCB, adaptateur ou faisceau spécifique n'est à sélectionner ou acheter à ce stade. Aucun développement de firmware, d'interface graphique ou d'émulation VAN n'est engagé pour ce sujet.

Les priorités immédiates restent les jalons d'intégration véhicule existants, en particulier la validation du chemin d'acquisition VAN de la Peugeot 307 et la mise en place des données dans Blobora Automotive.

L'afficheur multifonction d'origine est actuellement présent et fonctionnel sur le véhicule. Il doit rester installé et connecté pendant les travaux J7.1. Il ne faut ni le déposer ni modifier son câblage dans le cadre du prototype actuel.

## 3. Projets existants à étudier

Les projets ci-dessous constituent des références d'inspiration et de recherche. Ils ne sont pas des solutions directement interchangeables et leur compatibilité avec la Peugeot 307 de 2004 n'est pas établie.

### 3.1 VanLiveConnect

Dépôt : https://github.com/0xCAFEDECAF/VanLiveConnect

VanLiveConnect est un projet open source destiné aux véhicules PSA utilisant le réseau de confort VAN. Il s'appuie sur une carte ESP8266 ou ESP32 pour lire le bus VAN, créer un point d'accès Wi-Fi et servir une interface web consultable depuis un navigateur sur smartphone, tablette ou ordinateur. Les données temps réel sont transmises au navigateur via WebSocket.

Le projet reproduit dans son interface plusieurs familles d'écrans et de fonctions d'un afficheur multifonction : horloge et température extérieure, instruments, niveaux, compteurs de trajet, consommation, autonomie, autoradio, alertes et états de portes. La disponibilité dépend de la configuration du véhicule.

**Point essentiel pour notre projet : VanLiveConnect ne remplace pas à lui seul l'électronique de l'afficheur d'origine.** Sa FAQ indique que l'afficheur multifonction original reste nécessaire pour générer certains paquets VAN qui pilotent les équipements (tuner, changeur CD, navigation, etc.). Son écran LCD peut ne plus fonctionner, mais l'électronique de l'afficheur reste utilisée. Le projet indique également que le récepteur infrarouge de l'afficheur Type C ne doit pas être retiré si cette fonction est utilisée.

Intérêt pour Blobora :
- référence concrète pour l'acquisition et le décodage de données VAN ;
- exemples d'interfaces web et de pages inspirées d'un MFD ;
- indications utiles sur les familles de signaux et les dépendances à l'afficheur d'origine ;
- avertissement important : afficher les données VAN ne signifie pas avoir remplacé toutes les fonctions électroniques du MFD.

Limites :
- le projet a été testé principalement sur une Peugeot 406 de 2003 ; il annonce une compatibilité possible avec certains véhicules PSA VAN de cette génération, mais cela ne valide pas notre 307 ;
- son interface est une page web sur un terminal externe, pas un écran LCD intégré à la place du MFD ;
- il ne fournit pas une solution clé en main pour émuler l'électronique de l'afficheur d'origine.

Licence annoncée par le dépôt : MIT. Toute réutilisation éventuelle devra être précédée d'une vérification de la licence et des dépendances de la version effectivement retenue.

### 3.2 Arduino Peugeot CAN

Dépôt : https://github.com/alexandreblin/arduino-peugeot-can

Ce projet est un sketch Arduino destiné à lire des données sur le bus CAN confort d'une Peugeot 207 et à les transmettre sur une liaison série. Il utilise un shield CAN basé sur MCP2515 et définit un format de trames série avec octets de début/fin, longueur, type et données.

Son auteur présente explicitement le projet comme une base pour remplacer l'écran d'origine par un LCD couleur personnalisé piloté par une application iOS, avec également un projet de caméra de recul.

Intérêt pour Blobora :
- exemple d'une architecture séparant acquisition automobile et affichage ;
- exemple de transmission de données décodées par liaison série vers un autre système ;
- référence conceptuelle pour un écran couleur qui prend la place de l'afficheur de série.

Limites :
- le projet vise une Peugeot 207 et son réseau CAN confort ;
- notre Peugeot 307 de 2004 utilise une architecture de confort VAN à confirmer/valider sur le véhicule exact ;
- le code et les identifiants de messages ne doivent donc pas être considérés comme compatibles avec notre 307 ;
- le dépôt est ancien et ne constitue pas un produit prêt à intégrer.

Licence annoncée par le dépôt : MIT.

## 4. Enjeux techniques à résoudre avant toute réalisation

Le remplacement de la dalle LCD ne doit pas être confondu avec le remplacement complet du module multifonction.

Il faudra déterminer précisément quelles fonctions sont assurées par :
1. la dalle et son contrôleur d'affichage ;
2. la carte électronique du MFD ;
3. les communications VAN avec le BSI et les autres équipements ;
4. les commandes utilisateur et le récepteur infrarouge éventuel ;
5. les fonctions de configuration et les échanges nécessaires à l'autoradio ou à la climatisation.

Questions à traiter dans une future étude :

- Peut-on conserver la carte électronique d'origine derrière le nouvel écran et remplacer uniquement la dalle ?
- Existe-t-il un signal vidéo ou un bus d'affichage exploitable entre la carte du MFD et sa dalle ?
- Si la dalle d'origine est remplacée par un écran différent, faut-il développer une carte d'adaptation ?
- Quelles fonctions cesseraient de fonctionner si la carte d'origine était retirée ?
- Faut-il conserver le récepteur infrarouge et les boutons/commandes d'origine ?
- Quelles trames VAN sont émises par le MFD, et lesquelles sont nécessaires au fonctionnement des autres équipements ?
- Peut-on concevoir une émulation fidèle du MFD sans perturber le réseau ?
- Quelles sont les dimensions mécaniques et les contraintes thermiques du logement d'origine ?

Aucune hypothèse de brochage, de protocole d'affichage ou de compatibilité électrique ne doit être considérée comme acquise avant inspection et mesures sur le module exact de la 307.

## 5. Architecture cible possible (à valider)

À terme, deux approches pourront être comparées :

### Option A — Conserver l'électronique d'origine

Conserver la carte MFD et ses fonctions de communication VAN, puis étudier le remplacement de la seule dalle par un écran couleur et une interface d'adaptation.

Cette approche pourrait limiter les risques liés à la disparition des échanges VAN produits par le module d'origine, mais dépend entièrement de la possibilité de piloter une dalle différente depuis l'électronique existante.

### Option B — Remplacer le module par un afficheur Blobora autonome

Développer un module complet comprenant écran, contrôleur et logiciel, avec acquisition des données par les fournisseurs Blobora (VAN, OBD-II et autres sources selon le véhicule).

Cette approche offre davantage de liberté graphique et matérielle, mais implique de comprendre et, si nécessaire, de reproduire les échanges du MFD d'origine. Elle présente donc un risque fonctionnel supérieur.

Dans les deux cas, le principe d'architecture Blobora reste de séparer :
- l'acquisition des données véhicule ;
- la normalisation via Vehicle API ;
- le rendu graphique ;
- les éventuelles fonctions de compatibilité avec l'électronique d'origine.

Aucune commande ou écriture sur les réseaux du véhicule ne doit être activée par défaut. Toute éventuelle émulation devra faire l'objet d'une étude de sûreté et de tests isolés avant un essai sur véhicule.

## 6. Conditions de réouverture de l'étude

Le chantier pourra être repris lorsque :
- l'acquisition VAN sur la 307 sera suffisamment documentée et validée ;
- le fonctionnement et les dépendances de l'afficheur d'origine seront mieux compris ;
- un afficheur MFD de référence pourra être inspecté et mesuré sans immobiliser le véhicule ;
- les dimensions du logement et les caractéristiques de la dalle seront relevées ;
- un prototype de laboratoire permettra de tester l'écran sans intervention sur le faisceau du véhicule.

## 7. Références

- [VanLiveConnect — PSA VAN bus Live Connect](https://github.com/0xCAFEDECAF/VanLiveConnect)
- [Arduino Peugeot CAN — Peugeot 207 CAN bus sketch](https://github.com/alexandreblin/arduino-peugeot-can)
- [PSAVanCanBridge](https://github.com/morcibacsi/PSAVanCanBridge) — passerelle VAN/CAN étudiée pour le chantier d'acquisition de la 307.

---

**Rappel :** cette fiche décrit une idée future. Elle ne constitue ni une spécification matérielle validée, ni une instruction de câblage, ni une décision de retirer l'afficheur multifonction d'origine.
