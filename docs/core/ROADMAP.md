# Roadmap — Core & Vehicle API

**Préfixe :** CORE · **Progression initiale :** 5/11

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| CORE-J1 | Contrats et fournisseurs | CORE-01 à CORE-02 | 2/2 |
| CORE-J2 | Data Hub, sécurité et capacités | CORE-03 à CORE-05 | 3/3 |
| CORE-J3 | Diagnostic et extensions | CORE-06, CORE-07, CORE-09, CORE-11 | 4/4 |
| CORE-J4 | Mise à jour et récupération | CORE-08 | 1/1 |
| CORE-J5 | Packs véhicule | CORE-10 | 1/1 |

## Tâches

- ☑ **CORE-01 — Contrat machine-readable Vehicle API v1** : schéma, enveloppe d'observation, unités, qualité, validité, provenance, origine, horodatages et TTL. Exemples et tests de validation ; contrat validé et PR #15 fusionnée. Dépend de : cadrage dans `docs/VEHICLE_API.md`.
- ☑ **CORE-02 — Interfaces DataProvider et cycle de vie** : connexion, déconnexion, découverte des capacités, lecture sémantique bornée, erreurs explicites et gestion des ressources. Référence hors véhicule, 7 tests locaux et CI verte ; PR #30 fusionnée. Dépend de : CORE-01.
- ☑ **CORE-03 — Vehicle Data Hub et arbitrage multi-sources** : référence Python hors véhicule, observations par fournisseur, fraîcheur/TTL, qualité, conflits et priorités par signal/profil. 7 tests dédiés, suite Python complète (55 tests) et CI verte ; PR #31 fusionnée. Dépend de : CORE-01, CORE-02.
- ☑ **CORE-04 — Permissions et frontière de sécurité** : référence hôte pour le refus par défaut, l'octroi explicite et l'accès sémantique médiatisé ; écritures véhicule désactivées. 7 tests dédiés, suite Python complète (62 tests) et CI verte ; PR #32 fusionnée. La sandbox OS reste hors lot. Dépend de : CORE-01.
- ☑ **CORE-05 — Capability Manager** : référence hôte pour les prérequis matériels/logiciels et les états compatible, compatible dégradé ou incompatible ; seules les capacités observées satisfont les prérequis. 8 tests dédiés, suite Python complète (70 tests) et CI verte ; PR #33 fusionnée. Dépend de : CORE-04.
- ☑ **CORE-06 — Service de diagnostic des capacités Android** : collecte non-UI des API/SDK réellement exposés, distinction déclarations/observations et modèle de rapport JSON. Dépend de : CORE-01 ; indépendant du Capability Manager. Contrat et collecteur candidat fusionnés (#20) ; qualification Android 9 réussie (#21) ; matériel réel restant.
- ☑ **CORE-07 — Extension Manager et cycle de vie** : référence hôte pour le manifeste, la version d'API, les permissions et le cycle de vie ; pas d'exécution ni de sandbox OS revendiquée. 11 tests dédiés, suite Python complète (81 tests) et CI verte ; PR #34 fusionnée. Dépend de : CORE-04, CORE-05.
- ☑ **CORE-08 — Mise à jour et récupération du Core** : référence hôte pour l'intégrité, la compatibilité, la transaction et le rollback ; aucune clé, persistance de récupération ni opération de déploiement réel. 13 tests dédiés, suite Python complète (94 tests) et CI verte ; PR #35 fusionnée. Dépend de : CORE-07.

- ☑ **CORE-09 — Diagnostic terrain enrichi et configuration privée (ID-15/16)** : import volontaire de contact, export PNG/JSON, partage et e-mail avec confirmation. Dépend de : CORE-06. APK autonome de qualification, non Launcher final. PR #26 fusionnée ; CI et APK 0.2 livrés, matériel restant.

- ☑ **CORE-10 — Contrat et inspection de packs véhicule (ID-13/15)** : manifeste v1, intégrité, contrôle structurel hors ligne, sections facultatives, séparation privé/partageable. Pas d’installation ni validation sémantique. Dépend de : CORE-01, SIM-04.

- ☑ **CORE-11 — Correctif diagnostic Android moderne** : cible API 36, minimum technique conservé, qualification API 28/36 et modes avancés documentés. Dépend de : CORE-09. PR #28 fusionnée ; CI API 28/36 verte, APK 0.3 livré, matériel restant.

Le service CORE-06 fournit les données et le modèle de diagnostic ; LCH-01 en construit l'écran. Aucune tâche de réalisation n'est déclarée terminée à l'ouverture de la roadmap. Les documents existants sont des spécifications, pas une implémentation.
