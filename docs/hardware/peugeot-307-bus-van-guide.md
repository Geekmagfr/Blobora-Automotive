# Le bus VAN de la Peugeot 307 et son raccordement à un autoradio Android

> **Statut :** document d'étude, sans validation matérielle. Aucun montage n'a été réalisé ni testé sur le véhicule. Les brochages repris ici viennent des documents déjà cités dans le dépôt ; ils doivent être vérifiés sur le véhicule exact avant tout raccordement (voir le [plan J7.1](j7-1-peugeot-307-installation.md)).
>
> **Rédaction :** 13/12/2026. Sigles et termes : voir le [glossaire](../GLOSSAIRE.md).

Ce guide se lit à deux niveaux :
- la **partie 1** explique, sans prérequis, comment les équipements de la 307 communiquent et ce qu'il faut ajouter pour afficher leurs informations sur un autoradio Android ;
- la **partie 2** détaille la couche physique, le format des trames, le matériel, les interfaces et les protocoles internes de la chaîne proposée.

Objectif visé : afficher dans le Launcher Blobora les informations du bus VAN Confort (ordinateur de bord, températures, portes, climatisation, radio…) et récupérer les commandes au volant, **en lecture seule**.

---

# Partie 1 — Comprendre sans être électronicien

## 1.1 Une voiture, plusieurs réseaux

Une voiture des années 2000 n'est plus câblée « un fil par fonction ». Ses boîtiers électroniques (les **calculateurs**) échangent des messages sur des **bus** : une paire de fils partagée, sur laquelle chacun parle à son tour, un peu comme une conversation téléphonique à plusieurs.

La Peugeot 307 phase 1 appartient à la génération PSA **AEE2001**, qui combine deux familles de bus :
- **CAN** pour le moteur et les fonctions rapides ;
- **VAN**, un bus propre à PSA et Renault, pour le confort (**VAN Confort** : autoradio, écran, climatisation) et la carrosserie (**VAN Carrosserie** : ouvrants, alarme, selon les équipements).

Au centre se trouve le **BSI** (Boîtier de Servitude Intelligent). Il commande une grande partie de l'électricité de la voiture et sert de **passerelle** : il relaie certaines informations d'un réseau à l'autre (par exemple la vitesse, mesurée côté moteur, transmise à l'écran du tableau de bord).

```mermaid
flowchart LR
    subgraph MOTEUR["Réseau CAN moteur"]
        ECU["Calculateur moteur"]
        ABS["ABS / ESP<br/>(selon équipement)"]
    end
    BSI(["BSI<br/>Boîtier de Servitude Intelligent<br/>(passerelle)"])
    subgraph CONFORT["VAN Confort"]
        EMF["Écran multifonction<br/>(EMF)"]
        RADIO["Autoradio<br/>(RD3 d'origine)"]
        CLIM["Climatisation<br/>régulée"]
        AUTRE["Autres équipements<br/>de confort"]
    end
    subgraph CARROSSERIE["VAN Carrosserie"]
        OUV["Équipements de carrosserie<br/>(selon équipement)"]
    end
    DIAG["Prise de diagnostic<br/>(OBD-II)"]
    ECU <--> BSI
    ABS <--> BSI
    BSI <--> EMF
    BSI <--> RADIO
    BSI <--> CLIM
    BSI <--> AUTRE
    BSI <--> OUV
    DIAG -.->|"diagnostic"| BSI
    DIAG -.->|"diagnostic moteur"| ECU
```

*Schéma de principe. La liste exacte des équipements de chaque réseau et le câblage de la prise de diagnostic dépendent de la version du véhicule : ils sont à confirmer sur le schéma électrique correspondant au VIN.*

## 1.2 Pourquoi la prise OBD ne suffit pas

La **prise OBD-II** (sous le tableau de bord) est une porte d'entrée réservée au **diagnostic**. Avec un boîtier OBD classique, on peut interroger le calculateur moteur sur des paramètres normalisés (régime, température d'eau…). On ne « voit » pas pour autant les messages du VAN Confort : l'ordinateur de bord, les portes ou les touches de la radio n'y circulent pas.

