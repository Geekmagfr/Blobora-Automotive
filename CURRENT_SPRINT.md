# CURRENT_SPRINT.md — J2-04 en cours, CLD-04 bloqué par J2

**Ouverture :** 2026-12-11
**État :** CLD-03 est fusionné dans Portal (PR #144) et sa revue visuelle desktop est faite. SIM-03 est fusionné (Automotive PR #48, commit `7e3c1ff`) ; CI PR et post-fusion vertes. J1-01 est fusionné (Automotive PR #50, commit `a9b6d92`) ; CI PR et post-fusion vertes. J1 est terminé : J1-01 (PR #50) démontre l'échange simulateur → Data Hub en mémoire selon Vehicle API v1 ; J1-02 (PR #52) fixe le vocabulaire partagé d'erreurs. CI PR et post-fusion des deux PR vertes. Le gate J1 est satisfait sans transport réseau ni validation matérielle. J2-01 est fusionné (Automotive PR #54/#55, commits `81c9cc9` et `1b33612`) ; CI PR et post-fusion vertes. J2-02 est fusionné (Automotive PR #57, commit `62e8c83`) ; CI PR et post-fusion vertes. J2-03 est fusionné (Automotive PR #59, commit `4429a86`) ; CI PR et post-fusion vertes. J2-04 démarre pour le package de configuration Cloud → Launcher. CLD-04 reste bloqué jusqu'à la sortie complète de J2.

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

### J2-04 — Package et transfert de configuration Cloud → Launcher · ◐

- **Dépôt/branche prévue :** Automotive · `j2-04-config-package-transfer`
- **Dépend de :** J2-01 ☑, J2-03 ☑, CLD-05, CORE-08 ☑.
- **Périmètre :** comparer transfert HTTPS authentifié et import local fichier ; définir le package de configuration partagé par Cloud et Launcher, son authenticité, son intégrité, sa compatibilité, son import atomique et le retour d'état. Ne pas installer de code ou firmware et ne pas inclure de commandes véhicule.
- **Fichiers prévus :** décision dans `docs/DECISIONS.md`, contrat versionné dans `contracts/vehicle-configuration/`, exemples synthétiques et tests de validation/intégrité, `docs/components/cloud/README.md`, `docs/VEHICLE_API.md` si nécessaire, `docs/ROADMAP.md`, `ROADMAP.md`, `CURRENT_SPRINT.md`, `ACCEPTANCE_TESTS.md`, `CHANGELOG.md`.
- **Fini quand :** transports en ligne et hors ligne motivés ; manifeste et payload versionnés avec compatibilité stricte, signature/confiance vérifiables sans clé secrète dans le dépôt ; limites de taille, expiration, prévention du rejeu et résultat de l'import définis ; test synthétique passe et tampering/version inconnue sont refusés ; CI verte ; aucun package réel, installation firmware ou validation matérielle ; PR fusionnée.

---

## Prochaine tâche (bloquée)

### CLD-04 — Simulateur en ligne et télécommande · [!]

- **Dépôt/branche prévue :** Portal · `cld-04-cloud-simulator` (à créer après déblocage)
- **Dépend de :** CLD-03 ☑, SIM-01 ☑, jalon transversal J2 ☐
- **Fichiers prévus :** simulateur et échange de session dans `src/Modules/Cloud/`, vues Mode Autoradio et télécommande, tests d'intégration Portal, documentation et contrats J2.
- **Fini quand :** un second appareil pilote le simulateur hébergé ; les valeurs et leur provenance sont explicitement `SIMULATED` ; l'accès et les échanges respectent les contrats J2 ; aucune donnée de véhicule réel n'est lue ni commandée ; tests Portal et parcours multi-appareils réussis.
- **Blocage :** J2 n'a pas encore défini et validé les contrats de transport, d'authentification, d'intégrité, de reprise et de versionnement. Le transport du simulateur ne doit pas être choisi ni implémenté avant cette sortie de jalon.

Ne pas démarrer l'implémentation CLD-04 avant la levée de ce blocage.

