# Blobora Automotive — Cahier des charges

## 1. Vision

**Blobora Automotive** est une plateforme open source de rétrofit numérique automobile.

Philosophie : « WordPress pour l'autoradio » :
- noyau minimal ;
- API ;
- extensions ;
- thèmes ;
- profils véhicules ;
- catalogue ;
- mises à jour.

Positionnement :
> Une plateforme open source de rétrofit numérique automobile.

La Peugeot 307 SW phase 1 diesel 2004 est le premier profil, pas la limite du produit.

## 2. Contraintes fondamentales

Le logiciel cible des autoradios Android chinois :
- peu puissants ;
- anciens ;
- parfois limités en RAM ;
- GPU modestes ;
- firmware propriétaire ;
- version Android parfois annoncée supérieure à celle réellement exposée.

La légèreté est une exigence fonctionnelle.

Fonctions essentielles hors ligne. Les fonctions lourdes sont désactivables.

## 3. Diagnostic Android Alpha

Une des toutes premières fonctions doit identifier l'environnement réel :
- SDK/API ;
- version RELEASE ;
- fabricant/modèle ;
- ABI/CPU ;
- RAM ;
- stockage ;
- résolution/densité ;
- WebView ;
- OpenGL ES ;
- Bluetooth/USB/réseau si utiles.

Afficher séparément :
- version annoncée ;
- version observée ;
- méthode ;
- confiance.

Exemple :
```text
Version annoncée : Android 13
Version exposée par les API : Android 9 — API 28

⚠ Incohérence détectée
```

Le diagnostic doit être exportable en JSON.

## 4. Capability Manager

Une extension déclare ses prérequis. Le noyau décide :
- compatible ;
- compatible dégradé ;
- incompatible.

Ne jamais supposer qu'une capacité existe parce qu'elle est annoncée par le firmware.

## 5. Core

Le Core fournit :
- cycle de vie ;
- Event Bus ;
- API ;
- configuration ;
- permissions ;
- Capability Manager ;
- Extension Manager ;
- Vehicle API ;
- mise à jour.

Il ne contient pas les fonctionnalités lourdes.

## 6. API véhicule

API sémantique générique :
```text
vehicle.speed
vehicle.rpm
vehicle.fuel.level
vehicle.engine.temperature
vehicle.engine.running
vehicle.doors.driver
vehicle.doors.passenger
vehicle.doors.rearLeft
vehicle.doors.rearRight
vehicle.tailgate
vehicle.hood
vehicle.lights.hazard
vehicle.lights.leftIndicator
vehicle.lights.rightIndicator
vehicle.lights.lowBeam
vehicle.lights.highBeam
vehicle.lights.brake
vehicle.lights.reverse
```

Provenance :
`OBD_STANDARD`, `CAN`, `VEHICLE_SPECIFIC`, `HEAD_UNIT_MCU`, `SIMULATED`, `UNKNOWN`.

Ne jamais inventer une donnée absente.

## 7. Vehicle Profile / Hardware Adapter

Séparer :
```text
Vehicle Profile = caractéristiques et signaux du véhicule
Hardware Adapter = moyen technique d'accès aux données
```

Ainsi une même voiture peut utiliser plusieurs autoradios et un même autoradio plusieurs véhicules.

## 8. OBD / CAN

Distinguer :
1. OBD standard ;
2. CAN constructeur ;
3. API/MCU de l'autoradio.

Aucune donnée ne doit être supposée accessible sans mesure.

## 9. 3D

Extension facultative.
États :
- portes ;
- coffre ;
- capot ;
- verrouillage ;
- feux ;
- clignotants ;
- warnings ;
- frein ;
- recul ;
- moteur ;
- température ;
- carburant ;
- alertes.

Prévoir :
- désactivé ;
- low ;
- standard ;
- high.

## 10. Interface

Objectifs :
- lisible ;
- grandes zones tactiles ;
- faible latence ;
- peu d'animations ;
- sombre ;
- personnalisable ;
- adaptable aux écrans.

La 3D n'est jamais obligatoire pour utiliser le Core.

## 11. Extensions

Manifest minimal :
```json
{
  "id": "vehicle-3d",
  "name": "Visualisation 3D",
  "version": "1.0.0",
  "api": "1",
  "license": "GPL-3.0-or-later",
  "permissions": ["vehicle.read"]
}
```

Une extension peut être installée, activée, désactivée, mise à jour et supprimée lorsque possible.

Extensions web possibles en HTML/CSS/JS/TypeScript via bridge natif strictement contrôlé.

## 12. Thèmes

Les thèmes modifient l'apparence mais pas la logique métier.

## 13. Trips / carburant / coûts

Enregistrer :
- trajets ;
- distance ;
- durée ;
- consommation ;
- plein ;
- litres ;
- prix/litre.

Calculer :
- consommation ;
- €/100 km ;
- €/km ;
- coût du trajet.

Évolutions possibles : entretien, assurance, péages, stationnement, coût total/km.

## 14. FM / DAB+

Extensions facultatives. La disponibilité dépend du matériel.

## 15. Simulateur

Serveur web + UI moderne.
Fonctions :
- états ;
- événements ;
- OBD logique ;
- CAN logique ;
- scénarios ;
- enregistrement ;
- replay ;
- logs ;
- profils Android.

Il doit permettre de développer sans voiture.

## 16. Sécurité

Permissions :
```text
vehicle.read
vehicle.write
obd.read
obd.write
can.read
can.write
media.control
radio.control
location.read
network
storage
```

Par défaut :
```text
vehicle.write = OFF
obd.write = OFF
can.write = OFF
```

Une extension web ne reçoit jamais le CAN brut.

## 17. OTA

Sources possibles :
- serveur privé ;
- GitHub Releases ;
- GitLab Releases.

Vérifier :
- compatibilité ;
- checksum ;
- signature ;
- version ;
- rollback.

## 18. Roadmap

J0 Audit
J1 Diagnostic Android
J2 Core + Simulateur
J3 Vehicle API
J4 Peugeot 307
J5 3D
J6 Trips
J7 Radio/Média
J8 Extensions/Thèmes
J9 OTA
J10 Validation réelle

## 19. Critères de réussite

Le projet doit :
1. fonctionner sur Android ancien compatible ;
2. diagnostiquer son environnement réel ;
3. rester léger ;
4. fonctionner hors ligne pour l'essentiel ;
5. être testable sans véhicule ;
6. séparer véhicule et matériel ;
7. séparer Core et extensions ;
8. permettre le mode dégradé ;
9. protéger l'écriture véhicule ;
10. permettre l'ajout d'autres véhicules sans réécrire le Core.
