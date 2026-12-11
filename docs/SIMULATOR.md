# Simulateur

Le simulateur est le banc d'intégration officiel.

```text
Browser
  ↓
Simulator Server
  ├─ Vehicle State
  ├─ Event Generator
  ├─ OBD
  ├─ Logical CAN
  ├─ Scenarios
  └─ Recorder
       ↓ HTTP/WebSocket
  Blobora Automotive
```

UI :
- état courant ;
- compteurs vitesse et régime à aiguille, doublés d'une valeur numérique simultanée et de l'unité ; indication explicite « indisponible » plutôt que zéro ;
- boutons ;
- sliders ;
- journal ;
- scénarios ;
- replay ;
- export/import JSON.

Exemple :
```json
{
  "name": "Porte + warnings",
  "steps": [
    {"afterMs": 0, "event": "DOOR_DRIVER_OPEN"},
    {"afterMs": 1000, "event": "HAZARD_ON"},
    {"afterMs": 5000, "event": "DOOR_DRIVER_CLOSED"},
    {"afterMs": 6000, "event": "HAZARD_OFF"}
  ]
}
```

Le simulateur peut exposer des profils Android (`androidApi`, `ramMb`, `webView`, `openGlEs`, `abi`) afin de tester les limitations.

Il manipule l'API sémantique autant que possible et ne doit pas imposer les détails Peugeot au reste du projet.

## Évolutions planifiées

Voir [cadrage simulation dynamique et indicateur de changement de rapport](ideas/dynamic-simulator-gear-advisor.md) et [roadmap du simulateur](simulator/ROADMAP.md). SIM-01 reste un socle manuel ; le modèle dynamique et les conseils sont des lots ultérieurs.

## Socle SIM-01 proposé

Voir [démarrage, limites et tests](../simulator/README.md). HTTP loopback uniquement, interface manuelle en SVG/HTML, observations conformes au contrat v1, scénario local séquentiel. Le diagramme cible ci-dessus ne signifie pas que WebSocket, replay temporisé ou bus logiques sont implémentés.


## SIM-02 — Scénarios temporisés

Le format v2 (voir [documentation](../simulator/README.md)) utilise des offsets absolus afterMs, des changements de signaux sémantiques et une validation atomique. La démonstration Sapin de Noël utilise exclusivement les signaux actuels ; défauts DTC/huile/ABS/ESP restent à spécifier. Le modèle dynamique et les réseaux logiques restent hors de ce lot.

## SIM-04 — Profils et réseaux logiques

Catalogue de profils synthétiques sélectionnable dans le banc ; générique, Peugeot (hypothèse de travail VAN-first/OBD complémentaire) et générique CAN. Les sources logiques sont affichées à côté des signaux sans changer la provenance SIMULATOR. Voir [documentation HTTP et limites](../simulator/README.md). Aucun décodage de trame ni moteur mécanique ; le profil Peugeot ne constitue pas une qualification terrain.


## SIM-05 — Profils Android et diagnostic

Le simulateur fournit un catalogue Android séparé du profil véhicule : un profil d'autoradio anonymisé dérivé du diagnostic remis, un profil cohérent et un profil à capacités inconnues. Le profil de l'autoradio est marqué `SIMULATED` et retire fabricant, modèle et carte. Il conserve les valeurs nécessaires aux scénarios : API 28, versions 15/12 avec version attendue 9, ABI ARM64/ARM32, RAM, volume de stockage de l'application, écran, WebView, OpenGL ES et sondes ciblées.

Les routes locales `GET /api/v1/android-profiles` et `POST /api/v1/android-profile` permettent de lister et sélectionner le profil. Le snapshot expose `androidProfile`; ce choix n'altère pas les observations de véhicule. La simulation vérifie les branches d'affichage et les capacités inconnues, mais ne mesure pas CPU/GPU, fluidité, thermique ou stabilité réelle du WebView.


## SIM-09 — Modèle mécanique dynamique

Deux profils mécaniques indépendants du catalogue électronique, pas déterministes de 100 ms, transmission manuelle N/1–5, embrayage, accélérateur, frein, calage et régime hors plage explicite. Voir [utilisation et limites](../simulator/README.md). SIM-10 apportera les scénarios et le moteur de conseil ; aucune validation matérielle ni nouvelle API de rapport réel.


## SIM-10 — Conseil et scénarios de conduite

Moteur de conseil indépendant du transport, règles paramétrables dans le profil mécanique, temporisation et hystérésis sur temps simulé. Format distinct de scénario de conduite et démo reproductible, arrêt/reset, import/export de la définition ; voir [documentation](../simulator/README.md). Ni estimation réelle de rapport ni qualification matérielle.


## SIM-06 — Enregistrement et replay

Le journal temporel v1 est distinct du format de scénario : il archive les modifications appliquées, avec offsets monotones, profil électronique sélectionné et provenance `SIMULATED`. L’import strict et le replay contrôlé sont documentés dans [le README du simulateur](../simulator/README.md). La capture est locale et synthétique ; aucun flux véhicule n’est enregistré.
