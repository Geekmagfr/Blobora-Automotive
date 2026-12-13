# Glossaire — réseaux véhicule, électronique embarquée et Android

Ce glossaire explique les sigles et termes techniques utilisés dans la documentation de Blobora Automotive. Pour chaque sigle anglais, la forme développée est suivie de son équivalent français.

**Comment lire une entrée :** **SIGLE** — *forme développée originale* (équivalent français) : explication.

## Véhicule et architecture PSA

| Terme | Signification |
|---|---|
| **AEE2001, AEE2004, AEE2010** | **A**rchitecture **É**lectrique et **É**lectronique (sigle français PSA) suivie de l'année de la génération. Désigne l'organisation des calculateurs et des réseaux d'une génération de véhicules. La Peugeot 307 phase 1 relève de l'AEE2001 (réseaux VAN + CAN) ; l'AEE2004 passe au tout-CAN. |
| **APC** | **A**près **C**ontact (sigle français) : alimentation 12 V présente seulement quand la clé est tournée. |
| **BSI** | **B**oîtier de **S**ervitude **I**ntelligent (sigle français PSA). Calculateur central de la voiture : il gère l'éclairage, les essuie-glaces, la condamnation des portes, l'alimentation des équipements, et fait passerelle entre les réseaux (CAN moteur, VAN Confort, VAN Carrosserie). |
| **Calculateur** | Boîtier électronique qui pilote une fonction (moteur, ABS, climatisation…). En anglais : *ECU*. |
| **Combiné** | Bloc d'instruments derrière le volant (compteur, compte-tours, voyants). |
| **COM2000** | Module de commutation sous volant de PSA (nom commercial) : il regroupe les commodos (éclairage, essuie-glaces) et, selon la version, la commande radio sous volant. |
| **ECU** | *Electronic Control Unit* (calculateur électronique). |
| **EMF** | **É**cran **M**ulti**F**onction (sigle français PSA). Afficheur au centre du tableau de bord (heure, température extérieure, radio, ordinateur de bord). En anglais : *MFD*. |
| **Faisceau** | Ensemble de fils regroupés qui relient les équipements entre eux. |
| **MFD** | *Multi-Function Display* (afficheur multifonction) ; voir EMF. |
| **ODB / Ordinateur de bord** | Fonction de l'EMF qui affiche consommation, autonomie et distance parcourue (à ne pas confondre avec OBD). |
| **RD3, RD4** | Références d'autoradios d'origine PSA. Le RD3 (ou RB3) est relié au réseau VAN ; le RD4 au réseau CAN. Le modèle d'origine indique donc le réseau de confort de la voiture. |
| **VIN** | *Vehicle Identification Number* (numéro d'identification du véhicule, case E du certificat d'immatriculation). Donnée personnelle : ne jamais la publier. |
| **+VAN / VAN+** | Alimentation 12 V commandée par la voiture sur le connecteur radio : elle s'active au déverrouillage et se coupe après une temporisation. Ce n'est pas un « après contact ». |

## Réseaux et protocoles du véhicule

