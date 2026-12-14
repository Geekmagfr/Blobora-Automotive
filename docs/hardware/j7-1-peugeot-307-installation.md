# J7.1 — Matériel et plan d'installation Peugeot 307 SW 2004

> Document de préparation. Ce document ne constitue pas un schéma de câblage final validé pour un VIN donné. Ne pas brancher la carte sur le véhicule avant d'avoir confirmé le connecteur, la révision du PCB, le brochage du câble et le mode de fonctionnement avec le mainteneur du firmware.

## 1. Objectif du premier montage

Obtenir les états VAN/BSI de la Peugeot 307 SW phase 1 2004 et les exposer à Blobora via le Wi-Fi et l'API HTTP/JSON de PSAVanCanBridge.

Le premier montage doit :
- conserver l'autoradio Android aftermarket et l'afficheur multifonction d'origine ;
- éviter toute coupure du faisceau d'origine ;
- ne pas relier la sortie CAN du bridge au CAN du véhicule ;
- rester en lecture seule du point de vue de Blobora ;
- être démontable et réversible.

## 2. Matériel à acheter

### 2.1 Carte principale — choix recommandé

Acheter une carte PSAVanCanBridge assemblée et programmée, si le vendeur confirme qu'il s'agit d'une révision compatible v3.

Spécification à demander au vendeur :
- PCB **révision 1.7** de préférence (1.6 est également annoncée comme supportée par le firmware v3) ;
- ESP32-C6 SuperMini intégré ;
- firmware PSAVanCanBridge v3 compatible avec la révision ;
- configuration VAN-CAN AEE2001 activée ;
- connecteur et câble d'accouplement fournis ou référence exacte communiquée ;
- configuration du jumper de niveau logique CAN à 3,3 V ;
- terminaison CAN JP1/JP2 non activée pour l'installation PSA, sauf indication contraire du mainteneur.

Lien de vente indiqué par le projet : https://www.tindie.com/products/39807/

La page du vendeur doit être vérifiée au moment de la commande : prix, stock, révision du PCB, firmware et accessoires inclus peuvent évoluer. Ne pas acheter une carte générique ESP32-C6 ou un adaptateur CAN générique à la place du PCB dédié.

Le firmware v3 annonce le support des cartes v1.6 et v1.7. La carte v1.6 est conçue autour d'un ESP32-C6 SuperMini et de transceivers CAN TJA1042/TJA1050. Le dépôt matériel distingue chaque révision de PCB ; la révision exacte est donc importante.

### 2.2 Faisceau de raccordement

Ne pas commander un faisceau de conversion complet ISO-Quadlock prévu pour un RD4/RD43/RD45 sans vérifier qu'il correspond au montage existant : l'autoradio actuel est un modèle Android aftermarket.

À prévoir pour fabriquer un faisceau réversible :
- rallonge/adaptateur ISO mâle-femelle compatible avec les connecteurs réellement présents derrière l'autoradio ;
- connecteur de dérivation permettant d'accéder au bloc ISO-A sans couper le faisceau ;
- câble d'accouplement exact de la carte (à confirmer selon PCB v1.6/v1.7 et connecteur réellement monté) ;
- fils automobiles, sertissages et gaine de protection ;
- boîtier isolant et fixation mécanique ;
- alimentation de branche protégée, dimensionnée après mesure du courant consommé.

Le wiki logiciel décrit un faisceau AEE2001 vers AEE2004 comprenant ISO femelle, Quadlock, connecteur d'afficheur 12 broches et JST XH6. Ce faisceau est destiné à une conversion d'équipements. Il ne doit pas être acheté tel quel pour notre simple acquisition télémétrique sans confirmer qu'il convient à l'autoradio Android conservé.

Si un boîtier de commandes au volant du commerce (Connects2 `CTSPG006.2`, KARAA `SW1PSAV`) est installé, son faisceau ISO en T offre un point de piquage pour le VAN et un après-contact généré par le boîtier ; un faisceau propriétaire n'est toutefois pas à modifier sans nécessité. Voir [Commandes au volant de la 307 §3](peugeot-307-commandes-au-volant.md).

### 2.3 Mise au point

- câble USB-C de données pour programmation et diagnostic sur établi ;
- alimentation de laboratoire 12 V limitée en courant pour le premier démarrage ;
- multimètre ;
- idéalement analyseur logique/oscilloscope pour contrôler les signaux et l'activité du bus, utilisé par une personne compétente ;
- ordinateur pour configuration Wi-Fi et consultation des réponses JSON.

