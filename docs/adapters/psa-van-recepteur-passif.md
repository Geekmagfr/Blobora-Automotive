# Adaptateur candidat — Récepteur VAN passif (ESP32 + USB)

## 1. Statut

**Proposition d'étude, non décidée.** Aucun matériel acheté, aucun micrologiciel écrit, aucun essai sur banc ni sur véhicule. Ce document compare deux familles de projets open source pour l'acquisition VAN de la Peugeot 307 et propose une option complémentaire à [PSAVanCanBridge](psa-vancanbridge.md). Il ne remplace pas l'[ADR-0016](../DECISIONS.md) (priorité OBD-II, passerelle VAN différée) : toute décision passe par une revue humaine et une tâche du sprint.

Pour comprendre le contexte (bus, connecteurs, trames), lire d'abord le [guide du bus VAN de la 307](../hardware/peugeot-307-bus-van-guide.md). Sigles : [glossaire](../GLOSSAIRE.md).

## 2. Besoin

- Afficher dans le Launcher les informations du VAN Confort : ordinateur de bord, températures, portes, climatisation, radio.
- Récupérer les commandes au volant ([ID-05](../../IDEES.md)).
- Liaison filaire avec l'autoradio Android, sans Wi-Fi ouvert.
- **Lecture seule garantie par le matériel**, conformément au [plan J7.1 §4.3](../hardware/j7-1-peugeot-307-installation.md) : « concevoir un adaptateur passif spécifiquement validé » si le bridge ne peut pas fonctionner en écoute seule.

## 3. Projets comparés

Relevé du 13/12/2026 sur les README publics.

### VanLiveConnect et sa bibliothèque VanBus (0xCAFEDECAF)

**Avantages**
- Décode et diffuse vers un écran : le modèle (trames → données structurées → affichage) correspond au besoin du Launcher.
- Décodage étendu : heure, température extérieure, vitesse, régime, carburant, température moteur, totaliseur, ordinateur de bord, radio et CD, alertes, navigation.
- Licence **MIT** pour les deux dépôts : réutilisation possible avec attribution.
- Matériel minimal : ESP8266 ou ESP32 et SN65HVD230 ; compilation avec l'IDE Arduino ; VanBus est publiée dans le gestionnaire de bibliothèques Arduino.
- Projet actif (787 commits pour VanLiveConnect, 432 pour VanBus, intégration continue).
- VanBus propose une réception seule (`VanBusRx`), compatible avec un montage passif.

