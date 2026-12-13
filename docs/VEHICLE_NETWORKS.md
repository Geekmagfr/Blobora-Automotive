# Réseaux véhicule et fournisseurs de données

## 1. Objectif et stratégie

Blobora doit exploiter plusieurs générations de véhicules sans faire dépendre le Core d'un constructeur, d'un bus ou d'un adaptateur précis.

Stratégie de référence :
- **OBD-II/EOBD en premier** pour tenter les paramètres moteur standard, avec un adaptateur commercial traçable et une liste de PIDs effectivement vérifiée sur le véhicule ;
- **VAN différé** pour les états de carrosserie/confort non exposés par OBD-II, jusqu'à l'audit de la passerelle, de son firmware et de son approvisionnement ;
- **CAN-ready** pour les véhicules plus récents ;
- simulateur comme source de données de développement et de test.

Cette priorité de développement n'implique ni que tous les PIDs soient disponibles, ni qu'OBD-II expose les signaux de carrosserie. Voir le [plan passerelle véhicule](hardware/vehicle-gateway-plan.md).

## 2. Séparer les couches

| Couche | Rôle | Exemples |
|---|---|---|
| Réseau véhicule | Bus physique/logique | VAN, CAN, CAN FD |
| Interface diagnostic | Point d'accès et protocole | prise OBD-II, ISO 9141, ISO 14230, ISO 15765 |
| Passerelle matérielle | Acquisition, conversion ou exposition | PSAVanCanBridge, interface ELM327 |
| Transport vers Android | Acheminement vers le Launcher | Wi-Fi/HTTP, USB série, Bluetooth |
| Fournisseur Blobora | Implémentation du contrat DataProvider | PsaVanCanBridgeProvider, ObdProvider |
| Vehicle API | Noms et types métier stables | vehicle.rpm, vehicle.doors.driver |

OBD-II désigne un accès de diagnostic normalisé, pas un bus universel permettant de lire tous les calculateurs ou toutes les trames du véhicule. Une prise OBD-II peut exposer le diagnostic moteur sans donner accès aux états de carrosserie disponibles sur VAN.

VAN et CAN ne sont pas interchangeables. Le profil véhicule décrit les réseaux présents et les signaux attendus ; l'adaptateur décrit comment les acquérir.

## 3. Familles de fournisseurs

Les identifiants ci-dessous décrivent le mécanisme d'acquisition, pas la nature de la donnée :
- OBD2 : diagnostic standard via connecteur OBD-II ;
- PSA_VAN : données PSA acquises sur VAN par une passerelle compatible ;
- PSA_CAN : données PSA acquises sur CAN ;
- CAN_GENERIC : fournisseur CAN non spécifique à un constructeur ;
- CAN_FD_GENERIC : fournisseur CAN FD ;
- PSA_DIAGNOSTICS : diagnostic constructeur ;
- HEAD_UNIT_MCU : données fournies par le microcontrôleur de l'autoradio ;
- SIMULATOR : données synthétiques de test.

La nature de la valeur est distincte :
- STANDARD : paramètre normalisé ;
- OEM_SPECIFIC : donnée définie par le constructeur ;
- CALCULATED : valeur calculée par Blobora ;
- SIMULATED : valeur générée par le simulateur ;
- UNKNOWN : origine non établie.

Ne pas utiliser une seule étiquette pour représenter à la fois un transport, un réseau, une origine et un niveau de standardisation.

## 4. Enveloppe logique d'une donnée

Toute valeur publiée doit pouvoir être interprétée indépendamment de son fournisseur.

Exemple indicatif :

    {
      "signal": "vehicle.rpm",
      "value": 812,
      "unit": "rpm",
      "valid": true,
      "quality": "measured",
      "provider": "OBD2",
      "origin": "STANDARD",
      "vehicleProfile": "peugeot-307-sw-2004-aee2001",
      "observedAt": "2026-12-06T12:00:00Z",
      "receivedAt": "2026-12-06T12:00:00Z",
      "ttlMs": 2500
    }