Ne pas connecter simultanément l'USB et le 12 V à la carte pendant la programmation si la documentation de la révision l'interdit.

### 2.4 Achats à différer

Ne pas acheter pour J7.1 :
- adaptateur ELM327 ou OBDLink : ils relèvent de J7.2 ;
- module MCP2515 générique ;
- transceiver CAN générique ;
- ESP32-C6 SuperMini seul ;
- antenne ou matériel Quadlock/écran destiné à remplacer l'autoradio d'origine.

## 3. Points de raccordement identifiés dans la documentation PSA

Le wiki PSAVanCanBridge documente le connecteur ISO-A comme suit :

| Broche ISO-A | Signal documenté | Fonction |
|---|---|---|
| 2 | VAN DATA, 9004 | Ligne VAN |
| 3 | VAN DATAB, 9005 | Deuxième ligne VAN |
| 4 | VAN+ | Alimentation 12 V commutée par le véhicule |
| 8 | GND | Masse |

La broche 7 est le +12 V permanent. Le mainteneur recommande de ne pas l'utiliser pour alimenter le bridge, car cela peut décharger la batterie. La source VAN+ est activée à l'ouverture du véhicule et se coupe après la fermeture ou l'arrêt selon la temporisation du véhicule.

Ces numéros sont ceux du connecteur ISO-A décrit par le projet. Ils ne constituent pas une identification des fils par couleur. Vérifier le connecteur réel, son orientation et la présence des signaux sur l'exemplaire avant tout raccordement.

## 4. Architecture électrique visée

### 4.1 Côté véhicule

Le point d'accès envisagé est le faisceau radio, derrière l'autoradio, là où le projet amont indique que l'installation est la plus pratique.

Le prototype Blobora cherche à obtenir :
- VAN DATA ;
- VAN DATAB ;
- VAN+ commuté ;
- GND.

L'autoradio Android et l'afficheur d'origine restent en place. Le faisceau d'origine doit être conservé et le montage doit être réversible.

### 4.2 Côté passerelle

PSAVanCanBridge est une passerelle de conversion de type man-in-the-middle :
- données d'entrée venant du réseau véhicule ;
- conversion et décodage dans la carte ;
- sortie CAN destinée aux équipements rétrofités.

La sortie CAN du bridge n'est pas à raccorder au réseau CAN moteur du véhicule pour ce prototype. Elle reste isolée tant qu'un schéma validé n'a pas établi son rôle exact dans le montage retenu.

### 4.3 Condition préalable au mode télémétrie

Avant de fabriquer le faisceau final, confirmer avec le mainteneur et par test sur établi que :
- le firmware v3 peut démarrer en source AEE2001 / VAN avec sortie CAN non raccordée ;
- les états CarState et l'API HTTP sont alimentés par les messages VAN reçus ;
- aucune émission sur le VAN véhicule n'est nécessaire pour le seul décodage des signaux visés ;
- l'absence de destination CAN ne provoque pas de comportement anormal ;
- la consommation et le mode veille sont acceptables.

Si ces conditions ne sont pas réunies, ne pas détourner le bridge en sniffer improvisé : définir avec le mainteneur un mode de télémétrie dédié, ou concevoir un adaptateur passif spécifiquement validé.

Une étude de cet adaptateur passif (ESP32, transceiver en réception seule, liaison USB) est décrite dans [Récepteur VAN passif](../adapters/psa-van-recepteur-passif.md) ; les schémas de la chaîne sont dans le [guide du bus VAN](peugeot-307-bus-van-guide.md).

## 5. Attention au brochage de la carte et du câble

Le wiki logiciel documente un brochage JST XH6 pour les révisions de carte >= 1.5 : VAN DATA, VAN DATAB, CAN Low, CAN High, GND et +12 V. Le README du dépôt matériel décrit aussi des détails de raccordement propres aux révisions v1.6/v1.7 et avertit que les lignes DATA/DATAB ont été permutées par rapport aux cartes antérieures.

Les documents consultés ne suffisent pas à établir sans ambiguïté le brochage du câble à commander pour chaque variante de connecteur de carte. Il faut donc :
1. obtenir du vendeur une photo nette de la carte et de son connecteur ;
2. confirmer la révision inscrite sur le PCB ;
3. obtenir le brochage du connecteur de cette révision ;
4. contrôler la continuité du faisceau au multimètre hors véhicule ;
5. faire valider le schéma par le mainteneur avant connexion.

