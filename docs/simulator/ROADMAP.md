# Roadmap — Simulateur

**Préfixe :** SIM · **Progression :** 9/10

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| SIM-J1 | Socle et scénarios | SIM-01 à SIM-02 | 2/2 |
| SIM-J2 | Données et profils simulés | SIM-03 à SIM-05 | 3/3 |
| SIM-J3 | Replay et intégrations | SIM-06 à SIM-08 | 2/3 |
| SIM-J4 | Simulation dynamique et conseils | SIM-09 à SIM-10 | 2/2 |

## Tâches

- ☑ **SIM-01 — Socle du simulateur web** : application locale, interface et démarrage reproductible ; états synthétiques éditables ; compteurs de vitesse et régime à aiguille avec valeur numérique simultanée, états indisponibles distincts de zéro. PR #17 et #18 fusionnées, CI navigateur réussie.
- ☑ **SIM-02 — Événements et scénarios** : format de scénario v2, séquences temporisées, arrêt, import/export JSON et validation ; démo synthétique Sapin de Noël. Dépend de : CORE-01.
- ☑ **SIM-03 — Compatibilité Vehicle API** : clôture de suivi de la conformité déjà implémentée avec SIM-01 ; observations et événements au format d'observation v1, origine SIMULATED. La CI valide les deux collections contre le schéma strict. À la clôture SIM-03, aucun schéma d'événement autonome n'était défini ; J1-01 ajoute maintenant ce contrat, sans fixer de transport. Dépend de : CORE-01, CORE-02.
- ☑ **SIM-04 — Profils véhicule et réseaux logiques** : profils génériques et Peugeot, sources logiques VAN/OBD/CAN sans prétendre reproduire des trames physiques non validées.
- ☑ **SIM-05 — Profils Android et diagnostic** : profils cohérent, incohérent et inconnu sélectionnables ; profil d'autoradio anonymisé marqué SIMULATED, avec version déclarée/rapportée/attendue, ABI, RAM, volume app, écran, WebView, OpenGL ES et sondes API. Données constructeur, modèle et carte retirées. Contrat Android v1, tests API, indépendance vis-à-vis des états véhicule, syntaxe JavaScript et smoke Chrome vérifiés. PR #67 et CI PR/post-fusion vertes. Aucun test matériel ou de performance réel.
- ☑ **SIM-06 — Enregistrement et replay** : capture, rejeu à vitesse contrôlée et export d'un journal reproductible. Journal v1 distinct des scénarios ; validation stricte, import atomique, capture et rejeu annulables avec vitesses bornées. CI PR et post-fusion réussies. Aucun enregistrement matériel.
- ☑ **SIM-07 — Intégration Android Emulator / BlueStacks**
  CI Android Emulator API 28/36 vérifiée via PR #45 ; aucun run BlueStacks, aucun test matériel. : tests APK automatisés sur Android Emulator API 28/36 ; distinguer émulation et matériel réel. BlueStacks et autoradio physique non testés.
- ☐ **SIM-08 — Simulateur en ligne et télécommande Cloud** : fonctions du Mode Autoradio Cloud et scénario multi-appareils, avec authentification. Dépend de : CLD-04, J2.

- ☑ **SIM-09 — Simulation dynamique moteur/transmission (ID-11)** : profil mécanique distinct du profil électronique, corrélation vitesse/régime/rapport, embrayage, charge et modes manuel/dynamique. Dépend de : SIM-01, SIM-04. Critères : calcul reproductible par rapport, absence de couplage au point mort et embrayage ouvert, cas de calage ou incohérence traités explicitement, données synthétiques partout.
- ☑ **SIM-10 — Scénarios de conduite et indicateur de rapport (ID-12)** : tester le même moteur de conseil que le futur Launcher, scénarios stables, accélération, rétrogradage et incidents ; règles et seuils paramétrables, hystérésis, absence de conseil si données incertaines. Dépend de : SIM-02, SIM-09. Critères : séquences rejouables, tests positifs et négatifs avec données synthétiques, aucune commande véhicule.

Le document [SIMULATOR.md](../SIMULATOR.md) décrit la cible et le socle SIM-01 proposé à la revue.
