# CURRENT_SPRINT.md — SIM-03, puis CLD-04 bloqué par J2

**Ouverture :** 2026-12-11
**État :** CLD-03 est fusionné dans Portal (PR #144) et sa revue visuelle desktop est faite. SIM-03 est en clôture de suivi, son implémentation étant déjà fusionnée dans le simulateur. CLD-04 reste bloqué par le jalon transversal J2.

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

### SIM-03 — Compatibilité Vehicle API · ◐

- **Dépôt/branche prévue :** Automotive · `sim-03-vehicle-api-compat`
- **Dépend de :** CORE-01 ☑, CORE-02 ☑
- **Périmètre :** vérifier et documenter la conformité des observations et événements du simulateur au schéma Vehicle API v1. Le code est déjà fusionné avec SIM-01 ; cette tâche clôture le suivi et n'ajoute pas de nouveau schéma événementiel ni de transport.
- **Fichiers prévus :** `docs/simulator/ROADMAP.md`, `CURRENT_SPRINT.md`, `CHANGELOG.md`, `ACCEPTANCE_TESTS.md`.
- **Fini quand :** les tests CI valident observations et événements contre le schéma versionné et vérifient leur origine synthétique ; limites et référence CI sont archivées ; PR fusionnée.

---

## Tâche suivante (bloquée)

### CLD-04 — Simulateur en ligne et télécommande · [!]

- **Dépôt/branche prévue :** Portal · `cld-04-cloud-simulator` (à créer après déblocage)
- **Dépend de :** CLD-03 ☑, SIM-01 ☑, jalon transversal J2 ☐
- **Fichiers prévus :** simulateur et échange de session dans `src/Modules/Cloud/`, vues Mode Autoradio et télécommande, tests d'intégration Portal, documentation et contrats J2.
- **Fini quand :** un second appareil pilote le simulateur hébergé ; les valeurs et leur provenance sont explicitement `SIMULATED` ; l'accès et les échanges respectent les contrats J2 ; aucune donnée de véhicule réel n'est lue ni commandée ; tests Portal et parcours multi-appareils réussis.
- **Blocage :** J2 n'a pas encore défini et validé les contrats de transport, d'authentification, d'intégrité, de reprise et de versionnement. Le transport du simulateur ne doit pas être choisi ni implémenté avant cette sortie de jalon.

Ne pas démarrer l'implémentation CLD-04 avant la levée de ce blocage.

