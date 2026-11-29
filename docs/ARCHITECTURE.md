# Architecture

```text
UI / Themes
     ↓
Extensions / SDK
     ↓
Core minimal
 ├─ Events
 ├─ Vehicle API
 ├─ Permissions
 ├─ Capabilities
 └─ Updates
     ↓
Vehicle Profiles ←→ Hardware Adapters
     ↓
OBD / CAN / MCU
```

Règle :
```text
3D → Vehicle API → Adapter → CAN
```
et jamais :
```text
3D → trame CAN Peugeot
```

Le Core reste indépendant de toute voiture.

Vehicle Profile = logique et caractéristiques du véhicule.

Hardware Adapter = accès technique aux données.

Extension = fonctionnalité.

Theme = apparence.

Web bridge = API blanche, versionnée et limitée.

Toute rupture d'API doit être versionnée.