Règles :
- horodatages ISO 8601 UTC ;
- valeur typée et unité explicite ;
- distinguer donnée absente, invalide, périmée et égale à zéro ;
- ne jamais remplacer une valeur inconnue par zéro ;
- conserver le fournisseur et la provenance ;
- les valeurs synthétiques portent toujours l'origine SIMULATED ;
- la Vehicle API expose un état métier, pas une trame brute.

Le [contrat v1 proposé](../contracts/vehicle-api/v1/README.md) fixe les champs et unités. L'exemple ci-dessus illustre uniquement le cadrage historique, pas une mesure ni une fixture conforme.

## 5. Fraîcheur et arbitrage multi-sources

Plusieurs fournisseurs peuvent publier le même signal. Le Core doit :
1. conserver les observations par fournisseur ;
2. vérifier validité, horodatage et fraîcheur ;
3. appliquer les priorités définies par le profil véhicule ;
4. exposer la valeur retenue et sa provenance ;
5. signaler un conflit si deux sources fiables divergent au-delà d'une tolérance documentée.

Ne pas fusionner arbitrairement deux valeurs. La politique de priorité est propre au signal et au profil, pas globale à toute la voiture.

Exemple de politique à confirmer :
- régime moteur : OBD-II en première source si PID disponible et fiable ; passerelle comme source secondaire si sa valeur est validée ;
- portes/coffre/capot : source PSA VAN lorsque le signal est réellement décodé ;
- vitesse : comparer les sources et préciser la sémantique ;
- niveau carburant : qualifier l'origine, la résolution et le filtrage.

## 6. Cadence et latence

Chaque signal déclare une fréquence cible et une tolérance de fraîcheur. Une API HTTP interrogée environ une fois par seconde peut suffire pour portes, feux et états lents, mais ne garantit pas une jauge de régime fluide.

Le fournisseur documente cadence réelle, latence, pertes, comportement en déconnexion et durée d'exploitabilité des valeurs.

Une évolution streaming (WebSocket ou autre) pourra être étudiée si les mesures démontrent que le polling ne suffit pas. Ne pas ajouter de transport temps réel avant d'avoir mesuré le besoin.

## 7. Sécurité

Le premier périmètre d'intégration est **lecture seule du point de vue de Blobora**.
- Les extensions consomment des signaux sémantiques.
- Aucune extension ne reçoit le bus brut.
- vehicle.write, obd.write et can.write restent désactivés.
- Aucun envoi de trame VAN/CAN ne doit être ajouté au Launcher.
- Une passerelle peut elle-même émettre des messages nécessaires à son fonctionnement : cela doit être audité au niveau de son firmware et de son installation. « Blobora n'émet pas » ne signifie pas automatiquement « la passerelle est passive ».
- Les commandes de diagnostic, de codage ou d'actionneur sont hors périmètre initial.

## 8. Évolution vers CAN et CAN FD

Les fournisseurs CAN génériques isoleront l'interface physique, le transceiver, le débit, la capture, le filtrage, le décodage (DBC ou équivalent), la conversion sémantique et les contrôles d'accès.

CAN FD est une capacité distincte. Ne pas supposer qu'un adaptateur CAN classique ou un profil CAN suffit pour CAN FD.

## 9. Documents associés

- [Vehicle API](VEHICLE_API.md)
- [Profil Peugeot 307 SW 2004](vehicles/peugeot-307-2004-aee2001.md)
- [Adaptateur PSAVanCanBridge](adapters/psa-vancanbridge.md)
- [Récepteur VAN passif candidat](adapters/psa-van-recepteur-passif.md)
- [Guide du bus VAN de la 307](hardware/peugeot-307-bus-van-guide.md)
- [Glossaire des sigles](GLOSSAIRE.md)
- [Architecture](ARCHITECTURE.md)
- [Roadmap](ROADMAP.md)
