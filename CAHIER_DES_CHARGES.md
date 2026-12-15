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

Positionnement : une plateforme open source de rétrofit numérique automobile.

La Peugeot 307 SW phase 1 diesel 2004 est le premier profil de validation, pas la limite du produit.

## 2. Contraintes fondamentales

Le logiciel cible des autoradios Android chinois :
- peu puissants ;
- parfois anciens et limités en RAM ;
- GPU modestes ;
- firmware propriétaire ;
- version Android parfois annoncée supérieure à celle réellement exposée.

La légèreté est une exigence fonctionnelle, pas une limitation des plateformes modernes. Android récent, smartphones, tablettes et Blobbox plus puissantes doivent pouvoir exploiter leurs capacités réellement qualifiées. Le socle léger reste utilisable indépendamment des extensions avancées. Les fonctions essentielles doivent fonctionner hors ligne ; les fonctions lourdes sont désactivables.

## 3. Diagnostic Android Alpha

Une des toutes premières fonctions identifie l'environnement réel :
- SDK/API et version RELEASE ;
- fabricant/modèle ;
- ABI/CPU ;
- RAM et stockage ;
- résolution/densité ;
- WebView et OpenGL ES ;
- Bluetooth/USB/réseau si utiles.

Afficher séparément version annoncée, version observée, méthode et confiance. Le diagnostic doit être exportable en JSON.

## 4. Capability Manager

Une extension déclare ses prérequis. Le noyau décide : compatible, compatible dégradé ou incompatible. Ne jamais supposer qu'une capacité existe parce qu'elle est annoncée par le firmware.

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
- gestion des fournisseurs de données et de leur fraîcheur ;
- mise à jour.

Il ne contient pas les fonctionnalités lourdes ni les décodages propres à un constructeur.

## 6. Vehicle API et données

API sémantique générique :
- vehicle.speed
- vehicle.rpm
- vehicle.fuel.level
- vehicle.engine.temperature
- vehicle.engine.running
- vehicle.doors.driver / passenger / rearLeft / rearRight
- vehicle.tailgate
- vehicle.hood
- vehicle.lights.hazard / leftIndicator / rightIndicator / lowBeam / highBeam / brake / reverse

Le vocabulaire pourra évoluer de façon versionnée. Séparer strictement State et Command.

Chaque observation doit pouvoir conserver :
- valeur typée et unité ;
- validité et qualité ;
- fournisseur d'acquisition ;
- origine (standard, constructeur, calculée, simulée, inconnue) ;
- horodatage d'observation et de réception ;
- fraîcheur/TTL.

Ne jamais fabriquer une donnée absente, confondre absence et zéro, ni masquer une valeur périmée. Conserver les observations par source et appliquer un arbitrage par signal et par profil véhicule.

## 7. Vehicle Profile / Hardware Adapter

Séparer :
- **Vehicle Profile** : caractéristiques du véhicule, réseaux présents, signaux attendus, mapping et priorités de sources ;
- **Hardware Adapter / DataProvider** : moyen technique d'accès et de transport des données ;
- **Vehicle API** : contrat sémantique stable consommé par les extensions.

Une même voiture peut utiliser plusieurs adaptateurs ; un même adaptateur peut servir plusieurs profils compatibles.

## 8. Réseaux et stratégie d'intégration

Ne pas confondre :
1. OBD-II : interface de diagnostic normalisée, dont la disponibilité des PID dépend du calculateur ;
2. VAN : réseau PSA utilisé sur certaines générations pour des fonctions de carrosserie/confort ;
3. CAN et CAN FD : réseaux présents sur différentes générations et architectures ;
4. API/MCU de l'autoradio : source indépendante éventuelle.

Stratégie de développement :
- **VAN-first** sur la Peugeot 307 SW 2004, avec PSAVanCanBridge comme passerelle candidate pour les états BSI/carrosserie ;
- **OBD-II complémentaire** pour les paramètres moteur et le diagnostic standard ;
- **CAN-ready** pour les véhicules plus récents, via des fournisseurs distincts ;
- simulateur comme source de référence pour le développement sans véhicule.

OBD-II ne donne pas automatiquement accès à toutes les données VAN ou à tous les calculateurs. Aucune donnée ni compatibilité ne doit être supposée sans mesure sur le véhicule.