C'est pourquoi le projet sépare deux voies (voir [Réseaux véhicule](../VEHICLE_NETWORKS.md)) :
- **OBD-II** pour les paramètres moteur normalisés ;
- **VAN** pour le confort et la carrosserie, en écoutant directement le bus.

## 1.3 Où écouter le VAN : derrière l'autoradio

Sur la 307 VAN, l'autoradio d'origine (RD3) est lui-même branché sur le VAN Confort : les deux fils du bus arrivent sur son connecteur ISO. Quand on le remplace par un autoradio Android, ces fils restent disponibles **derrière l'autoradio**, au même endroit que l'alimentation. C'est l'emplacement le plus pratique pour une écoute.

**À vérifier avant tout :** si l'autoradio d'origine était un **RD4**, la voiture est déjà en CAN de confort et ce guide ne s'applique pas tel quel.

```mermaid
flowchart TD
    Q1{"Quel était l'autoradio<br/>d'origine ?"}
    Q1 -->|"RD3 ou RB3"| VAN["Réseau de confort VAN<br/>→ ce guide s'applique"]
    Q1 -->|"RD4"| CAN["Réseau de confort CAN (AEE2004)<br/>→ autre profil véhicule"]
    Q1 -->|"Inconnu"| ID["Identifier : date de fabrication,<br/>étiquette BSI, connecteur radio,<br/>outil de diagnostic"]
    ID --> Q1
```

## 1.4 Ce qu'il faut ajouter

Un autoradio Android ne sait pas lire le VAN. Il faut une petite **carte électronique** qui fait l'interprète :

1. Elle **écoute** les deux fils du bus grâce à un composant appelé **transceiver**, qui convertit les signaux du bus en signaux compréhensibles par un microcontrôleur.
2. Un **microcontrôleur** (un ESP32) reconnaît les messages (**trames**), vérifie qu'ils sont intacts et les met en forme.
3. Il les **envoie à l'autoradio** par un câble USB.
4. Sur l'autoradio, le **Launcher Blobora** traduit ces messages en informations lisibles (« porte conducteur ouverte », « 6,4 l/100 km »).

```mermaid
flowchart LR
    BUS["Bus VAN Confort<br/>(2 fils)"] -->|"écoute seule"| CARTE["Carte d'interface<br/>transceiver + ESP32"]
    CARTE -->|"câble USB"| HU["Autoradio Android"]
    HU --> APP["Launcher Blobora<br/>affichage + commandes"]
```

**Lecture seule :** la carte proposée n'envoie **rien** sur le bus. Elle se comporte comme un auditeur discret. C'est une règle du projet (voir [Réseaux véhicule §7](../VEHICLE_NETWORKS.md)) et une précaution : un message mal formé envoyé sur le VAN peut perturber le BSI, l'écran ou la climatisation.

## 1.5 Les commandes au volant

Sur la 307 VAN, les touches de la commande radio sous le volant ne sont pas de simples interrupteurs reliés à l'autoradio : leurs appuis sont transmis sous forme de **messages numériques**. Les autoradios Android savent « apprendre » des commandes au volant à résistances (fils KEY1/KEY2), mais ils ne voient pas ces messages.

Avec la carte d'écoute, les appuis deviennent des événements que le Launcher peut transformer en actions : piste suivante, volume, etc. Le chemin exact de ces messages (directement sur le VAN Confort ou relayés par le BSI) et leur format sont **à confirmer par capture** sur le véhicule.

Sans carte d'écoute, un **boîtier d'interface du commerce** (Connects2 `CTSPG006.2`, KARAA `SW1PSAV`) traduit ces messages en signal résistif pour `KEY1`/`KEY2` ; il ne transmet en revanche aucune donnée du VAN à Blobora. Références, câblage, apprentissage et comparaison avec une carte ESP32 : voir [Commandes au volant de la 307](peugeot-307-commandes-au-volant.md).

## 1.6 L'alimentation et l'allumage

Un autoradio Android attend en général un fil **ACC** (« accessoires ») qui passe à 12 V quand on met le contact. Sur la 307 VAN, le connecteur radio ne fournit pas d'après-contact classique : la documentation amont décrit un fil **+VAN**, activé au **déverrouillage** et coupé après une temporisation.

Deux possibilités, à valider :
- utiliser le **+VAN** : l'autoradio s'allume à l'ouverture de la voiture et s'éteint après la temporisation ;
- prendre un **après-contact (APC)** dans la boîte à fusibles : l'autoradio suit la clé.

