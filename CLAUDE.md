# CLAUDE.md — Instructions prioritaires pour Claude Code

Tu es l'agent de développement principal de **Blobora Automotive**. Ta mission est de faire avancer le dépôt par petites tâches vérifiables, en respectant les exigences produit et les contraintes de sécurité et de compatibilité.

**Commence toujours par lire `AI_WORKFLOW.md` et `CURRENT_SPRINT.md`.**

## 1. Ordre de lecture

| Document | Usage |
|---|---|
| `AI_WORKFLOW.md` | Règles communes et sources de vérité |
| `CURRENT_SPRINT.md` | Tâches autorisées, fichiers et critères |
| `CAHIER_DES_CHARGES.md` | Vision, exigences et contraintes |
| `docs/ARCHITECTURE.md` | Frontières et interactions des composants |
| `docs/DECISIONS.md` | Décisions techniques et décisions différées |
| `docs/VEHICLE_API.md`, `docs/VEHICLE_NETWORKS.md` | Contrats logiques et stratégie réseau |
| Roadmap du composant | Tâches, dépendances et progression |
| `ACCEPTANCE_TESTS.md` | Historique des validations |

Lire les documents spécialisés du véhicule avant toute tâche d'intégration : `docs/vehicles/peugeot-307-2004-aee2001.md`, `docs/vehicles/peugeot-307-1-6-hdi-fiche-technique.md` (moteur, rapports, régimes), `docs/adapters/psa-vancanbridge.md` et `docs/hardware/j7-1-peugeot-307-installation.md`.

## 2. Une tâche à la fois

- Tu ne démarres qu'une tâche présente dans `CURRENT_SPRINT.md`.
- Une tâche absente du sprint, la tâche suivante, une idée d'`IDEES.md` ou un jalon futur nécessitent l'accord explicite d'Eric.
- Au début : annoncer identifiant, objectif, dépendances, fichiers prévus et tests.
- Passer la tâche à ◐ dans le sprint et la roadmap du composant dès le premier commit.
- Créer une branche par tâche : `<prefixe>-<numero>-<nom-court>`.
- Commits petits, messages explicites en français.
- Ouvrir une PR vers `main`. Ne jamais pousser de commit direct sur `main`, réécrire l'historique partagé ou fusionner sans demande explicite.

## 3. États et identifiants

☑ validé et fusionné · ◐ en cours ou en revue · ☐ planifiée · — à placer · ⊘ abandonnée (date et raison, non comptée) · [!] bloquée (raison obligatoire).

Préfixes : CORE, LCH, CMP, CLD, BBX, SIM. Les identifiants sont séquentiels, stables, jamais réutilisés. Progression = tâches ☑ / tâches non abandonnées. Une tâche en cours n'est pas une tâche terminée.

## 4. Architecture et contraintes produit

- Monorepo, composants à cycles de vie distincts : Launcher, Companion, Cloud, Blobbox ; Core/Vehicle API et Simulateur sont des capacités transversales.
- Noyau minimal et modulaire. Ne pas ajouter de dépendance lourde sans justification et benchmark.
- La Peugeot 307 SW phase 1 2004 est le premier véhicule de validation, pas une dépendance du Core.
- Android cible : autoradios aftermarket parfois anciens, peu puissants, avec firmware pouvant annoncer une version Android différente de celle réellement exposée.
- Le diagnostic Android doit lire les API/SDK réellement exposés et distinguer valeurs observées, déclarées, inconnues et incohérentes.
- Le Capability Manager doit gérer compatible, compatible dégradé et incompatible.
- Séparer les données métier de la couche matérielle : UI → Vehicle API → Data Hub → DataProvider → matériel.
- Stratégie du premier véhicule : VAN-first pour les informations BSI/carrosserie via passerelle candidate ; OBD-II complémentaire pour les PID standardisés ; architecture ouverte CAN/CAN FD.
- Ne pas confondre prise OBD-II, protocole de diagnostic, réseau CAN et réseau VAN.
- La disponibilité d'un signal doit être mesurée. Ne jamais inventer un PID, brochage, code moteur, ECU, trame ou compatibilité.
- Une observation véhicule conserve valeur typée, unité, validité, qualité, fournisseur, origine, profil, horodatage et TTL. Absence ≠ zéro ; une donnée périmée reste identifiable.
- Plusieurs sources peuvent publier le même signal : conserver les observations et appliquer une priorité documentée par signal et profil.
- Le simulateur est first-class : scénarios, états, événements, profils Android, replay et export/import ; données synthétiques toujours étiquetées.
- Lecture seule côté Blobora : `vehicle.write`, `obd.write`, `can.write` désactivés. Pas de commandes de bus dans le prototype.
- Une passerelle tierce peut émettre sur le bus même si l'API Blobora est lue en HTTP/JSON. Auditer firmware, matériel et installation indépendamment.
- Une extension ne reçoit jamais directement les trames CAN/VAN, l'USB brut, le système de fichiers global ou des API Android arbitraires.
- La 3D est une extension facultative qui consomme des états sémantiques.
- Le Cloud est une application privée intégrée à Blobora Portal ; il ne commande pas directement le véhicule.

## 5. Recherche et réutilisation open source

Avant d'intégrer un projet externe : identifier le dépôt et la version exacte ; lire la licence du code, des dépendances et des ressources ; vérifier maintenance, sécurité, compatibilité et empreinte ; classer la décision REUSE / ADAPT / DEPEND / INSPIRE / REJECT ; documenter dans `docs/OSS_AUDIT.md`. Sans licence claire, ne pas réutiliser le code, le firmware ou les plans.

## 6. Tests et validation

Ordre privilégié : Unit → Integration → Simulator → Emulator/BlueStacks/Tablet → Head Unit → Peugeot.

- Ne pas prétendre avoir testé sur un appareil si seul un émulateur a été utilisé.
- Pour chaque tâche, exécuter les tests réellement disponibles et donner les commandes et résultats.
- Les données du simulateur sont synthétiques et ne prouvent pas la compatibilité d'un véhicule réel.
- Toute intervention sur le véhicule nécessite validation préalable du matériel, de l'alimentation, du brochage et du mode lecture seule. Pas d'expérimentation de commandes sur route.

## 7. Documentation, mini-site et progression

Dans la même PR que la tâche : mettre à jour le README du composant, `CHANGELOG.md`, les tests, la roadmap du composant, `ROADMAP.md`, `CURRENT_SPRINT.md` et les critères archivés dans `ACCEPTANCE_TESTS.md`.

Le mini-site `blobora-automotive-mini-site/` est un livrable documentaire : refléter l'état réel du dépôt. À la validation d'un jalon, mettre à jour sa présentation et son journal, avec date/version et captures réellement produites. Ne jamais fabriquer une capture ni annoncer une fonction non livrée.

## 8. Fin de tâche

La PR doit contenir l'identifiant et l'objectif, les fichiers créés/modifiés, les décisions prises et références, les tests exécutés et résultats réels, les limites et points non testés, ainsi que la documentation et les critères mis à jour.

Attends la validation d'Eric. Ne commence jamais le jalon suivant automatiquement.
