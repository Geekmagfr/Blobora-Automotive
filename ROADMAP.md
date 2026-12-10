# ROADMAP.md — Roadmap maître de Blobora Automotive

**Version :** 0.x — projet en phase de cadrage et de structuration  
**Mise à jour :** 2026-12-10  
**Rôle :** vue d'ensemble des composants, de leur progression et des jalons transversaux. Le détail des tâches appartient aux roadmaps de composants ; le travail actif est exclusivement dans `CURRENT_SPRINT.md` ; les idées non engagées sont dans `IDEES.md`.

## Règles de lecture

☑ validé et fusionné · ◐ en cours ou en revue · ☐ planifiée · — à placer · ⊘ abandonnée (date et raison, non comptée) · [!] bloquée (raison obligatoire).

La progression est toujours **tâches validées / tâches planifiées ou en cours**. Une tâche ne passe à ☑ qu'après réalisation, critères d'acceptation satisfaits, tests réellement exécutés et fusion de la PR. Une spécification ou une intention ne constitue pas une fonctionnalité livrée.

## Composants et progression

| Composant | Roadmap détaillée | Préfixe | Périmètre | Progression initiale |
|---|---|---:|---|---:|
| Core & Vehicle API | [docs/core/ROADMAP.md](docs/core/ROADMAP.md) | CORE | Noyau embarqué, contrats, capacités, données véhicule | 5/11 |
| Launcher | [docs/components/launcher/ROADMAP.md](docs/components/launcher/ROADMAP.md) | LCH | Interface embarquée, widgets et navigation | 1/9 |
| Companion | [docs/components/companion/ROADMAP.md](docs/components/companion/ROADMAP.md) | CMP | Application compagnon responsive/PWA | 0/6 |
| Blobora Auto Cloud | [docs/components/cloud/ROADMAP.md](docs/components/cloud/ROADMAP.md) | CLD | Application privée intégrée à Blobora Portal | 0/12 |
| Blobbox | [docs/components/blobbox/ROADMAP.md](docs/components/blobbox/ROADMAP.md) | BBX | Matériel, périphériques et traitements externes | 0/7 |
| Simulateur | [docs/simulator/ROADMAP.md](docs/simulator/ROADMAP.md) | SIM | Banc de test web, scénarios, replay et profils Android | 5/10 |

**État :** CORE-01 et SIM-01 sont validés et fusionnés ; CORE-06 est validé sur émulateur et fusionné ; SIM-02 est validé et fusionné ; SIM-04 est validé et fusionné ; SIM-09 est validé et fusionné ; SIM-10 est validé et fusionné ; CORE-09 et CORE-11 sont fusionnées et qualifiées sur émulateur ; LCH-01 est fusionnée et qualifiée sur émulateur ; CORE-10 est fusionnée ; CORE-02 en revue. Les progressions ci-dessus suivent les tâches de réalisation, pas le volume de documentation déjà écrit. Aucune tâche de réalisation n'est donc déclarée terminée à l'ouverture de ce pilotage.

## Jalons transversaux

La roadmap des jalons transversaux et de leurs critères de sortie est conservée dans [docs/ROADMAP.md](docs/ROADMAP.md). Les jalons transversaux restent la référence pour les dépendances entre composants :

| Jalon | Sujet | État initial | Dépendances principales |
|---|---|---|---|
| J0 | Cadrage, exigences, décisions et audit OSS | ☐ À consolider | Aucun |
| J1 | Contrats partagés et parcours simulé | ☐ Planifié | J0 |
| J2 | Communications, formats et transfert sécurisé | ☐ Planifié | J1 |
| J3 | Core embarqué et Launcher | ☐ Planifié | J1, J2 |
| J4 | Companion | ☐ Planifié | J1, J2 |
| J5 | Blobora Auto Cloud dans Portal | ☐ Planifié | J1, J2 |
| J6 | Blobbox et périphériques | ☐ Planifié | J1, J2 |
| J7 | Intégration véhicule et portabilité | ☐ Planifié | J3, J6 |
| J8 | Extensions, mises à jour et industrialisation | ☐ Planifié | Socle stabilisé |

Les jalons transversaux ne dupliquent pas le statut des tâches de composants. Ils ne sont déclarés livrés que lorsque leurs critères de sortie sont démontrés par les composants concernés.

## Prochaines tâches proposées

Le sprint actif est défini dans [CURRENT_SPRINT.md](CURRENT_SPRINT.md). Les tâches qui n'y figurent pas ne sont pas autorisées à démarrer sans accord explicite du propriétaire du projet.

## Documents de pilotage

- [Sprint courant](CURRENT_SPRINT.md)
- [Boîte à idées](IDEES.md)
- [Instructions de travail IA](AI_WORKFLOW.md)
- [Instructions Claude Code](CLAUDE.md)
- [Critères d'acceptation validés](ACCEPTANCE_TESTS.md)
- [Roadmap des jalons transversaux](docs/ROADMAP.md)

## Historique et règle de mise à jour

Les identifiants de tâches sont séquentiels, propres à leur composant, jamais renumérotés ni réutilisés. Toute modification d'état met à jour dans la même PR la roadmap du composant, cette roadmap maître, le sprint si nécessaire et les critères d'acceptation. Les progressions sont recalculées depuis les états des tâches, jamais estimées à la main.
