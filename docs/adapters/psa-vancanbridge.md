# Adaptateur — PSAVanCanBridge

## 1. Décision d'intégration

PSAVanCanBridge est conservé comme **candidat d'étude différé** pour le premier profil Peugeot 307 SW 2004. Il n'est ni sélectionné ni accepté comme transport.

La priorité est l'accès OBD-II/EOBD en lecture seule au moyen d'un adaptateur commercial dont la compatibilité véhicule, les PIDs, le firmware et l'interface d'intégration restent à vérifier. Les signaux VAN de carrosserie ne sont pas couverts par cette priorité.

Décision de séquencement :
- ne pas commencer de fournisseur PSAVanCanBridge ni brancher cette passerelle au véhicule avant les critères d'audit et de banc ;
- garder l'application Android et les extensions Blobora en lecture seule ;
- évaluer séparément disponibilité/révision/BOM et possibilité d'un matériel conçu en interne ;
- suivre les exigences dans le [plan passerelle véhicule](../hardware/vehicle-gateway-plan.md) ;
- comparer avec l'option d'un [récepteur VAN passif](psa-van-recepteur-passif.md) (VanBus, VanLiveConnect, esp32_rmt_van_rx), proposée le 13/12/2026.

## 2. Projet amont

Dépôt étudié : https://github.com/morcibacsi/PSAVanCanBridge

La branche/tag v3 documente notamment :
- les générations PSA AEE2001, AEE2004, AEE2007 et AEE2010 ;
- une architecture AEE2001 VAN + CAN ;
- la Peugeot 307 SW 2004 parmi les véhicules pris en charge/testés ;
- une structure centrale CarState ;
- une API HTTP JSON exposant les états du véhicule ;
- une interface web embarquée et une configuration réseau Wi-Fi.

La passerelle est un projet embarqué indépendant. Ce n'est pas une bibliothèque Android ni un simple adaptateur OBD-II.

## 3. Données exposées

Le modèle CarState de la version étudiée contient des familles de données telles que :
- régime moteur ;
- vitesse ;
- niveau carburant ;
- température liquide de refroidissement ;
- température extérieure ;
- consommation instantanée ;
- autonomie restante ;
- odomètre ;
- états de portes ;
- feux et clignotants ;
- marche arrière ;
- régulateur de vitesse et autres états selon le véhicule.

Le fichier data/api/carstate.json sert de référence pour concevoir le parseur. Ne pas supposer que tous les champs sont disponibles sur chaque voiture ni que toutes les valeurs ont la même cadence ou la même qualité.

Le gestionnaire AEE2001 BSI MessageHandler_564.hpp montre notamment le décodage d'états de portes et d'ouvrants (avant, arrière, coffre, capot, trappe, toit ouvrant selon données disponibles). Ces signaux sont des candidats à mapper vers vehicle.doors.*, vehicle.tailgate et vehicle.hood.

## 4. Transport et API

L'interface documentée expose notamment :
- GET /api/carstate.json
- GET /api/fuel_tracker.json

La passerelle peut créer son propre point d'accès Wi-Fi ou rejoindre un réseau existant. Le nom local psavancanbridge.local est documenté lorsque le réseau et mDNS le permettent.

Le fournisseur Blobora doit :
1. découvrir ou configurer explicitement l'adresse de la passerelle ;
2. vérifier la disponibilité et la version de l'API ;
3. effectuer des requêtes avec timeout ;
4. parser les réponses de manière tolérante aux champs absents ;
5. convertir chaque valeur avec unité et validité ;
6. horodater la réception ;
7. signaler la perte de connexion et la péremption des données ;
8. ne jamais transformer une absence en zéro.

Ne pas supposer que mDNS fonctionne sur tous les autoradios ou points d'accès. Prévoir une configuration manuelle de l'adresse IP et un test de connectivité.

## 5. Cadence et évolution streaming

La documentation amont décrit un rafraîchissement du tableau de bord autour d'une seconde. Cela peut convenir à des états lents (portes, feux, certains états de confort), mais ne garantit pas une expérience fluide pour le régime moteur ou des jauges rapides.

Étape initiale : utiliser le JSON existant et mesurer la fréquence réelle, la latence et la stabilité.

Étape ultérieure, uniquement si les mesures le justifient : proposer à l'amont une API télémétrique dédiée à haute fréquence (par exemple WebSocket), séparée des interfaces de diagnostic existantes. Ne pas détourner un WebSocket de diagnostic pour le flux de télémétrie.

## 6. Architecture Blobora

    VAN / CAN véhicule
           |
           v
    PSAVanCanBridge (firmware + matériel)
           | Wi-Fi / HTTP / JSON
           v
    PsaVanCanBridgeProvider
           | normalisation + provenance + fraîcheur
           v
    Vehicle Data Hub / Source Arbitration
           |
           v
    Vehicle API
           |
           +-- Launcher / widgets
           +-- Extension 3D
           +-- Companion (selon contrat)
           +-- Cloud (données autorisées uniquement)

Le fournisseur est responsable du transport et du mapping. Le profil véhicule décide quels signaux sont attendus, disponibles et prioritaires. Le Core ne connaît ni le format JSON amont ni les identifiants de trames PSA.

## 7. Mapping indicatif