Ne pas se fier aux couleurs des fils ni à un brochage d'une révision antérieure. Une inversion DATA/DATAB peut empêcher le fonctionnement même si elle n'endommage pas nécessairement le matériel.

## 6. Afficheur multifonction et climatisation

Sur l'architecture AEE2001, le projet signale que le retrait de l'afficheur d'origine peut interrompre des fonctions, notamment le circuit VAN utilisé par la climatisation numérique sur certaines 307.

Le projet indique deux pontages sur le connecteur de l'afficheur d'origine pour certaines installations où l'écran est retiré :
- broches 4–5 pour DATA ;
- broches 17–18 pour DATAB.

Ce n'est pas une instruction à appliquer dans notre prototype : nous conservons l'afficheur d'origine. Ne pas retirer l'écran ni réaliser ces pontages sans vérifier le schéma correspondant au véhicule.

## 7. Procédure de mise en service

### Phase A — identification

- relever le VIN localement et identifier la date de fabrication ;
- photographier les connecteurs radio, afficheur et adaptateur Android ;
- identifier la référence de l'autoradio et le type de faisceau ;
- vérifier que le connecteur ISO-A comporte bien les signaux attendus ;
- confirmer que l'afficheur multifonction d'origine est toujours raccordé.

### Phase B — réception et contrôle de la carte

- confirmer révision 1.6 ou 1.7 ;
- confirmer firmware v3 compatible ;
- vérifier connecteur, jumper et configuration CAN 3,3 V ;
- contrôler l'absence de terminaison CAN activée si la documentation du montage PSA la déconseille ;
- tester la carte sur alimentation de laboratoire limitée en courant ;
- connecter l'USB seul pour configurer/mettre à jour si nécessaire ;
- vérifier le point d'accès Wi-Fi et les endpoints HTTP.

### Phase C — validation hors véhicule

- tester l'API sans bus ;
- enregistrer une réponse JSON de référence ;
- mesurer la consommation ;
- vérifier les comportements de démarrage, redémarrage et perte Wi-Fi ;
- confirmer avec le mainteneur le mode source VAN seul / sortie CAN non connectée.

### Phase D — validation sur véhicule à l'arrêt

Uniquement après validation du schéma électrique :
- couper le contact et suivre les procédures de mise en veille recommandées pour le véhicule ;
- réaliser le raccordement avec un faisceau réversible ;
- conserver l'afficheur et l'autoradio ;
- vérifier alimentation et absence de court-circuit avant mise sous tension ;
- contrôler les fonctions d'origine : démarrage, radio, afficheur, climatisation, commandes au volant, verrouillage ;
- ouvrir les portes une par une et comparer les états remontés ;
- vérifier coffre et capot ;
- vérifier clignotants et feux ;
- surveiller les défauts et la mise en veille du BSI ;
- débrancher immédiatement en cas de comportement électrique anormal.

Aucun test de commande ou télé-codage n'est prévu dans ce jalon.

## 8. Premier test d'acceptation J7.1

Le jalon n'est pas terminé tant que les éléments suivants ne sont pas démontrés :
- carte et firmware identifiés ;
- faisceau et brochage vérifiés ;
- autoradio et afficheur d'origine conservés ;
- aucun défaut ni dysfonctionnement ajouté aux fonctions d'origine ;
- API HTTP accessible de façon stable ;
- au moins un signal de porte confirmé par une action réelle ;
- distinction claire entre valeur valide, absente, invalide et périmée ;
- comportement de veille vérifié ;
- mesures de cadence, latence et consommation consignées.

## 9. Références techniques

- [PSAVanCanBridge v3 — README](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/readme.md)
- [PSAVanCanBridge — pinouts and patch lead](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/wiki/pinouts-and-patch-lead.md)
- [PSAVanCanBridgeHW — README](https://github.com/morcibacsi/PSAVanCanBridgeHW)
- [PCB révision 1.6](https://github.com/morcibacsi/PSAVanCanBridgeHW/tree/v1.6)
- [PCB révision 1.7](https://github.com/morcibacsi/PSAVanCanBridgeHW/tree/v1.7)
- [Carte assemblée annoncée sur Tindie](https://www.tindie.com/products/39807/)

Le dépôt matériel est sous GPL-3.0. Vérifier les conditions applicables avant de redistribuer une carte, un firmware modifié ou des fichiers dérivés.
