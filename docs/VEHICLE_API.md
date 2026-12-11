# Vehicle API

Contrat sémantique générique entre les fournisseurs de données véhicule et les extensions Blobora.

## 1. Principes

- La Vehicle API expose des états métier, jamais des trames VAN/CAN brutes.
- Les noms sont indépendants du constructeur, du bus et de l'adaptateur.
- Les valeurs sont typées et accompagnées d'unités lorsque pertinent.
- L'absence, l'invalidité et la péremption sont distinctes d'une valeur égale à zéro.
- State et Command sont strictement séparés.
- L'API est versionnée ; les changements incompatibles nécessitent une nouvelle version du contrat.

## 2. Signaux initiaux

### Moteur et déplacement
- vehicle.speed
- vehicle.rpm
- vehicle.engine.temperature
- vehicle.engine.running
- vehicle.odometer

### Carburant
- vehicle.fuel.level
- vehicle.fuel.range
- vehicle.fuel.instantConsumption

### Ouvrants
- vehicle.doors.driver
- vehicle.doors.passenger
- vehicle.doors.rearLeft
- vehicle.doors.rearRight
- vehicle.tailgate
- vehicle.hood

### Éclairage et état
- vehicle.lights.hazard
- vehicle.lights.leftIndicator
- vehicle.lights.rightIndicator
- vehicle.lights.lowBeam
- vehicle.lights.highBeam
- vehicle.lights.brake
- vehicle.lights.reverse
- vehicle.gear.reverse

Le vocabulaire peut s'étendre après validation d'un besoin réel. Un profil véhicule ne doit déclarer disponibles que les signaux effectivement acquis ou calculés avec une méthode documentée.

## 3. Enveloppe d'observation

Le [contrat v1 proposé](../contracts/vehicle-api/v1/README.md) fixe le format machine-readable. Chaque observation doit fournir, lorsque applicable :
- schemaVersion ;
- signal ;
- value ;
- unit ;
- valid ;
- quality ;
- provider ;
- origin ;
- vehicleProfile ;
- observedAt ;
- receivedAt ;
- ttlMs.

Exemple indicatif :

    {
      "schemaVersion": 1,
      "signal": "vehicle.rpm",
      "value": 812,
      "unit": "rpm",
      "valid": true,
      "quality": "simulated",
      "provider": "SIMULATOR",
      "origin": "SIMULATED",
      "vehicleProfile": "generic-demo",
      "observedAt": "2026-12-06T12:00:00Z",
      "receivedAt": "2026-12-06T12:00:00Z",
      "ttlMs": 2500
    }

Exemple synthétique ; le schéma, les unités, les règles de compatibilité et les tests se trouvent dans le contrat v1. Aucune mesure véhicule réelle.

## 4. Provenance et fournisseur

Séparer deux dimensions.

**provider** indique le mécanisme d'acquisition :
- OBD2
- PSA_VAN
- PSA_CAN
- CAN_GENERIC
- CAN_FD_GENERIC
- PSA_DIAGNOSTICS
- HEAD_UNIT_MCU
- SIMULATOR

**origin** indique la nature de la donnée :
- STANDARD
- OEM_SPECIFIC
- CALCULATED
- SIMULATED
- UNKNOWN

Ne pas conserver l'ancienne liste de provenance comme champ unique mélangeant OBD_STANDARD, CAN, VEHICLE_SPECIFIC, HEAD_UNIT_MCU et SIMULATED. La migration vers les deux dimensions doit être documentée et versionnée.

## 5. Qualité, validité et fraîcheur

Les états de qualité doivent permettre au minimum de distinguer :
- measured : valeur mesurée ou décodée ;
- calculated : valeur calculée ;
- simulated : valeur synthétique ;
- stale : observation périmée ;
- invalid : observation invalide ;
- unavailable : signal non disponible.

Une valeur absente n'est pas égale à 0. Une valeur périmée peut être conservée pour diagnostic, mais les consommateurs doivent pouvoir la distinguer d'une valeur courante.

Les fournisseurs horodatent la réception ; l'heure d'observation est renseignée si la source la fournit. Ne pas inventer un timestamp source.

## 6. Multi-sources

Un même signal peut provenir de plusieurs fournisseurs. Le Data Hub conserve les observations indépendamment, puis applique la politique de priorité du profil et du signal.

La politique tient compte de validité, fraîcheur, qualité et cohérence. Les conflits doivent être traçables. Ne pas moyenner ou remplacer silencieusement deux sources.

## 7. Événements

Le [contrat d'événement Vehicle API v1](../contracts/vehicle-api/v1/event.schema.json) définit actuellement `vehicle.observation.updated`, qui transporte une observation v1 complète sans perdre sa provenance ou ses horodatages. Il n'impose aucun transport, ordre global, mécanisme de reprise ou idempotence. L'interopérabilité réseau relève de J2.

Événements sémantiques futurs possibles :
- DOOR_DRIVER_OPEN / DOOR_DRIVER_CLOSED
- HAZARD_ON / HAZARD_OFF
- ENGINE_STARTED / ENGINE_STOPPED
- LOW_FUEL
- ENGINE_OVERHEAT
- BRAKE_ON
- REVERSE_ON

Ces événements dérivés ne sont pas produits par le contrat initial. Leur implémentation devra préciser les règles de déclenchement et l'hystérésis éventuelle.

## 8. Sécurité

Permissions par défaut :
- vehicle.read : selon politique d'accès ;
- vehicle.write : OFF ;
- obd.write : OFF ;
- can.write : OFF.

Les extensions ne reçoivent pas les bus bruts. Les commandes de diagnostic, de codage et d'actionneur sont hors périmètre initial.

La référence hôte CORE-04 sous [`apps/core/security`](../apps/core/security/README.md) refuse les accès par défaut et médiatise la lecture sémantique du Data Hub. Elle ne constitue pas un bac à sable de processus ; l'isolation du runtime d'extensions devra être conçue et validée avec CORE-07 avant tout chargement de code non fiable.

## 9. Sources d'implémentation

- [Réseaux véhicule](VEHICLE_NETWORKS.md)
- [Profil Peugeot 307 SW 2004](vehicles/peugeot-307-2004-aee2001.md)
- [Adaptateur PSAVanCanBridge](adapters/psa-vancanbridge.md)

## 10. DataProvider (CORE-02)

[Référence exécutable hors véhicule](../apps/core/dataprovider/README.md) : connexion, capacités, lot borné et validé atomiquement, déconnexion, états et erreurs explicites. Le Data Hub CORE-03 appliquera la fraîcheur et l'arbitrage. Aucun bus ni écriture, aucun runtime Android ajouté.

## 11. Vehicle Data Hub (CORE-03)

[Référence exécutable hors véhicule](../apps/core/datahub/README.md) : dernières observations retenues indépendamment par profil, signal et fournisseur ; fraîcheur calculée à la lecture ; sélection configurée par profil et signal ; candidats et conflits traçables. Un lot invalide n'est jamais appliqué partiellement. Sans priorité explicite, qualité puis fraîcheur déterminent le rang ; une égalité contradictoire ne produit pas de valeur. Une observation reçue dans le futur produit un état inconnu. Cette référence n'apporte ni historique durable, ni intégration matérielle, ni contrôle de permissions CORE-04.
