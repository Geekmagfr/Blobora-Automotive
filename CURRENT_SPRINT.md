# CURRENT_SPRINT.md — J1-01 en cours, CLD-04 bloqué par J2

**Ouverture :** 2026-12-11
**État :** CLD-03 est fusionné dans Portal (PR #144) et sa revue visuelle desktop est faite. SIM-03 est fusionné (Automotive PR #48, commit `7e3c1ff`) ; CI PR et post-fusion vertes. J1-01 démarre pour compléter le contrat sémantique et démontrer le parcours simulé vers le Data Hub. CLD-04 reste bloqué par J2.

## Règles du sprint

- 3 à 6 tâches maximum ; chaque tâche a un identifiant, une branche, ses dépendances, les fichiers prévus et des critères « fini quand ».
- Claude travaille en priorité, une tâche à la fois.
- Une tâche absente de ce fichier ne démarre pas sans accord explicite d'Eric. Ne jamais enchaîner automatiquement sur la tâche suivante.
- Au démarrage, passer la tâche à ◐ ici et dans sa roadmap de composant.
- À la fin, les critères doivent refléter les tests réellement exécutés. La tâche passe ☑ dans sa roadmap et dans la roadmap maître uniquement après fusion de la PR ; elle est ensuite retirée de ce fichier et archivée dans `ACCEPTANCE_TESTS.md`.
- Une tâche bloquée porte [!] et la raison précise. Une dépendance normale est notée « Dépend de : … ».
- Ne pas coder une intégration véhicule réelle avant validation du banc, du matériel, du câblage et des règles de sécurité.

---

## État

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts. CLD-01 est fusionné (PR #39) et ses critères sont archivés ; CI PR et CI post-fusion verts. CLD-02 est fusionné dans Portal (PR #139) et Automotive (PR #41), CI verte et parcours vérifié dans Safari sur le Portal local le 11/12/2026. LCH-03 est fusionné (PR #43, commit `653d6d7`) ; CI contract et Android API 28/36 verts. LCH-04 est fusionné (PR #44, commit `fcdbd93`) ; CI contract et Android API 28/36 verts, états véhicule marqués indisponibles sans données simulées. LCH-05 est fusionné (PR #45, commit `ac7678f`) ; ordre local des raccourcis, navigation clavier et CI Android API 28/36 validés. L'API 28 utilise l'écran natif de compatibilité car son WebView n'expose pas les libellés HTML à l'accessibilité. CLD-03 est fusionné dans Portal (PR #144, commit `a845c0f`) ; CI PHP 8.2/8.4 verte et tableau de bord revu dans Safari local le 11/12/2026. Dans Safari, la boîte remplit la zone de contenu tandis que les commandes du navigateur restent visibles ; retour souris et clavier vérifiés. Aucune validation tactile sur téléphone ni validation sur autoradio réel n'est revendiquée.

---

## Tâche active

### J1-01 — Contrat d'événement sémantique et parcours simulé · ◐

- **Dépôt/branche prévue :** Automotive · `j1-01-semantic-events-datahub`
- **Dépend de :** CORE-01 ☑, CORE-03 ☑, SIM-01 ☑, SIM-03 ☑
- **Périmètre :** définir l'enveloppe versionnée `vehicle.observation.updated`, la publier à côté de l'API Vehicle v1, puis vérifier l'ingestion directe des observations synthétiques du simulateur dans le Data Hub. Le champ `events` existant reste compatible ; les événements structurés sont ajoutés sous `semanticEvents`. Aucun transport réseau, authentification ou choix de sérialisation n'est décidé ici.
- **Fichiers prévus :** `contracts/vehicle-api/v1/`, `contracts/README.md`, `docs/VEHICLE_API.md`, `docs/ROADMAP.md`, `docs/simulator/ROADMAP.md`, `simulator/server.py`, `simulator/README.md`, tests de contrat, simulateur et Data Hub, `CURRENT_SPRINT.md`, `ROADMAP.md`, `CHANGELOG.md`.
- **Fini quand :** schéma strict et exemples synthétiques validés ; simulateur publie des enveloppes structurées sans casser `events` ; test prouvant qu'un consommateur Data Hub accepte et résout les observations simulées en conservant la provenance ; suite CI verte ; aucun transport ni échange matériel revendiqué ; PR fusionnée.

---

## Prochaine tâche (bloquée)

### CLD-04 — Simulateur en ligne et télécommande · [!]

- **Dépôt/branche prévue :** Portal · `cld-04-cloud-simulator` (à créer après déblocage)
- **Dépend de :** CLD-03 ☑, SIM-01 ☑, jalon transversal J2 ☐
- **Fichiers prévus :** simulateur et échange de session dans `src/Modules/Cloud/`, vues Mode Autoradio et télécommande, tests d'intégration Portal, documentation et contrats J2.
- **Fini quand :** un second appareil pilote le simulateur hébergé ; les valeurs et leur provenance sont explicitement `SIMULATED` ; l'accès et les échanges respectent les contrats J2 ; aucune donnée de véhicule réel n'est lue ni commandée ; tests Portal et parcours multi-appareils réussis.
- **Blocage :** J2 n'a pas encore défini et validé les contrats de transport, d'authentification, d'intégrité, de reprise et de versionnement. Le transport du simulateur ne doit pas être choisi ni implémenté avant cette sortie de jalon.

Ne pas démarrer l'implémentation CLD-04 avant la levée de ce blocage.

