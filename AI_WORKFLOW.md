# AI_WORKFLOW.md — Règles communes aux assistants IA

Ce document définit le cadre commun de travail pour Claude (assistant prioritaire), ChatGPT/Codex et Gemini. Les consignes propres à un outil peuvent préciser son usage, mais ne peuvent pas contredire ces règles.

## Sources de vérité

1. `CAHIER_DES_CHARGES.md` : exigences produit et contraintes.
2. `docs/ARCHITECTURE.md`, `docs/DECISIONS.md`, contrats et profils véhicule : décisions techniques.
3. `CURRENT_SPRINT.md` : seules tâches autorisées à démarrer.
4. Roadmap du composant concerné : périmètre, identifiants, dépendances et progression.
5. `docs/ROADMAP.md` et `ROADMAP.md` : jalons transversaux et vue maître.
6. `ACCEPTANCE_TESTS.md` : critères déjà validés.
7. `IDEES.md` : uniquement si le propriétaire demande de consulter ou développer des idées.

En cas de contradiction, ne pas choisir silencieusement : signaler le conflit, expliquer son impact et proposer la correction du document faisant autorité.

## Règles de travail

- Claude est l'agent de développement principal par défaut. Les autres assistants peuvent analyser, relire, proposer ou contribuer sur demande.
- Une tâche à la fois. Ne jamais démarrer une tâche absente de `CURRENT_SPRINT.md` sans accord explicite d'Eric.
- Avant de coder : annoncer l'identifiant et le périmètre, lire les documents nécessaires, inspecter l'existant, lister les fichiers et tests impactés.
- Ne pas effectuer de refactor opportuniste ni élargir le périmètre sans validation.
- Préférer une PR par tâche, une branche par tâche, des commits petits et explicites. Aucun commit direct sur `main`.
- Ne jamais fusionner une PR sans demande explicite d'Eric.
- Ne jamais déclarer une fonction terminée sur la seule base d'une spécification, d'un mockup ou d'une génération de code.
- Distinguer systématiquement : spécifié, implémenté, testé, vérifié sur matériel, validé et fusionné.
- Exécuter les tests disponibles et rapporter leurs résultats exacts. Si un test n'a pas été exécuté, le dire.
- Mettre à jour dans la même PR la documentation, les tests, les roadmaps, les progressions et le changelog pertinents.
- Les tâches bloquées sont marquées [!] avec la raison. Les tâches abandonnées restent visibles avec date et raison.

## États et calcul des progressions

- ☑ validé, critères satisfaits et PR fusionnée.
- ◐ en cours ou en revue.
- ☐ planifiée.
- — à placer.
- ⊘ abandonnée (date et raison, exclue du dénominateur).
- [!] bloquée (raison obligatoire).

La progression est calculée comme suit : nombre de tâches ☑ / nombre de tâches non abandonnées de la roadmap. Une tâche en cours reste dans le dénominateur et n'est pas comptée comme terminée. Ne pas compter les idées comme tâches. Les critères de sortie des jalons transversaux sont validés séparément.

## Principes techniques non négociables

- Core minimal, architecture modulaire, priorité aux équipements Android anciens et peu puissants.
- Peugeot 307 SW phase 1 de 2004 comme premier profil de validation, jamais comme dépendance du Core.
- Séparer Vehicle API, Vehicle Profile, DataProvider et matériel.
- Stratégie de premier véhicule : VAN-first pour les états BSI/carrosserie, OBD-II complémentaire pour les PID standardisés, architecture CAN/CAN FD générique pour les véhicules futurs.
- Ne jamais assimiler OBD-II, CAN et VAN. La prise OBD-II ne donne pas accès à tous les calculateurs ou signaux.
- Conserver provenance, origine, qualité, unité, validité, horodatage et fraîcheur des observations. Une valeur inconnue n'est jamais zéro.
- Le simulateur est un composant officiel et doit permettre de travailler sans véhicule. Toute donnée simulée est explicitement identifiée.
- Lecture seule côté Blobora au départ : `vehicle.write`, `obd.write` et `can.write` désactivés.
- Auditer les émissions éventuelles d'une passerelle tierce : « Blobora lit seulement » ne prouve pas que le matériel amont est passif.
- Les extensions ne reçoivent pas les trames brutes ni un accès arbitraire aux API Android.
- La 3D est une extension facultative.
- Toute dépendance externe significative doit être justifiée et auditée (code, licence, sécurité, maintenance, ressources).

## CI et qualification des changements

Suivre [la stratégie de validation continue](docs/CI-STRATEGY.md). Avant chaque PR, qualifier le changement : documentation, exemples/contrats/configuration, code, ou PR mixte. Une modification rédactionnelle seule ne déclenche pas automatiquement les tests Android, simulateur, build ou matrices de plateformes ; les manifestes, schémas et exemples exécutables restent contrôlés de manière ciblée. Les builds et tests automatisés ne remplacent jamais les validations sur émulateur, autoradio, passerelle ou véhicule réel. Une simulation n'est pas une preuve matérielle. Rapporter séparément les contrôles passés, échoués, ignorés, non applicables et manuels. Les décisions d'architecture, de sécurité et les exigences nécessitent une revue humaine.

## Definition of Done

Une tâche est terminée lorsque son périmètre est respecté, ses critères d'acceptation satisfaits, ses tests réellement exécutés, ses limites documentées, ses contrats et sa sécurité respectés, sa documentation cohérente et sa PR validée puis fusionnée. La validation sur un autoradio ou sur la Peugeot est distincte des tests automatisés et ne peut pas être simulée par une affirmation.
