# Roadmap — Simulateur

**Préfixe :** SIM · **Progression initiale :** 0/8

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| SIM-J1 | Socle et scénarios | SIM-01 à SIM-02 | 0/2 |
| SIM-J2 | Données et profils simulés | SIM-03 à SIM-05 | 0/3 |
| SIM-J3 | Replay et intégrations | SIM-06 à SIM-08 | 0/3 |

## Tâches

- ☐ **SIM-01 — Socle du simulateur web** : application locale, interface et démarrage reproductible ; états synthétiques éditables.
- ☐ **SIM-02 — Événements et scénarios** : format de scénario, séquences temporisées, import/export JSON et validation. Dépend de : CORE-01.
- ☐ **SIM-03 — Compatibilité Vehicle API** : observations et événements conformes au contrat versionné, origine SIMULATED. Dépend de : CORE-01, CORE-02.
- ☐ **SIM-04 — Profils véhicule et réseaux logiques** : profils génériques et Peugeot, sources logiques VAN/OBD/CAN sans prétendre reproduire des trames physiques non validées.
- ☐ **SIM-05 — Profils Android et diagnostic** : SDK, ABI, RAM, WebView, OpenGL ES et incohérences déclarées/observées.
- ☐ **SIM-06 — Enregistrement et replay** : capture, rejeu à vitesse contrôlée et export d'un journal reproductible.
- ☐ **SIM-07 — Intégration Emulator / BlueStacks** : tests APK automatisables lorsque possible ; distinguer émulation et matériel réel.
- ☐ **SIM-08 — Simulateur en ligne et télécommande Cloud** : fonctions du Mode Autoradio Cloud et scénario multi-appareils, avec authentification. Dépend de : CLD-04, J2.

Le document [SIMULATOR.md](../SIMULATOR.md) décrit une cible fonctionnelle, pas un simulateur implémenté.
