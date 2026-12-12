# Roadmap — Blobora Auto Cloud

**Préfixe :** CLD · **Progression :** 4/14

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| CLD-J1 | Accès et première maquette | CLD-01 à CLD-02 | 2/2 |
| CLD-J2 | UI autoradio et simulateur en ligne | CLD-03 à CLD-04 | 2/2 |
| CLD-J3 | Configuration et transfert | CLD-05 à CLD-07 | 0/3 |
| CLD-J4 | Trajets, énergie et statistiques | CLD-08 à CLD-12 | 0/5 |
| CLD-J5 | Entretiens véhicule et synchronisation | CLD-13 à CLD-14 | 0/2 |

## Tâches

- ☑ **CLD-01 — Accès privé, identité et rôles** : modèle d'accès documenté ; aucune implémentation d'accès véhicule.
- ☑ **CLD-02 — Intégration à Blobora Portal et première maquette** : module Portal privé, cadre visuel, icône et maquette Hello World ; Mode Autoradio et retour vérifiés visuellement.
- ☑ **CLD-03 — UI commune et Mode Autoradio** : intégration de l'UI commune LCH-03 dans Portal, retour portail, navigation au clavier et états véhicule indisponibles. PR Portal #144 fusionnée ; revue visuelle Safari locale le 11/12/2026. La zone Cloud remplit la fenêtre de contenu ; les commandes Safari restent visibles. Aucune validation tactile sur téléphone ni autoradio réel.
- ☑ **CLD-04 — Simulateur en ligne et télécommande** : sessions Portal privées multi-appareils, commandes synthétiques authentifiées et snapshots same-origin HTTPS/JSON ; limites de session/TTL, schéma, taille, cadence, révision et déduplication couvertes par les tests. PR Portal #147/#148, CI PR et post-fusion vertes. Aucun test de déploiement public, smartphone réel, autoradio ou véhicule. Transport véhicule local hors périmètre. Dépend de : CLD-03 ☑, SIM-01 ☑, J2 périmètre Cloud/Launcher ☑.
- ☐ **CLD-05 — Configuration du Launcher depuis Cloud** : widgets, raccourcis, icônes, disposition, véhicule et prévisualisation. Dépend de : LCH-03.
- ☐ **CLD-06 — Package de configuration et transfert** : package versionné/authentifié, envoi à l'autoradio, accusé de réception et erreurs. Dépend de : J2, CLD-05.
- ☐ **CLD-07 — Import local hors ligne** : import depuis stockage local/clé USB, intégrité et compatibilité. Dépend de : CLD-06.
- ☐ **CLD-08 — Import GPX et historique des trajets** : distinguer valeurs GPX, télémétrie, calculs et saisies ; ne pas inventer les données absentes. Dépend de : J2-05.
- ☐ **CLD-09 — Visualisation des traces** : une ou plusieurs traces, légende/couleurs, sans fond cartographique initialement, plein écran. Dépend de : CLD-08.
- ☐ **CLD-10 — Historique des pleins et recharges** : date, énergie, quantité, prix, coût, véhicule et odomètre si disponible ; filtres et corrections.
- ☐ **CLD-11 — Calculs de coûts et statistiques** : coût par trajet/km, moyennes et graphiques avec hypothèses, sources et facteurs d'émission.
- ☐ **CLD-12 — Confidentialité, export et évolution fonctionnelle** : rétention, export/suppression, protection GPX, contrôle des imports et revue ergonomique.

- ☐ **CLD-13 — Contrat partagé Entretiens v1** : fixer les arbitrages du [cahier Entretiens](../../VEHICLE_MAINTENANCE.md), réutiliser `vehicle.odometer`, définir modèle versionné, validations, permissions/scopes, synchronisation, idempotence et vecteurs de recette synthétiques. Dépend de : J2-03, CORE-03, CLD-01 ; aucun accès réel à ce stade.
- ☐ **CLD-14 — Entretiens dans Blobora Portal** : implémenter dans le module privé Cloud le formulaire, le calcul métier, l’historique, les révisions, la réconciliation et l’état de synchronisation selon CLD-13 ; vérifier isolation, permissions et parité des règles, en coordination avec LCH-14/LCH-15. Dépend de : CLD-13, CLD-02, implémentation des grants/appartenances requis ; association J7 avant données réelles.

Le cahier des charges détaillé existe dans [README fonctionnel Cloud](README.md). Certaines fonctions y sont des propositions à confirmer avant implémentation. Aucune fonction Cloud n'est déclarée livrée.