| Terme | Signification |
|---|---|
| **ACK** | *Acknowledge* (acquittement) : champ d'une trame par lequel un récepteur confirme la bonne réception. |
| **Arbitrage** | Règle qui décide quel équipement parle quand deux commencent en même temps. Sur VAN et CAN, l'identifiant le plus prioritaire gagne sans détruire la trame. |
| **Bus** | Paire de fils partagée par plusieurs équipements, qui y échangent des messages à tour de rôle. |
| **CAN** | *Controller Area Network* (réseau de contrôleurs). Bus série très répandu dans l'automobile depuis les années 1990, normalisé ISO 11898. |
| **CAN FD** | *CAN with Flexible Data-rate* (CAN à débit flexible) : évolution du CAN, plus rapide et avec des trames plus longues. |
| **COM (champ)** | *Command* (commande) : 4 bits d'une trame VAN qui précisent sa nature (lecture/écriture, demande d'acquittement, demande de réponse). |
| **CRC** | *Cyclic Redundancy Check* (contrôle de redondance cyclique) : somme de contrôle qui permet de détecter une trame abîmée. |
| **CSMA/CD** | *Carrier Sense Multiple Access with Collision Detection* (accès multiple avec écoute de la porteuse et détection de collision) : méthode d'accès au bus utilisée par le VAN et le CAN. |
| **DATA / DATAB** | Les deux fils du bus VAN. Ils transportent le même signal en opposition, ce qui résiste mieux aux parasites. |
| **Dominant / récessif** | Les deux états électriques d'un bus. L'état dominant l'emporte toujours sur l'état récessif ; c'est la base de l'arbitrage. |
| **E-Manchester** | *Enhanced Manchester* (Manchester amélioré) : codage du VAN qui ajoute un élément de synchronisation tous les 4 bits. |
| **EOBD** | *European On-Board Diagnostics* (diagnostic embarqué européen) : déclinaison européenne de l'OBD-II, obligatoire sur les véhicules essence depuis 2001 et diesel depuis 2004. |
| **EOD, EOF, SOF** | *End Of Data*, *End Of Frame*, *Start Of Frame* (fin de données, fin de trame, début de trame) : champs qui délimitent une trame. |
| **FCS** | *Frame Check Sequence* (séquence de contrôle de trame) : le CRC d'une trame VAN. |
| **IDEN** | *Identifier* (identifiant) : 12 bits en tête d'une trame VAN qui disent de quoi elle parle (heure, portes, radio…) et fixent sa priorité. |
| **ISO 11519-3** | Norme internationale décrivant le VAN. |
| **K-Line / ligne K** | Ligne de diagnostic série à un fil (ISO 9141, ISO 14230). |
| **NRZ** | *Non-Return to Zero* (non-retour à zéro) : codage où chaque bit garde son niveau pendant toute sa durée. |
| **OBD-II** | *On-Board Diagnostics, 2nd generation* (diagnostic embarqué de deuxième génération) : norme d'accès au diagnostic moteur par une prise sous le tableau de bord. Ce n'est **pas** un accès à tous les réseaux de la voiture. |
| **PID** | *Parameter IDentifier* (identifiant de paramètre) : numéro d'une donnée moteur normalisée lisible en OBD-II (régime, vitesse…). |
| **RAK** | *Request AcKnowledge* (demande d'acquittement) : bit du champ COM d'une trame VAN. |
| **RTR** | *Remote Transmission Request* (demande de transmission à distance) : bit qui demande à un autre équipement de remplir la trame avec ses données. |
| **Réponse dans la trame** | Particularité du VAN : un équipement interrogé peut ajouter ses données dans la trame même qui l'interroge. |
| **Trame** | Message élémentaire échangé sur un bus (identifiant, données, contrôle). |
| **TS** | *Time Slot* (élément de temps) : plus petite unité de durée sur le bus VAN. |
| **VAN** | *Vehicle Area Network* (réseau local du véhicule). Bus développé par PSA et Renault dans les années 1990, normalisé ISO 11519-3. PSA l'utilise pour le confort (VAN Confort) et la carrosserie (VAN Carrosserie) jusqu'à l'AEE2004. |

## Électronique et matériel

| Terme | Signification |
|---|---|
| **BOM** | *Bill Of Materials* (nomenclature) : liste des composants d'une carte. |
| **Buck / convertisseur abaisseur** | Circuit qui transforme le 12 V de la voiture en 5 V ou 3,3 V avec un bon rendement. |
| **CDC** | *Communication Device Class* (classe de périphérique de communication) : mode USB qui fait apparaître une carte comme un port série. |
| **ESP32, ESP8266** | Microcontrôleurs d'Espressif avec Wi-Fi intégré (Bluetooth pour l'ESP32). L'ESP32-S3 dispose d'un USB natif. |
| **GPIO** | *General Purpose Input/Output* (entrée-sortie à usage général) : broche programmable d'un microcontrôleur. |
| **ISO (connecteur)** | Connecteur d'autoradio normalisé (ISO 10487) : bloc A (alimentations, et sur PSA le VAN), bloc B (haut-parleurs). |
| **JST XH** | Famille de petits connecteurs de carte électronique au pas de 2,5 mm. |
| **Microcontrôleur** | Petit ordinateur sur une seule puce, qui exécute un programme unique (le micrologiciel). |
| **Micrologiciel** | Programme embarqué dans un microcontrôleur. En anglais : *firmware*. |
| **PCB** | *Printed Circuit Board* (circuit imprimé). |
| **Quadlock** | Connecteur d'autoradio à quatre blocs utilisé sur des véhicules plus récents (dont PSA AEE2004). |
| **RMT** | *Remote Control Transceiver* (émetteur-récepteur de télécommande) : périphérique de l'ESP32 qui mesure précisément des durées d'impulsions ; détourné pour lire le VAN. |
| **SoC, SoM** | *System on Chip* (système sur puce), *System on Module* (système sur module). |
| **Transceiver** | *Transmitter-receiver* (émetteur-récepteur) : composant qui convertit les signaux d'un bus (différentiels) en signaux logiques pour un microcontrôleur, et inversement. |
| **TSS463** | Contrôleur VAN d'Atmel (Microchip) qui gère le protocole VAN en matériel, notamment pour émettre. |
| **TVS** | *Transient Voltage Suppressor* (diode de suppression de surtensions) : protège contre les pointes de tension du réseau de bord. |
| **UART** | *Universal Asynchronous Receiver-Transmitter* (émetteur-récepteur asynchrone universel) : liaison série simple entre deux puces. |
| **ULP** | *Ultra Low Power* (très basse consommation) : coprocesseur de l'ESP32 qui fonctionne pendant la veille. |