| Champ métier amont | Vehicle API | Remarque |
|---|---|---|
| Rpm | vehicle.rpm | Unité rpm ; cadence à mesurer |
| Speed | vehicle.speed | Vérifier unité et sémantique |
| FuelLevel | vehicle.fuel.level | Vérifier échelle et résolution |
| CoolantTemperature | vehicle.engine.temperature | Unité à confirmer |
| ExternalTemperature | vehicle.ambient.temperature | Vocabulaire API à valider |
| Odometer | vehicle.odometer | Unité et précision à confirmer |
| DoorStatus | vehicle.doors.* | Mapper chaque porte séparément |
| IsReverseEngaged | vehicle.gear.reverse | État, pas commande |
| CarSignalLights | vehicle.lights.* | Décoder précisément les champs |

Le mapping exact doit être écrit dans un fichier de configuration versionné et couvert par des fixtures JSON. Les noms ci-dessus sont indicatifs tant que le schéma complet de l'API amont n'a pas été figé.

## 8. Sécurité et limites

**Attention : PSAVanCanBridge n'est pas à considérer comme un sniffer passif sans audit.** Le projet est une passerelle de conversion et peut émettre des messages sur les réseaux du véhicule pour assurer certaines fonctions. La consommation de son API en lecture seule ne prouve donc pas que le firmware et le montage sont passifs.

**Audit documentaire amont (2026-12-11) :** le README de la branche v3 décrit un point d'accès Wi-Fi temporaire avec mot de passe publié `123456789`, une interface de configuration en HTTP (pas HTTPS), et un environnement de compilation par défaut annoté `esp32c6_v16` avec écriture VAN ULP. Le firmware inclut aussi des fonctions de télécodage et de surveillance réseau. Ces éléments confirment qu'une requête GET en lecture seule ne suffit pas à démontrer que l'appareil est passif, et que son interface réseau ne fournit pas de confidentialité TLS. Ne pas connecter cette passerelle à un véhicule ni lui confier des données sensibles avant audit du commit/firmware, désactivation des fonctions d'émission non nécessaires, authentification/chiffrement adaptés, validation sur banc et accord explicite d'intégration.

Sources : [README amont v3, sections VAN-CAN, Setup et Building](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/readme.md) ; l'état peut évoluer, revalider la révision exacte avant tout usage.

Avant utilisation sur route :
- examiner le code et les fonctions d'émission ;
- identifier les messages émis et leur nécessité ;
- déterminer si un mode télémétrie seule existe ou peut être ajouté sans casser le fonctionnement ;
- valider le matériel, les transceivers, l'isolation et les protections ;
- vérifier l'impact sur le BSI, l'afficheur, la climatisation et la mise en veille ;
- tester d'abord sur banc puis sur véhicule à l'arrêt.

Aucune extension Blobora ne doit pouvoir transmettre des trames VAN/CAN via cet adaptateur. Les permissions d'écriture restent désactivées.

## 9. Licence et réutilisation

L'intégration via le protocole/API documenté ne nécessite pas de copier le code amont.

Au moment de l'audit initial, la licence du dépôt firmware n'a pas été confirmée de manière suffisamment fiable. La licence du matériel/PCB peut être distincte et doit être vérifiée dans le dépôt matériel correspondant.

Avant de copier ou modifier le firmware, redistribuer un binaire, reprendre un schéma/PCB, intégrer du code ou publier une version dérivée, vérifier les fichiers LICENSE/COPYING des dépôts firmware et matériel, les licences des dépendances et les obligations d'attribution. En l'absence de licence claire, ne pas réutiliser le code ou les plans.

## 10. Plan d'implémentation

### P0 — Spécification et fixtures
- archiver un exemple JSON représentatif et anonymisé ;
- documenter unités, valeurs nulles et champs optionnels ;
- écrire les tests de parsing ;
- définir timeouts, TTL et erreurs.

### P1 — Fournisseur HTTP
- implémenter découverte/configuration réseau ;
- requêter /api/carstate.json ;
- exposer les signaux normalisés ;
- gérer déconnexion, JSON invalide et données périmées.

### P2 — Profil 307
- activer le fournisseur dans le profil Peugeot ;
- mapper les portes et signaux BSI validés ;
- comparer les données moteur avec OBD-II ;
- produire une matrice de compatibilité réelle.

### P3 — Mesures et amélioration
- mesurer cadence, latence, pertes et consommation ;
- proposer des améliorations amont si nécessaire ;
- évaluer un flux streaming dédié ;
- documenter les résultats sur matériel réel.

## 11. Références amont

- [PSAVanCanBridge v3 — README](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/readme.md)
- [Exemple carstate.json](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/data/api/carstate.json)
- [Handler BSI AEE2001 message 564](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/src/Protocol/AEE2001/Handlers/BSI/MessageHandler_564.hpp)
- [Serveur HTTP embarqué](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/src/Platform/Esp/Helpers/WebServer/WebServer.cpp)
- [Architecture VAN-LP](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/docs/VAN-LP-CORE-ARCHITECTURE.md)

Ces liens identifient les sources examinées ; ils ne valent ni validation matérielle ni autorisation de réutilisation.

## 12. Matériel et installation sur Peugeot 307

Le plan d'achat, les révisions matérielles compatibles, le faisceau réversible, les points de raccordement ISO-A et la procédure de validation sont décrits dans [J7.1 — Matériel et plan d'installation](../hardware/j7-1-peugeot-307-installation.md). Ce document reste conditionnel tant que le mode VAN source seule / sortie CAN isolée n'a pas été validé.