**Défauts**
- Développé et testé sur une **406 coupé de 2003** ; la 307 n'est pas citée. Les identifiants et la mise en forme des messages peuvent différer.
- Sortie en **Wi-Fi** (point d'accès, page web, WebSocket) : il faudrait ajouter une sortie USB.
- L'écran multifonction d'origine doit rester branché (il génère des messages utilisés par d'autres équipements).
- VanBus ne gère que 125 kbit/s : le VAN Carrosserie (62,5 kbit/s) n'est pas lu.
- Le README ne précise pas si VanLiveConnect émet sur le bus : à auditer avant usage tel quel.

### PSAVanCanBridge (morcibacsi)

**Avantages**
- **Testé sur une 307 SW de 2004** ; la 307 de 2001 au début de 2005 figure dans la liste de compatibilité.
- Gère la **commande radio sous volant**, la climatisation, l'ordinateur de bord, les portes, l'éclairage, les messages de l'écran multifonction.
- Projet mûr (193 étoiles), carte disponible, mises à jour à distance, moniteur réseau intégré.
- Déjà étudié en détail par le projet ([adaptateur](psa-vancanbridge.md), [J7.1](../hardware/j7-1-peugeot-307-installation.md)).

**Défauts**
- Conçu comme **passerelle VAN → CAN** pour des autoradios PSA (RD4, RT6, NAC…), pas pour Android ; aucune émulation de boîtier CAN pour autoradio Android.
- **Émet** sur les réseaux (passerelle, écriture VAN ULP par défaut), Wi-Fi à mot de passe publié, configuration en HTTP : risques déjà relevés dans l'[audit](psa-vancanbridge.md).
- ESP-IDF et PlatformIO seulement, matériel dédié par révision.
- **Licence du firmware non indiquée** dans le README ; matériel sous GPL-3.0. Sans licence claire, son code ne peut pas être réutilisé.

### Synthèse

| Critère | VanLiveConnect + VanBus | PSAVanCanBridge |
|---|---|---|
| Testé sur 307 | Non (406) | **Oui (307 SW 2004)** |
| Données pour un écran | **Oui (JSON)** | API HTTP JSON, rafraîchie environ toutes les secondes |
| Commandes au volant | Paquets lisibles, non documentés pour la 307 | **Gérées** |
| Lecture seule possible par construction | **Oui** (réception seule) | Non sans audit et adaptation |
| Liaison avec Android | Wi-Fi (USB à ajouter) | Wi-Fi |
| Licence | **MIT** | Firmware non indiqué ; matériel GPL-3.0 |
| Complexité | **Faible** (Arduino) | Élevée (ESP-IDF, PCB dédié) |

## 4. Recommandation proposée

**Construire un récepteur passif inspiré de VanLiveConnect et VanBus, avec PSAVanCanBridge comme référence documentaire pour la 307.**

- **Base logicielle** : VanBus en réception seule (ou esp32_rmt_van_rx, MIT, si le RMT donne moins d'erreurs CRC sur ESP32) ; décision d'audit proposée : **ADAPT**.
- **Décodage** : s'inspirer des tables de VanLiveConnect (MIT) ; confirmer chaque message par capture sur la 307.
- **Référence 307** : lire la documentation de PSAVanCanBridge pour identifier les messages BSI, de commande sous volant et de climatisation ; décision proposée : **INSPIRE**, sans copie de code tant que la licence du firmware n'est pas établie.
- **Matériel** : carte maison minimale, émetteur neutralisé, liaison USB ([guide §2.4 et §2.5](../hardware/peugeot-307-bus-van-guide.md)).
- **Protocole** : trames transmises en JSON Lines sur USB, décodage dans le fournisseur Android ([guide §2.6](../hardware/peugeot-307-bus-van-guide.md)).

Cette option complète PSAVanCanBridge sans l'exclure : si le bridge obtient un mode écoute seule validé, les deux pourront être comparés sur banc.

## 5. Intégration Blobora

### Première préparation du Launcher

Le Launcher dispose de décodeurs purs Kotlin pour les sept payloads VanLiveConnect retenus : `0x8A4` (état moteur, températures, odomètre), `0x824` (vitesse et régime), `0x564` (ouvrants et trajets), `0x664` (boutons et carburant filtré), `0x4FC` (éclairage, entretien, huile et régulateur), `0x464` et `0x4DC` (états et valeurs de climatisation). L’octet de soufflerie rapporté et le niveau de soufflerie dérivé restent deux signaux distincts. Les événements `display/data` JSON reconnus alimentent ces mêmes signaux et la vue « Mon véhicule » ; les champs Radio et Navigation sont écartés. Le VIN est exclu. Aucun transport WebSocket/USB n’appelle encore ces points d’entrée. Le `0x4FC` ne donne qu’un indicateur global de porte ouverte, tandis que le `0x564` fournit les quatre portes et le coffre. Le point d’entrée `HeadUnitMonitor.ingestVanPacket` attend l’IDEN et les octets de données d’une trame dont le récepteur a déjà validé le CRC. Les IDEN non pris en charge, longueurs incorrectes et valeurs réservées ne produisent aucune observation. Les lectures JSON portent la source `Passerelle VAN` ; les payloads binaires sont identifiés `Trames VAN` et chaque signal expire selon sa propre dernière lecture, sans être prolongé par un autre IDEN. Aucun de ces formats n’est qualifié sur la 307.

Ce socle n’ouvre pas de connexion USB/Wi-Fi et n’embarque pas VanLiveConnect. Il ne rend pas les codes confirmés sur une 307 : seuls des relevés synthétiques peuvent être utilisés avant une capture sur l’exemplaire exact. La liste amont et l’état du décodeur sont affichés séparément dans la page Auto Cloud « Référentiel VAN ».

| Couche | Élément |
|---|---|
| Réseau véhicule | VAN Confort (125 kbit/s) |
| Passerelle matérielle | Récepteur VAN passif (ESP32 + SN65HVD230) |
| Transport vers Android | USB CDC, JSON Lines (proposition v0) |
| Fournisseur Blobora | Famille `PSA_VAN`, origine `OEM_SPECIFIC` |
| Profil | `peugeot-307-sw-2004-aee2001` : table IDEN → signaux |
| Vehicle API | Signaux existants (`vehicle.doors.*`, `vehicle.ambient.temperature`…) ; événements de commandes au volant à spécifier |

Règles applicables : aucune trame brute vers les extensions ; capture brute réservée au diagnostic du fournisseur ; absence ≠ zéro ; TTL par signal.

## 6. Tâches à créer (sur accord d'Eric)

Ces tâches ne sont pas dans le sprint. Elles sont listées pour être planifiées :

1. **Contrat** : protocole carte → Android v0 (schéma JSON, exemples synthétiques, tests).
2. **Contrat** : événements de commandes au volant dans la Vehicle API.
3. **Matériel** : schéma de la carte passive, nomenclature, protections, consommation en veille.
4. **Micrologiciel** : réception VanBus/RMT, contrôle CRC, sortie USB, veille.
5. **Android** : fournisseur `PSA_VAN` USB et profil 307 ; outil de capture brute de diagnostic.
6. **Validation** : banc, puis véhicule à l'arrêt, selon [J7.1 §7](../hardware/j7-1-peugeot-307-installation.md).

## 7. Références

- [VanBus](https://github.com/0xCAFEDECAF/VanBus) — MIT
- [VanLiveConnect](https://github.com/0xCAFEDECAF/VanLiveConnect) — MIT
- [esp32_rmt_van_rx](https://github.com/morcibacsi/esp32_rmt_van_rx) — MIT
- [stm32_arduino_van_bus](https://github.com/morcibacsi/stm32_arduino_van_bus) — lecteur VAN sur STM32 (licence à vérifier)
- [VanAnalyzer](https://github.com/morcibacsi/VanAnalyzer) — analyse Saleae (licence à vérifier)
- [PSAVanCanBridge](https://github.com/morcibacsi/PSAVanCanBridge) et [PSAVanCanBridgeHW](https://github.com/morcibacsi/PSAVanCanBridgeHW)
- [PSACANBridge](https://github.com/morcibacsi/PSACANBridge) — pont CAN → CAN pour véhicules AEE2004 et plus récents
- [Commandes au volant de la 307](../hardware/peugeot-307-commandes-au-volant.md) — boîtiers du commerce (Connects2, KARAA) et remplacement par la carte
- [PyPSADiag](https://github.com/Barracuda09/PyPSADiag) — télécodage et diagnostic PSA (hors périmètre lecture seule)

Ces liens identifient des sources d'étude ; ils ne valent ni validation matérielle ni autorisation de réutilisation.
