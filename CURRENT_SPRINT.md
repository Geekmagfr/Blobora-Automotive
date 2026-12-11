# CURRENT_SPRINT.md — SIM-05 profils Android et diagnostic en cours

**Ouverture :** 2026-12-11
**État :** CLD-04 est terminé dans Portal (PR #147/#148), CI PR et post-fusion vertes. BBX-01 a livré le cadrage documentaire de la passerelle (PR #65/#66) ; son évaluation matérielle plus large est mise en attente pendant SIM-05. Aucun accès véhicule réel n’est impliqué. SIM-03 est fusionné (Automotive PR #48, commit `7e3c1ff`) ; CI PR et post-fusion vertes. J1-01 est fusionné (Automotive PR #50, commit `a9b6d92`) ; CI PR et post-fusion vertes. J1 est terminé : J1-01 (PR #50) démontre l'échange simulateur → Data Hub en mémoire selon Vehicle API v1 ; J1-02 (PR #52) fixe le vocabulaire partagé d'erreurs. CI PR et post-fusion des deux PR vertes. Le gate J1 est satisfait sans transport réseau ni validation matérielle. J2-01 est fusionné (Automotive PR #54/#55, commits `81c9cc9` et `1b33612`) ; CI PR et post-fusion vertes. J2-02 est fusionné (Automotive PR #57, commit `62e8c83`) ; CI PR et post-fusion vertes. J2-03 est fusionné (Automotive PR #59, commit `4429a86`) ; CI PR et post-fusion vertes. J2-04 est fusionné (Automotive PR #61, commit `da3ff88`) avec CI PR/post-fusion vertes ; J2-05 est fusionné (Automotive PR #63, commit `aa812e5`) ; CI PR et post-fusion vertes avec 117 tests, syntaxe et smoke Chrome. Le périmètre de contrats J2 requis par Cloud/Launcher est terminé ; J2-06, transport véhicule local, est différé vers BBX-01/03/04. CLD-04 est terminé dans Portal (PR #147/#148) sur le simulateur synthétique uniquement ; CI PR et post-fusion vertes. Le transport véhicule J2-06 reste différé vers BBX-01/03/04.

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

## Tâches en attente

### BBX-01 — Cadrage matériel et choix de plateforme · ◐ (repris après SIM-05)

- **Dépôt/branche prévue :** Automotive · `bbx-01-hardware-cadrage`
- **État livré :** plan de passerelle OBD-II prioritaire et critères d’approvisionnement, PR #65/#66 fusionnées. Le comparatif Blobbox complet reste à poursuivre après SIM-05 ; aucun achat ni test matériel n'est revendiqué.
- **Fichiers de référence :** `docs/hardware/vehicle-gateway-plan.md`, `docs/components/blobbox/ROADMAP.md`.

---

## Tâche active

### SIM-05 — Profils Android et diagnostic · ◐

- **Dépôt/branche prévue :** Automotive · `sim-05-android-device-profiles`
- **Dépend de :** SIM-01, CORE-06 et contrat Android Diagnostic v1 ☑.
- **Périmètre :** ajouter au simulateur des profils synthétiques d’environnement Android et un diagnostic lisible, à partir du rapport autoradio fourni, sans publier un rapport réel brut ni conserver les identifiants fabricant/modèle/matériel.
- **Fichiers prévus :** `simulator/android_profiles.py`, serveur et interface du simulateur, tests de contrat/API/navigateur, documentation SIMULATOR et roadmap.
- **Fini quand :** les profils cohérent, incohérent et inconnu sont sélectionnables ; le profil dérivé anonymisé affiche SDK/API, version déclarée/rapportée/attendue, ABI, RAM, volume de stockage app, résolution/densité, WebView, OpenGL ES et sondes API ; l’incohérence de version est signalée sans conclure à une falsification ; les valeurs inconnues restent inconnues ; les profils sont marqués SIMULATED ; les tests et la CI passent.
- **Limites :** la simulation ne mesure ni les performances GPU/CPU, ni la stabilité du WebView, ni les fonctionnalités de l’autoradio ; aucun test matériel réel n'est revendiqué.

---