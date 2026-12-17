# ROADMAP.md — Roadmap maître de Blobora Automotive

**Version :** 0.x — projet en phase de cadrage et de structuration  
**Mise à jour :** 2026-12-17
**Rôle :** vue d'ensemble des composants, de leur progression et des jalons transversaux. Le détail des tâches appartient aux roadmaps de composants ; le travail actif est exclusivement dans `CURRENT_SPRINT.md` ; les idées non engagées sont dans `IDEES.md`.

## Règles de lecture

☑ validé et fusionné · ◐ en cours ou en revue · ☐ planifiée · — à placer · ⊘ abandonnée (date et raison, non comptée) · [!] bloquée (raison obligatoire).

La progression est toujours **tâches validées / tâches planifiées ou en cours**. Une tâche ne passe à ☑ qu'après réalisation, critères d'acceptation satisfaits, tests réellement exécutés et fusion de la PR. Une spécification ou une intention ne constitue pas une fonctionnalité livrée.

## Composants et progression

| Composant | Roadmap détaillée | Préfixe | Périmètre | Progression |
|---|---|---:|---|---:|
| Core & Vehicle API | [docs/core/ROADMAP.md](docs/core/ROADMAP.md) | CORE | Noyau embarqué, contrats, capacités, données véhicule | 11/11 |
| Launcher | [docs/components/launcher/ROADMAP.md](docs/components/launcher/ROADMAP.md) | LCH | Interface embarquée, widgets et navigation | 13/37 |
| Companion | [docs/components/companion/ROADMAP.md](docs/components/companion/ROADMAP.md) | CMP | Application compagnon responsive/PWA | 2/6 |
| Blobora Auto Cloud | [docs/components/cloud/ROADMAP.md](docs/components/cloud/ROADMAP.md) | CLD | Application privée intégrée à Blobora Portal | 4/12 |
| Blobbox | [docs/components/blobbox/ROADMAP.md](docs/components/blobbox/ROADMAP.md) | BBX | Matériel, périphériques et traitements externes | 1/7 |
| Simulateur | [docs/simulator/ROADMAP.md](docs/simulator/ROADMAP.md) | SIM | Banc de test web, scénarios, replay et profils Android | 10/10 |