Dans les deux cas, la carte d'interface doit se mettre en **veille** quand le bus se tait, pour ne pas vider la batterie.

Les boîtiers de commandes au volant du commerce génèrent eux-mêmes un après-contact pour l'autoradio ; une carte qui les remplace doit reprendre cette fonction ([Commandes au volant §4.3](peugeot-307-commandes-au-volant.md)).

## 1.7 Ce qui reste à vérifier sur la voiture

- Autoradio d'origine (RD3 ou RD4) et date de fabrication exacte.
- Brochage réel du connecteur radio, mesuré et confronté au schéma du VIN.
- Fonctionnement de l'écran multifonction et de la climatisation après le montage.
- Liste des messages réellement présents sur le bus, par capture.
- Consommation en veille.

---

# Partie 2 — Volet technique

## 2.1 Architecture électrique AEE2001 (rappel)

| Réseau | Rôle | Débit indiqué par les projets amont | Accès envisagé |
|---|---|---|---|
| CAN inter-systèmes | Moteur, freinage, BSI | à confirmer | Non (hors périmètre) |
| VAN Confort | Autoradio, EMF, climatisation, ordinateur de bord | 125 kbit/s | **Oui, écoute** au connecteur radio |
| VAN Carrosserie | Ouvrants, alarme, équipements de carrosserie | 62,5 kbit/s | Non pour l'instant (non géré par VanBus ; esp32_rmt_van_rx sait le lire) |
| Diagnostic | Prise OBD-II vers BSI et calculateurs | selon protocole | Voie OBD-II séparée ([ADR-0016](../DECISIONS.md)) |

Les signaux de carrosserie déjà documentés pour le profil (portes, coffre, capot) sont décodés par PSAVanCanBridge à partir de messages du BSI ; le réseau sur lequel ils sont lus doit être confirmé pour la 307 (voir [profil véhicule](../vehicles/peugeot-307-2004-aee2001.md)).

## 2.2 Couche physique du VAN

- **Deux fils, DATA et DATAB**, qui portent le même signal en opposition (liaison différentielle). Le récepteur compare les deux fils, ce qui rejette les parasites communs. La littérature décrit un mode dégradé capable de fonctionner sur un seul fil.
- **États dominant et récessif**, comme sur le CAN : un état dominant écrase un état récessif. C'est ce qui permet l'arbitrage sans perte.
- **Accès au bus CSMA/CD** avec arbitrage bit à bit sur l'identifiant : l'équipement qui envoie l'identifiant le plus prioritaire continue, les autres se taisent et réessaient.
- **Codage E-Manchester** : les bits sont transmis en NRZ par groupes de 4, suivis d'un élément de synchronisation de type Manchester. Un groupe de 4 bits occupe donc 5 éléments de temps (TS), soit environ 20 % de surcoût, ce qui permet au récepteur de rester synchronisé sans horloge séparée.

**Lire le VAN avec un transceiver CAN.** Les projets amont utilisent un transceiver CAN (SN65HVD230 en 3,3 V, ou MCP2551 en 5 V avec adaptation de niveau) comme simple **récepteur différentiel**. Le décodage E-Manchester et le découpage des trames sont faits par logiciel :
- **VanBus** mesure les fronts par interruptions GPIO (ESP8266, ESP32) ;
- **esp32_rmt_van_rx** utilise le périphérique **RMT** de l'ESP32, qui horodate les impulsions en matériel.

Le raccordement exact (quelle broche du transceiver sur DATA, laquelle sur DATAB) est donné par les schémas des projets amont : le reprendre de ces schémas, ne pas le déduire.

## 2.3 Format d'une trame VAN

```mermaid
flowchart LR
    SOF["SOF<br/>début de trame"] --> IDEN["IDEN<br/>12 bits<br/>identifiant + priorité"]
    IDEN --> COM["COM<br/>4 bits<br/>EXT · RAK · R/W · RTR"]
    COM --> DATA["DATA<br/>0 à 28 octets"]
    DATA --> FCS["FCS<br/>15 bits<br/>CRC"]
    FCS --> EOD["EOD<br/>fin des données"]
    EOD --> ACK["ACK<br/>acquittement"]
    ACK --> EOF["EOF<br/>fin de trame"]
```

