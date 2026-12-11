# Roadmap — Blobbox

**Préfixe :** BBX · **Progression initiale :** 0/7

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| BBX-J1 | Cadrage matériel et intégration | BBX-01 à BBX-03 | 0/3 |
| BBX-J2 | Logiciel et traitements | BBX-04 à BBX-06 | 0/3 |
| BBX-J3 | Validation et documentation | BBX-07 | 0/1 |

## Tâches

- ◐ **BBX-01 — Cadrage matériel et choix de plateforme** : comparer séparément l’adaptateur OBD-II/EOBD et le calculateur Blobbox, les solutions commerciales et une conception propre, interfaces, consommation publiée, sécurité, support/firmware, prix/stock datés et coût complet. Les candidats et leurs limites sont documentés dans [le plan passerelle véhicule](../../hardware/vehicle-gateway-plan.md) et la [revue de plateformes](hardware-platform-review.md). La sélection reste provisoire ; aucun achat ni test matériel n’est revendiqué.
- ☐ **BBX-02 — Alimentation et intégration automobile** : protections, transitoires, veille, démarrage/arrêt, consommation, thermique et sécurité électrique.
- ☐ **BBX-03 — Interfaces et périphériques** : USB, réseau, stockage, caméras et interfaces véhicule nécessaires ; audit transceiver, révisions et sécurité des bus. L'OBD-II lecture seule est prioritaire ; VAN/CAN reste conditionnel.
- ☐ **BBX-04 — Acquisition et transport des données** : contrats avec Launcher, Core et Cloud indépendants du matériel. Dépend de : CORE-01, J2 ; le transport véhicule local attend BBX-01/03 et un banc validé.
- ☐ **BBX-05 — Prototype logiciel et mises à jour** : prototype isolé, journalisé, supervisé et récupérable ; intégrité et rollback.
- ☐ **BBX-06 — Traitements vidéo/IA et performances** : latence, précision, mémoire, consommation et température ; capacités de calcul distinctes de celles de l'écran, profil avancé et repli en cas de déconnexion. Aucune homologation d'aide à la conduite n'est présumée.
- ☐ **BBX-07 — Validation d'intégration et documentation** : déconnexions, redémarrages, modes dégradés, sécurité et installation.

Aucun matériel Blobbox n'est déclaré conçu ou validé.