**État :** SIM-05 est validé et fusionné (PR #67) ; SIM-06 (PR #72) est validé et fusionné avec capture/replay synthétiques ; SIM-07 est clôturé sur la CI Android Emulator API 28/36 déjà exercée en PR #45 ; SIM-08 est clôturé via les tests d'intégration Cloud Portal PR #147/#148 ; le simulateur est complet (10/10) ; aucun essai BlueStacks ou matériel ; profil Android synthétique anonymisé, sans qualification matérielle. CORE-01 à CORE-11 et SIM-01 sont validés et fusionnés ; SIM-02 est validé et fusionné ; SIM-03 est validé et fusionné (PR #48) ; SIM-04 est validé et fusionné ; SIM-09 est validé et fusionné ; SIM-10 est validé et fusionné ; CORE-09 et CORE-11 sont fusionnées et qualifiées sur émulateur ; LCH-01 à LCH-05 et LCH-10 sont fusionnées et qualifiées sur émulateurs ; LCH-10 (thèmes clair/sombre et checklist fonctionnelle, PR #76) est fusionnée ; LCH-11 (maquette navigateur, PR #78, commit `53ae667`) est fusionnée, CI PR contract et Android API 28/36 vertes, revue visuelle navigateur 16:9 et 800×480 ; prototype sans intégration Android ni validation matérielle ; CORE-10 est fusionnée ; CLD-03 est fusionnée dans Portal (PR #144) et revue visuellement en local. J1-01 (PR #50) et J1-02 (PR #52) sont fusionnés avec CI PR/post-fusion vertes ; le gate J1 de parcours simulé conforme est validé en mémoire. J2-01 (Cloud–Companion HTTPS/JSON, PR #54/#55) est fusionné avec CI PR/post-fusion vertes ; J2-02 (canal de télécommande synthétique, PR #57) est fusionné avec CI PR/post-fusion vertes ; J2-03 définit l'appairage Launcher–Cloud par OAuth Device Authorization (PR #59) ; l'évolution Portal et la preuve véhicule J7.1 restent requises. J2-04 définit et teste le package de configuration signé Cloud → Launcher (PR #61, CI PR/post-fusion vertes) ; J2-05 définit et teste l'upload opt-in des GPX Launcher → Cloud (PR #63, CI PR/post-fusion vertes). BBX-01 (PR #69/#70) a cadré l’approvisionnement OBD-II/EOBD et présélectionné des plateformes de calcul Blobbox sans achat ni test matériel ; choix final suspendu aux exigences et disponibilités. J2-06, transport local vers passerelle VAN/CAN, est différé vers BBX-03/04 ; OBD-II/EOBD en lecture seule avec adaptateur commercial traçable est la priorité véhicule. Le gate J2 Cloud/Launcher est terminé. CLD-04 est livré dans Portal (PR #147/#148, CI PR/post-fusion vertes) ; le simulateur multi-appareils reste synthétique. LCH-12 (dispositions d’accueil et bibliothèque d’applications Android) est fusionnée par les PR #80/#81, avec CI de PR Android API 28/36 et contract verte, puis contract post-fusion vert ; aucune validation matérielle n’est revendiquée. LCH-08 est livrée par la PR #83 ; le moteur Kotlin est cohérent avec le simulateur par vecteurs synthétiques, le widget reste consultatif et sans raccordement véhicule, et les CI contrat/Android Emulator API 28/36 sont vertes.

**Companion :** CMP-01 (PR #84) et CMP-02 (PR #86) sont fusionnées ; la coquille responsive est installable en PWA et testée par Chrome/Safari desktop. Aucun compte, API Cloud, donnée véhicule ou test sur téléphone réel n’est revendiqué.

## Jalons transversaux

La roadmap des jalons transversaux et de leurs critères de sortie est conservée dans [docs/ROADMAP.md](docs/ROADMAP.md). Les jalons transversaux restent la référence pour les dépendances entre composants :

| Jalon | Sujet | État initial | Dépendances principales |
|---|---|---|---|
| J0 | Cadrage, exigences, décisions et audit OSS | ☐ À consolider | Aucun |
| J1 | Contrats partagés et parcours simulé | ☑ Terminé | J0 |
| J2 | Communications Cloud/Launcher, formats et transfert sécurisé (transport local différé) | ☑ Terminé pour le périmètre Cloud/Launcher | J1 |
| J3 | Core embarqué et Launcher | ☐ Planifié | J1, J2 |
| J4 | Companion | ☐ Planifié | J1, J2 |
| J5 | Blobora Auto Cloud dans Portal | ☐ Planifié | J1, J2 |
| J6 | Blobbox et périphériques | ☐ Planifié | J1, J2 |
| J7 | Intégration véhicule et portabilité | ☐ Planifié | J3, J6 |
| J8 | Extensions, mises à jour et industrialisation | ☐ Planifié | Socle stabilisé |
| J9 | Synchronisation résiliente autoradio ↔ Auto Cloud | ☐ Planifié (cadrage) | J2, socles J3/J5 ; J4 pour le relais éventuel, J7.1 pour données réelles |

Les jalons transversaux ne dupliquent pas le statut des tâches de composants. Ils ne sont déclarés livrés que lorsque leurs critères de sortie sont démontrés par les composants concernés.

## Prochaines tâches proposées

**LCH-13 — Référence Launcher unique** est en revue dans la [PR #89](https://github.com/Geekmagfr/Blobora-Automotive/pull/89). À la demande d’Eric, **LCH-16 / ID-17** avance sur une branche empilée sur cette référence : widget Android OEL 4:1, animation seule et 83 clips intégrés. LCH-14/15 restent réservées dans le cadrage d’entretien en revue. La licence amont des clips OEL est documentée comme non déterminée.

**LCH-29 à LCH-33 — Thèmes d’interface et widgets universels** : chantier explicitement autorisé le 15/12/2026. Cadrage et réalisation web CLD-31 dans Portal d’abord, puis report Automotive après validation. Voir [spécification](docs/components/launcher/THEME_ENGINE.md).

**LCH-37 — Validation visuelle Origin** : outillage de développement autorisé le 17/12/2026 ; [procédure](docs/components/launcher/VISUAL_VALIDATION.md). Les autres thèmes sont différés.

## Documents de pilotage

- [Sprint courant](CURRENT_SPRINT.md)
- [Boîte à idées](IDEES.md)
- [Instructions de travail IA](AI_WORKFLOW.md)
- [Instructions Claude Code](CLAUDE.md)
- [Critères d'acceptation validés](ACCEPTANCE_TESTS.md)
- [Roadmap des jalons transversaux](docs/ROADMAP.md)

## Historique et règle de mise à jour

Les identifiants de tâches sont séquentiels, propres à leur composant, jamais renumérotés ni réutilisés. Toute modification d'état met à jour dans la même PR la roadmap du composant, cette roadmap maître, le sprint si nécessaire et les critères d'acceptation. Les progressions sont recalculées depuis les états des tâches, jamais estimées à la main.
