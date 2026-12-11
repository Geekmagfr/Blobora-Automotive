# CURRENT_SPRINT.md — CLD-04 simulateur Cloud en cours

**Ouverture :** 2026-12-11
**État :** CLD-03 est fusionné dans Portal (PR #144) et sa revue visuelle desktop est faite. SIM-03 est fusionné (Automotive PR #48, commit `7e3c1ff`) ; CI PR et post-fusion vertes. J1-01 est fusionné (Automotive PR #50, commit `a9b6d92`) ; CI PR et post-fusion vertes. J1 est terminé : J1-01 (PR #50) démontre l'échange simulateur → Data Hub en mémoire selon Vehicle API v1 ; J1-02 (PR #52) fixe le vocabulaire partagé d'erreurs. CI PR et post-fusion des deux PR vertes. Le gate J1 est satisfait sans transport réseau ni validation matérielle. J2-01 est fusionné (Automotive PR #54/#55, commits `81c9cc9` et `1b33612`) ; CI PR et post-fusion vertes. J2-02 est fusionné (Automotive PR #57, commit `62e8c83`) ; CI PR et post-fusion vertes. J2-03 est fusionné (Automotive PR #59, commit `4429a86`) ; CI PR et post-fusion vertes. J2-04 est fusionné (Automotive PR #61, commit `da3ff88`) avec CI PR/post-fusion vertes ; J2-05 est fusionné (Automotive PR #63, commit `aa812e5`) ; CI PR et post-fusion vertes avec 117 tests, syntaxe et smoke Chrome. Le périmètre de contrats J2 requis par Cloud/Launcher est terminé ; J2-06, transport véhicule local, est différé vers BBX-01/03/04. CLD-04 est débloqué et actif sur le simulateur synthétique uniquement.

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

### CLD-04 — Simulateur en ligne et télécommande · ◐

- **Dépôt/branche prévue :** Portal · `cld-04-cloud-simulator`
- **Dépend de :** CLD-03 ☑, SIM-01 ☑, contrats J2 Cloud/Launcher ☑ (J2-01/02). Le transport véhicule local J2-06 est différé et n'est pas une dépendance.
- **Périmètre :** héberger une session de simulateur et permettre à un second appareil connecté au même compte/Portal de piloter les états synthétiques ; le Mode Autoradio affiche un snapshot versionné. Respecter les contrats d'authentification, permissions, CSRF, révision, idempotence/déduplication, limites, timeouts et réponses privées non cachées.
- **Fichiers prévus :** `src/Modules/Cloud/`, vues Mode Autoradio et télécommande, tests d'intégration Portal, documentation/contrats si un écart est nécessaire.
- **Fini quand :** deux clients distincts partagent une session contrôlée ; les valeurs et leur provenance portent explicitement `SIMULATED` ; tests couvrent permissions, CSRF, commandes dupliquées, conflit de révision, session absente et snapshots ; aucun accès ni commande véhicule ; CI Portal verte et parcours multi-appareils validé.
- **Limites :** aucune donnée réelle, routeur OBD-II, passerelle VAN/CAN ou accès matériel n'est impliqué. Les exigences J2 sont des contrats de départ ; toute divergence constatée devra être documentée et traitée sans élargir le périmètre.

---
