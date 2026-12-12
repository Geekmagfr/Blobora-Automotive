# Roadmap — Companion

**Préfixe :** CMP · **Progression :** 1/6

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| CMP-J1 | Socle et installation | CMP-01 à CMP-02 | 1/2 |
| CMP-J2 | Identité et consultation | CMP-03 à CMP-04 | 0/2 |
| CMP-J3 | Synchronisation et UI partagée | CMP-05 à CMP-06 | 0/2 |

## Tâches

- ☑ **CMP-01 — Socle web responsive** : coquille web locale statique, navigation, adaptation smartphone/tablette/ordinateur, états vides et erreurs accessibles. CI contrat et revue Safari ; aucune API, PWA, donnée véhicule ou validation matérielle.
- ◐ **CMP-02 — Parcours d'installation PWA** : possibilité d'installation, invitation non répétitive, choix « Installer » / « Rappeler plus tard » et aide selon Android/iOS. Service worker limité aux fichiers statiques de l’interface.
- ☐ **CMP-03 — Identité, appairage et autorisations** : associer compte et véhicule, définir les droits et sécuriser les sessions. Dépend de : CLD-01, CORE-04.
- ☐ **CMP-04 — Consultation des données véhicule** : API autorisées, provenance, fraîcheur et indisponibilité. Dépend de : CORE-01, CLD-03.
- ☐ **CMP-05 — Synchronisation et mode hors ligne** : réseau intermittent, cache, reprise et conflits selon contrats versionnés. Dépend de : J2, CLD-03.
- ☐ **CMP-06 — UI commune Launcher / Companion** : réutiliser la même UI sémantique et visuelle, avec adaptation au contexte. Dépend de : LCH-03, CLD-02.

Le jalon CMP-01 fournit une coquille web locale navigable. Aucune application de production, PWA installable ni connexion Cloud/véhicule n'est déclarée livrée.