L'intégration initiale de PSAVanCanBridge consomme son API HTTP/JSON comme fournisseur externe. Le firmware et le matériel amont ne sont pas intégrés ou redistribués avant audit de licence et de sécurité.

## 9. Sécurité

Permissions possibles :
- vehicle.read / vehicle.write
- obd.read / obd.write
- can.read / can.write
- media.control
- radio.control
- location.read
- network
- storage

Par défaut :
- vehicle.write = OFF
- obd.write = OFF
- can.write = OFF

Le prototype initial est en lecture seule côté Blobora. Une extension web ne reçoit jamais les trames CAN/VAN brutes. Une passerelle tierce peut néanmoins émettre sur les bus : cette propriété doit être auditée séparément.

## 10. 3D

Extension facultative consommant exclusivement les états sémantiques. États possibles : portes, coffre, capot, verrouillage, feux, clignotants, warnings, frein, recul, moteur, température, carburant et alertes.

Prévoir des niveaux désactivé, low, standard et high, sans plafonner les appareils performants ; qualification séparée du rendu local et du calcul déporté Blobbox. La 3D n'est jamais obligatoire pour utiliser le Core.

## 11. Interface

Objectifs : lisible, grandes zones tactiles, faible latence, peu d'animations, thème sombre, personnalisable et adaptable aux écrans.

## 12. Extensions et thèmes

Une extension déclare son identifiant, nom, version, version API, licence, prérequis et permissions. Elle peut être installée, activée, désactivée, mise à jour et supprimée lorsque possible.

Les extensions web HTML/CSS/JS/TypeScript utilisent un bridge natif strictement contrôlé. Les thèmes modifient l'apparence, jamais la logique métier. Un thème peut transformer toute l'interface et sa composition ; le catalogue universel des widgets, leurs identifiants, services et réglages restent indépendants. Blobora Origin est le thème par défaut et de repli ; Blobora Horizon est la première alternative. Voir [Theme Engine & Universal Widgets](docs/components/launcher/THEME_ENGINE.md). Le mode clair/sombre, la disposition de bureau et le profil matériel restent distincts.

## 13. Trips / carburant / coûts

Enregistrer trajets, distance, durée, consommation, pleins, litres et prix/litre. Calculer consommation, €/100 km, €/km et coût du trajet. Les valeurs d'odomètre et de carburant doivent conserver leur source et leur qualité.

## 14. FM / DAB+

Extensions facultatives. La disponibilité dépend du matériel et de ses interfaces documentées.

## 15. Simulateur

Serveur web + UI moderne. Fonctions : états, événements, OBD logique, VAN/CAN logiques, scénarios, enregistrement, replay, logs et profils Android.

Les scénarios et fixtures sont identifiés comme synthétiques. Le simulateur permet de développer sans voiture.

## 16. OTA

Sources possibles : serveur privé, GitHub Releases, GitLab Releases. Vérifier compatibilité, checksum, signature, version et rollback.

## 17. Roadmap

Les jalons communs sont dans docs/ROADMAP.md. Le premier parcours véhicule est détaillé ainsi :
- J7.1 : profil Peugeot 307 et intégration VAN/PSAVanCanBridge ;
- J7.2 : OBD-II complémentaire ;
- J7.3 : fournisseurs CAN génériques et profils de véhicules plus récents.

Les autres jalons restent ceux de la roadmap commune.

## 18. Critères de réussite

Le projet doit fonctionner sur Android ancien compatible, diagnostiquer son environnement, rester léger, fonctionner hors ligne pour l'essentiel, être testable sans véhicule, séparer Core/véhicule/matériel, permettre le mode dégradé, protéger l'écriture véhicule et accueillir de nouveaux réseaux sans réécrire le Core.

## 19. Documentation technique

- [Architecture](docs/ARCHITECTURE.md)
- [Vehicle API](docs/VEHICLE_API.md)
- [Réseaux véhicule](docs/VEHICLE_NETWORKS.md)
- [Profil Peugeot 307 SW 2004](docs/vehicles/peugeot-307-2004-aee2001.md)
- [Fiche technique 307 1.6 HDi et boîte BE4R/5L](docs/vehicles/peugeot-307-1-6-hdi-fiche-technique.md)
- [Adaptateur PSAVanCanBridge](docs/adapters/psa-vancanbridge.md)
- [Roadmap](docs/ROADMAP.md)