## Android et logiciel

| Terme | Signification |
|---|---|
| **ACC** | *Accessory* (position accessoires) : fil d'allumage attendu par les autoradios Android pour s'allumer et s'éteindre. |
| **AP** | *Access Point* (point d'accès Wi-Fi). |
| **API** | *Application Programming Interface* (interface de programmation) : contrat par lequel un logiciel offre ses services à un autre. |
| **BLE** | *Bluetooth Low Energy* (Bluetooth à basse consommation). |
| **HTTP, HTTPS** | *HyperText Transfer Protocol (Secure)* (protocole de transfert hypertexte, sécurisé) : protocole du web. |
| **JSON** | *JavaScript Object Notation* (notation objet issue de JavaScript) : format texte d'échange de données structurées. |
| **JSON Lines** | Un objet JSON par ligne de texte : pratique pour un flux continu sur une liaison série. |
| **Launcher** | Application d'accueil d'Android (écran principal). |
| **mDNS** | *multicast Domain Name System* (résolution de noms locale par multidiffusion) : permet de joindre `nom.local` sans serveur DNS. |
| **OTA** | *Over-The-Air* (mise à jour à distance, sans fil). |
| **OTG** | *USB On-The-Go* : permet à un appareil Android d'agir comme hôte USB et d'accueillir un périphérique. |
| **SWC** | *Steering Wheel Controls* (commandes au volant). |
| **TLS** | *Transport Layer Security* (sécurité de la couche de transport) : chiffrement des échanges réseau (le « S » de HTTPS). |
| **TTL** | *Time To Live* (durée de validité) : durée pendant laquelle une valeur reste considérée comme fraîche. |
| **WebSocket** | Protocole de communication bidirectionnelle permanente au-dessus d'HTTP. |

## Licences

| Terme | Signification |
|---|---|
| **GPL-3.0** | *GNU General Public License v3* (licence publique générale GNU) : licence libre « copyleft » ; un dérivé distribué doit rester sous GPL. |
| **MIT** | Licence libre permissive du *Massachusetts Institute of Technology* : réutilisation libre si la mention de copyright est conservée. |