| Champ | Taille | Rôle |
|---|---|---|
| SOF (*Start Of Frame*, début de trame) | 10 TS | Préambule et synchronisation |
| IDEN (*Identifier*, identifiant) | 12 bits | Nature du message et priorité d'arbitrage |
| COM (*Command*, commande) | 4 bits | EXT (réservé), RAK (demande d'acquittement), R/W (lecture/écriture), RTR (demande de réponse) |
| DATA (données) | 0 à 28 octets | Contenu du message |
| FCS (*Frame Check Sequence*, séquence de contrôle) | 15 bits | CRC de contrôle d'intégrité |
| EOD (*End Of Data*, fin des données) | quelques TS | Fin de la partie émise par l'émetteur |
| ACK (*Acknowledge*, acquittement) | quelques TS | Acquittement par un récepteur si RAK est demandé |
| EOF (*End Of Frame*, fin de trame) | quelques TS | Fin de trame, suivie d'un espace inter-trames |

**Réponse dans la trame.** Avec le bit RTR, un équipement peut envoyer une trame sans données et un autre la compléter dans la foulée. Un récepteur passif doit donc s'attendre à voir des trames dont les données ont été écrites par un autre équipement que celui qui a émis l'identifiant.

**Ce que ce document ne fixe pas :** les valeurs d'IDEN et la signification des octets. Elles sont documentées par les projets amont (listes d'IDEN de VanBus, gestionnaires AEE2001 de PSAVanCanBridge) et doivent être **confirmées par capture sur la 307**. Le projet n'invente aucune trame ([CLAUDE.md §4](../../CLAUDE.md)).

## 2.4 Chaîne matérielle proposée (candidate)

```mermaid
flowchart TB
    subgraph VEHICULE["Véhicule"]
        direction LR
        BSI["BSI"] --- BUSV["VAN Confort<br/>DATA / DATAB"] --- ISOA["Connecteur radio ISO bloc A<br/>2 : VAN DATA · 3 : VAN DATAB<br/>4 : +VAN · 7 : +12 V permanent<br/>8 : masse"]
    end
    subgraph HARNAIS["Faisceau réversible"]
        Y["Dérivation ISO mâle / femelle<br/>(sans coupe)"]
    end
    subgraph CARTE["Carte d'interface VAN (à concevoir ou assembler)"]
        direction LR
        PROT["Protections<br/>fusible · TVS<br/>anti-inversion"] --> ALIM["Convertisseur<br/>12 V → 5 V / 3,3 V<br/>gamme automobile"] --> MCU["ESP32<br/>(RMT ou GPIO)"]
        TRX["Transceiver SN65HVD230<br/>récepteur seul"] -->|"RX logique"| MCU
        MCU --> USB["USB<br/>(CDC natif ou<br/>pont USB-série)"]
    end
    subgraph AUTORADIO["Autoradio Android"]
        direction LR
        HOST["Port USB hôte (OTG)"] --> LCH["Launcher Blobora"]
    end
    ISOA --> Y
    Y -->|"DATA / DATAB"| TRX
    Y -->|"+12 V et masse"| PROT
    Y -->|"faisceau d'origine"| AUTORADIO
    USB -->|"câble USB"| HOST
```

Les numéros de broches du bloc A sont ceux documentés par PSAVanCanBridge et repris dans le [plan J7.1 §3](j7-1-peugeot-307-installation.md) ; ils restent à mesurer sur le véhicule.

### Nomenclature indicative (aucun achat engagé)

