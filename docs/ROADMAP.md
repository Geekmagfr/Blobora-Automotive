# Roadmap — jalons et Pull Requests

Une PR = une évolution testable.

## J0 — Audit et architecture

- J0.1 inventaire open source ;
- J0.2 audit licences ;
- J0.3 architecture ;
- J0.4 choix technologiques ;
- J0.5 minSdk après benchmark ;
- J0.6 protocole simulateur.

**Gate :** toutes les dépendances structurantes sont justifiées.

## J1 — Diagnostic Android

- J1.1 projet minimal ;
- J1.2 SDK/version ;
- J1.3 CPU/ABI/RAM ;
- J1.4 WebView/OpenGL ;
- J1.5 rapport JSON ;
- J1.6 écran diagnostic ;
- J1.7 Capability Manager ;
- J1.8 profils de capacités.

**Gate :** démarrage, diagnostic, export JSON, incohérence détectée et test sur environnement ancien.

## J2 — Core + simulateur

- Core ;
- Event Bus ;
- VehicleState ;
- VehicleEvent ;
- serveur ;
- transport ;
- UI simulateur ;
- scénarios/replay ;
- tests intégration.

**Gate :** événements simulés reproductibles.

## J3 — Vehicle API

- schéma ;
- Fake Vehicle ;
- portes ;
- éclairage ;
- moteur ;
- carburant ;
- défauts ;
- scénarios complets.

## J4 — Peugeot 307

Lecture uniquement :
- profil ;
- OBD ;
- interfaces disponibles ;
- CAN lecture si accessible ;
- cartographie ;
- documentation des inconnues.

**Interdiction : CAN write.**

## J5 — 3D

- extension ;
- modèle low-poly ;
- rotation/zoom ;
- portes ;
- éclairage ;
- alertes ;
- qualité adaptative ;
- mode sans 3D.

## J6 — Trips

- stockage ;
- début/fin ;
- distance ;
- plein ;
- prix/litre ;
- coût/km.

## J7 — Radio / média

- abstraction ;
- FM ;
- DAB+ ;
- média selon capacités réelles.

## J8 — Extensions / thèmes

- manifest ;
- catalogue ;
- installation ;
- activation ;
- permissions ;
- thèmes ;
- sandbox.

## J9 — OTA

- manifest ;
- checksum ;
- signature ;
- téléchargement ;
- installation ;
- rollback.

## J10 — Réel

- autoradio ;
- Peugeot ;
- performances ;
- stabilité ;
- consommation ;
- sécurité ;
- récupération après panne ;
- documentation.
