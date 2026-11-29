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