| Élément | Exemple | Rôle | Points d'attention |
|---|---|---|---|
| Microcontrôleur | ESP32 (classique) ou ESP32-S3 | Décodage des trames, envoi USB | La prise en charge de l'ESP32-S3 par VanBus et esp32_rmt_van_rx est à vérifier ; sinon ESP32 classique avec pont USB-série |
| Transceiver | SN65HVD230 (3,3 V) | Réception différentielle | Émetteur neutralisé, voir §2.5 |
| Alimentation | Convertisseur abaisseur à large plage d'entrée | 12 V voiture → 5 V / 3,3 V | Tenue aux transitoires du réseau de bord, rendement, courant de veille |
| Protections | Fusible, diode TVS, protection contre l'inversion de polarité | Survie électrique | Dimensionner après mesure de la consommation |
| Connecteur bus | Dérivation ISO mâle/femelle | Accès sans couper le faisceau | Vérifier le connecteur réellement monté |
| Connecteur carte | JST XH ou équivalent à verrouillage | Liaison faisceau ↔ carte | Détrompage, tenue aux vibrations |
| Liaison autoradio | Câble USB court et blindé | Données (et éventuellement alimentation) | Port hôte OTG de l'autoradio à vérifier |
| Boîtier | Boîtier isolant fixé | Protection mécanique | Pas de carte nue derrière la façade |

### Connecteurs rencontrés

| Connecteur | Où | Remarque |
|---|---|---|
| ISO 10487 bloc A (8 broches) | Derrière l'autoradio | Alimentations et, sur PSA VAN, les deux fils du bus |
| ISO 10487 bloc B (8 broches) | Derrière l'autoradio | Haut-parleurs, non concerné |
| Connecteur de l'EMF | Derrière l'écran multifonction | Ne pas toucher : l'écran reste en place |
| Quadlock | Véhicules AEE2004 et autoradios RD4 | Non concerné sur une 307 VAN |
| JST XH6 | Cartes PSAVanCanBridge ≥ 1.5 | Brochage propre à chaque révision ([J7.1 §5](j7-1-peugeot-307-installation.md)) |
| USB-A / USB-C | Carte ↔ autoradio | Données série |

## 2.5 Garantir la lecture seule par le matériel

Le logiciel ne doit pas être la seule barrière. Sur la carte candidate :
- la broche d'émission du transceiver (entrée « D » du SN65HVD230) est **reliée au niveau récessif** et **non connectée** au microcontrôleur ;
- le transceiver peut être placé en mode veille (broche Rs) où l'émetteur est coupé et le récepteur reste actif : **à confirmer sur la fiche technique** avant d'en faire une garantie ;
- aucun contrôleur VAN émetteur (TSS463) n'est monté.

Cette conception rend toute émission impossible sans modifier la carte, ce qui répond à l'exigence « auditer la passerelle, pas seulement l'API » ([plan passerelle §3](vehicle-gateway-plan.md)).

## 2.6 Interfaces et protocoles internes

### Micrologiciel de la carte

```mermaid
flowchart TB
    RX["Réception physique<br/>RMT ou interruptions GPIO"] --> DEC["Décodage E-Manchester<br/>et découpage des trames"]
    DEC --> CRC{"CRC valide ?"}
    CRC -->|"non"| ERR["Compteur d'erreurs<br/>(remonté en statistique)"]
    CRC -->|"oui"| FILT["Filtre facultatif<br/>par IDEN"]
    FILT --> TS["Horodatage<br/>(horloge de la carte)"]
    TS --> SER["Sérialisation<br/>JSON Lines"]
    SER --> OUT["USB CDC / UART"]
    WD["Surveillance d'activité<br/>du bus"] -->|"bus muet"| SLEEP["Veille"]
```

**Choix proposé : la carte transmet les trames, Android les interprète.** La carte vérifie, horodate et transmet chaque trame valide sans en connaître le sens. Le décodage (quel octet de quel IDEN donne la température) vit dans le fournisseur Android et dans le profil du véhicule. Ainsi :
- une correction de décodage ne demande pas de reflasher la carte ;
- le décodage peut être livré dans un pack de profil véhicule (ID-13) ;
- la même carte sert à toutes les voitures VAN.

Le débit reste faible au regard d'une liaison USB : le VAN Confort transporte quelques centaines de trames par seconde au plus (à mesurer).

### Protocole carte → Android (proposition, version 0)

Liaison série USB CDC, texte UTF-8, **un objet JSON par ligne**. Valeurs ci-dessous **fictives**, à titre d'illustration.

```json
{"type":"hello","protocol":0,"firmware":"0.1.0","bus":"van-confort","bitrate":125000}
{"type":"frame","t_us":1234567,"iden":"0x000","com":"0x0","data":"00 11 22","crc_ok":true}
{"type":"stats","t_us":2234567,"frames":812,"crc_errors":3,"dropped":0}
{"type":"bus","t_us":3234567,"state":"silent"}
```

