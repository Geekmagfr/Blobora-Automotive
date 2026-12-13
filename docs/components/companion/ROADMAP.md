# Roadmap — Companion

**Préfixe :** CMP · **Progression :** 2/6

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| CMP-J1 | Socle et installation | CMP-01 à CMP-02 | 2/2 |
| CMP-J2 | Identité et consultation | CMP-03 à CMP-04 | 0/2 |
| CMP-J3 | Synchronisation et UI partagée | CMP-05 à CMP-06 | 0/2 |

## Tâches

- ☑ **CMP-01 — Socle web responsive** : coquille web locale statique, navigation, adaptation smartphone/tablette/ordinateur, états vides et erreurs accessibles. CI contrat et revue Safari ; aucune API, PWA, donnée véhicule ou validation matérielle.
- ☑ **CMP-02 — Parcours d'installation PWA** : manifeste et icônes, invitation non répétitive, report de sept jours, refus durable et aide Android/iOS accessible depuis Réglages. Service worker limité aux ressources statiques, shell disponible hors ligne après première visite. PR #86, CI PR/post-fusion et revue Safari desktop réussies ; aucun téléphone réel testé.
- ☐ **CMP-03 — Identité, appairage et autorisations** : associer compte et véhicule, définir les droits et sécuriser les sessions. Dépend de : CLD-01, CORE-04.
- ☐ **CMP-04 — Consultation des données véhicule** : API autorisées, provenance, fraîcheur et indisponibilité. Dépend de : CORE-01, CLD-03.
- ☐ **CMP-05 — Synchronisation et mode hors ligne** : réseau intermittent, cache, reprise et conflits selon contrats versionnés. Dépend de : J2, CLD-03.
- ☐ **CMP-06 — UI commune Launcher / Companion** : réutiliser la même UI sémantique et visuelle, avec adaptation au contexte. Dépend de : LCH-03, CLD-02.

CMP-01 fournit la coquille web locale navigable ; CMP-02 ajoute son installation PWA et sa coquille statique hors ligne. Aucune connexion Cloud, identité Companion, donnée véhicule ou validation matérielle n'est déclarée livrée.
