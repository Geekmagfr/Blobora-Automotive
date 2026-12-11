# CURRENT_SPRINT.md — LCH-10 après SIM-08

**Ouverture :** 2026-12-11
**État :** BBX-01 est livré (Automotive PR #69, commit `9af6db0`, et PR #70, commit `40cf4d2`) ; CI PR et post-fusion vertes. Les prix fournisseurs et fabricants sont des affichages datés, pas des achats ni une preuve de stock local ; aucun benchmark, test matériel ou test véhicule. La sélection du calculateur reste ouverte jusqu’à la définition du besoin caméra/IA, de la puissance et du budget complet. SIM-06 est fusionné (Automotive PR #72, commit `73f1386`), CI PR et post-fusion vertes ; le prochain travail sans matériel est SIM-07. SIM-05 est livré (Automotive PR #67, commit `f45b28b`) ; CI PR et post-fusion vertes. Le profil Android anonymisé est synthétique et ne constitue pas une qualification matérielle. Aucun achat ni test véhicule n’est revendiqué. CLD-04 est terminé dans Portal (PR #147/#148), CI PR et post-fusion vertes. Aucun accès véhicule réel n’est impliqué. SIM-03 est fusionné (Automotive PR #48, commit `7e3c1ff`) ; CI PR et post-fusion vertes. J1-01 est fusionné (Automotive PR #50, commit `a9b6d92`) ; CI PR et post-fusion vertes. J1 est terminé : J1-01 (PR #50) démontre l'échange simulateur → Data Hub en mémoire selon Vehicle API v1 ; J1-02 (PR #52) fixe le vocabulaire partagé d'erreurs. CI PR et post-fusion des deux PR vertes. Le gate J1 est satisfait sans transport réseau ni validation matérielle. J2-01 est fusionné (Automotive PR #54/#55, commits `81c9cc9` et `1b33612`) ; CI PR et post-fusion vertes. J2-02 est fusionné (Automotive PR #57, commit `62e8c83`) ; CI PR et post-fusion vertes. J2-03 est fusionné (Automotive PR #59, commit `4429a86`) ; CI PR et post-fusion vertes. J2-04 est fusionné (Automotive PR #61, commit `da3ff88`) avec CI PR/post-fusion vertes ; J2-05 est fusionné (Automotive PR #63, commit `aa812e5`) ; CI PR et post-fusion vertes avec 117 tests, syntaxe et smoke Chrome. Le périmètre de contrats J2 requis par Cloud/Launcher est terminé ; J2-06, transport véhicule local, est différé vers BBX-03/04. CLD-04 est terminé dans Portal (PR #147/#148) sur le simulateur synthétique uniquement ; CI PR et post-fusion vertes. Le transport véhicule J2-06 reste différé vers BBX-03/04.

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

## Résultat SIM-08

SIM-08 est livré et fusionné côté Portal (PR #147/#148) ; SIM-J3 et la roadmap du Simulateur sont complets. Aucun test Cloud public, téléphone réel, autoradio, adaptateur ou véhicule n'a été effectué.

## Tâche active

### LCH-10 — Préférences de thème clair/sombre · ◐

- **Dépôt/branche prévue :** Automotive · `lch-theme-options`
- **Dépend de :** LCH-03 ☑, LCH-05 ☑
- **Périmètre :** proposer les thèmes clairs et sombres manuels, puis deux critères automatiques : horaires locaux de soleil et phares. Calcul solaire hors ligne ; position approximative facultative, stockée localement. Sans signal de phares, repli sur le calcul solaire.
- **Fichiers prévus :** `apps/launcher/LauncherTheme.kt`, `SettingsActivity.kt`, `HomeActivity.kt`, `AndroidManifest.xml`, `ui/index.html`, `ui/ui.css`, script de build Launcher, documentation et roadmap.
- **Fini quand :** les choix persistent, la page d'accueil adopte la palette sélectionnée, le thème solaire se met à jour aux transitions et les replis sont expliqués ; qualification CI Android API 28/36 verte. Aucune validation autoradio n'est revendiquée.

---

Sur demande explicite, LCH-10 est la tâche active de ce sprint.

---