| Type | Sens | Contenu |
|---|---|---|
| `hello` | carte → Android | Version du protocole et du micrologiciel, bus écouté, débit |
| `frame` | carte → Android | Trame valide : horodatage carte, IDEN, COM, données en hexadécimal |
| `stats` | carte → Android | Compteurs périodiques : trames, erreurs CRC, pertes |
| `bus` | carte → Android | Changement d'état du bus (actif, muet) |

Aucune commande Android → carte n'est prévue dans la version 0, hormis éventuellement une demande de `hello`. Un format binaire plus compact pourra remplacer le texte si les mesures le justifient.

### Côté Android et architecture Blobora

```mermaid
flowchart TB
    subgraph ANDROID["Autoradio Android"]
        direction TB
        USBM["UsbManager<br/>(API Android USB hôte)"]
        SERIAL["Pilote série USB<br/>(ex. usb-serial-for-android)"]
        PROV["Fournisseur PSA_VAN<br/>(DataProvider)"]
        PROF["Profil 307 AEE2001<br/>table IDEN → signaux"]
        HUB["Data Hub<br/>arbitrage multi-sources"]
        VAPI["Vehicle API<br/>signaux sémantiques"]
        UI["Launcher : widgets,<br/>ordinateur de bord, portes"]
        MEDIA["Actions médias<br/>(commandes au volant)"]
        USBM --> SERIAL --> PROV
        PROF --> PROV
        PROV -->|"observations typées<br/>unité · qualité · TTL"| HUB --> VAPI
        VAPI --> UI
        VAPI --> MEDIA
    end
```

Cette chaîne respecte la règle d'architecture **UI → Vehicle API → Data Hub → DataProvider → matériel** ([ARCHITECTURE.md](../ARCHITECTURE.md)) :
- seul le fournisseur voit les trames ; les extensions ne reçoivent que des signaux sémantiques ;
- une **capture brute** destinée au développement (relevé des IDEN propres à la 307) reste un outil de diagnostic du fournisseur, jamais exposé aux extensions ;
- chaque observation porte valeur, unité, validité, qualité, fournisseur (`PSA_VAN`), origine (`OEM_SPECIFIC`), profil, horodatage et TTL ([VEHICLE_NETWORKS §4](../VEHICLE_NETWORKS.md)).

### Commandes au volant : de l'appui à l'action

```mermaid
sequenceDiagram
    autonumber
    participant SW as Commande sous volant
    participant BUS as Bus VAN Confort
    participant C as Carte d'interface
    participant P as Fournisseur PSA_VAN
    participant L as Launcher
    participant M as Lecteur média actif
    SW->>BUS: appui transmis en trame (format à confirmer)
    BUS->>C: trame reçue, CRC vérifié
    C->>P: {"type":"frame", ...} via USB
    P->>P: profil 307 : trame → événement « piste suivante »
    P->>L: événement sémantique (contrat à définir)
    L->>M: MediaController.transportControls.skipToNext()
```

Côté Android, sans droits système :
- **médias** : `MediaSessionManager` et `MediaController` permettent de piloter la session média active ; l'accès aux sessions demande la permission d'écoute des notifications accordée par l'utilisateur ;
- **volume** : `AudioManager.adjustStreamVolume` ;
- l'injection de touches système exige un autoradio rooté ou une application signée système, hors périmètre.

Une autre voie, sans application, consiste à émuler une commande résistive sur `KEY1`/`KEY2` pour l'apprentissage du volant de l'autoradio : voir [Commandes au volant §4.2](peugeot-307-commandes-au-volant.md).

**Limite de contrat :** la Vehicle API v1 ne définit pas d'événement « touche pressée ». Les commandes au volant demandent une extension de contrat, à traiter dans une tâche dédiée (piste [ID-05](../../IDEES.md)).

### États d'alimentation

```mermaid
stateDiagram-v2
    [*] --> Verrouillee
    Verrouillee --> BusActif: déverrouillage (+VAN actif)
    BusActif --> Contact: clé sur contact
    Contact --> BusActif: contact coupé
    BusActif --> Temporisation: verrouillage
    Temporisation --> Verrouillee: fin de temporisation, bus muet
    Verrouillee --> VeilleCarte: carte en veille
    VeilleCarte --> BusActif: réveil sur activité du bus
```

*Séquence à mesurer sur le véhicule : instant d'activation du +VAN, durée de la temporisation, activité du bus contact coupé.*

## 2.7 Projets open source de référence

| Dépôt | Licence | Plateforme | Émission | Apport pour Blobora |
|---|---|---|---|---|
| [VanBus](https://github.com/0xCAFEDECAF/VanBus) | MIT | ESP8266, ESP32 (Arduino) | Lecture et écriture (lecture seule possible avec `VanBusRx`) | Réception des trames VAN Confort, vérification et réparation du CRC |
| [VanLiveConnect](https://github.com/0xCAFEDECAF/VanLiveConnect) | MIT | ESP8266, ESP32 | Non indiqué dans le README | Décodage complet (ordinateur de bord, radio, alertes…) et diffusion WebSocket JSON ; développé sur une 406 |
| [esp32_rmt_van_rx](https://github.com/morcibacsi/esp32_rmt_van_rx) | MIT | ESP32 | Réception seule | Lecture par RMT ; VAN Confort et Carrosserie en même temps |
| [PSAVanCanBridge](https://github.com/morcibacsi/PSAVanCanBridge) | Firmware : non indiquée ; matériel : GPL-3.0 | ESP32 (ESP-IDF) | Oui (passerelle) | Testé sur une 307 SW 2004 ; référence pour les messages BSI, la commande sous volant, la climatisation |
| [arduino_tss463_van](https://github.com/morcibacsi/arduino_tss463_van) | à vérifier | Arduino | Oui | Hors périmètre (émission) |
| [VanAnalyzer](https://github.com/morcibacsi/VanAnalyzer) | à vérifier | Saleae Logic | — | Analyse des captures à l'analyseur logique sur banc |

Le Launcher prépare la consommation de payloads déjà reçus par IDEN. Des décodeurs Kotlin couvrent `0x8A4`, `0x564`, `0x664`, `0x4FC`, `0x464`, `0x4DC` et `0x824`. Les messages Radio et Navigation sont écartés ; les états de climatisation sont intégrés. Aucun transport de passerelle ni relevé sur la 307 n’est inclus ; les codes restent à qualifier. Voir [Récepteur VAN passif](../adapters/psa-van-recepteur-passif.md) et la page Auto Cloud « Documentation VAN ».

La comparaison détaillée et la recommandation sont dans [Récepteur VAN passif](../adapters/psa-van-recepteur-passif.md). L'audit de licence est dans [OSS_AUDIT.md](../OSS_AUDIT.md).

## 2.8 Sécurité

- **Aucune émission** sur le VAN ou le CAN depuis Blobora ou la carte ; `vehicle.write`, `can.write` restent désactivés.
- **Faisceau réversible**, sans coupe ; l'écran multifonction d'origine reste branché (il génère des messages nécessaires à d'autres équipements, selon VanLiveConnect et PSAVanCanBridge).
- **Banc d'abord** : alimentation de laboratoire limitée en courant, puis véhicule à l'arrêt ([J7.1 §7](j7-1-peugeot-307-installation.md)).
- **Pas de Wi-Fi ouvert** : la liaison USB évite un point d'accès à mot de passe par défaut. Si un lien sans fil est ajouté plus tard, il doit être authentifié et chiffré.
- **Données personnelles** : le VIN et les trajets ne sortent pas du véhicule sans consentement.

## 2.9 Références

- [PSAVanCanBridge — README v3](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/readme.md)
- [Commandes au volant de la 307 : boîtiers du commerce et carte ESP32](peugeot-307-commandes-au-volant.md)
- [VanBus — README](https://github.com/0xCAFEDECAF/VanBus)
- [VanLiveConnect — README](https://github.com/0xCAFEDECAF/VanLiveConnect)
- [esp32_rmt_van_rx — README](https://github.com/morcibacsi/esp32_rmt_van_rx)
- Norme ISO 11519-3 (VAN) ; fiche technique du contrôleur Atmel TSS463 ; travaux de Graham Auld sur le protocole VAN (liens dans le README de VanBus).

Dépôts consultés le 13/12/2026 ; revérifier version et licence avant toute réutilisation.
