# CURRENT_SPRINT.md — LCH-05 en cours

**Ouverture :** 2026-12-11
**État :** CLD-01, CLD-02, LCH-03 et LCH-04 fusionnés ; LCH-05 démarre sur une branche dédiée.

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

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts. CLD-01 est fusionné (PR #39) et ses critères sont archivés ; CI PR et CI post-fusion verts. CLD-02 est fusionné dans Portal (PR #139) et Automotive (PR #41), CI verte et parcours vérifié dans Safari sur le Portal local le 11/12/2026. LCH-03 est fusionné (PR #43, commit `653d6d7`) ; CI contract et Android API 28/36 verts. LCH-04 est fusionné (PR #44, commit `fcdbd93`) ; CI contract et Android API 28/36 verts, états véhicule marqués indisponibles sans données simulées. L'API 28 utilise l'écran natif de compatibilité car son WebView n'expose pas les libellés HTML à l'accessibilité. Aucune validation sur autoradio réel n'est revendiquée.

---

## Tâche active

### LCH-05 — Navigation et raccourcis applications · ◐

- **Branche :** `lch-05-navigation-app-shortcuts`
- **Dépend de :** LCH-02 ☑, LCH-04 ☑
- **Fichiers prévus :** `apps/launcher/` et `apps/launcher/ui/`, README Launcher, roadmap, sprint, changelog et critères d'acceptation.
- **Fini quand :** l’ordre des raccourcis intégrés au Launcher peut être modifié et conservé localement ; chaque destination garde un libellé et une icône cohérents ; le retour Android ramène à l’écran précédent ; seules les destinations explicitement prises en charge sont lancées ; CI Android API 28/36 et contrôle contract réussissent.

Le premier catalogue est limité aux destinations Blobora déjà intégrées (Diagnostic, Paramètres du Launcher, Paramètres Android). La découverte et l'exécution d'applications tierces, ainsi que tout accès aux données véhicule, restent hors périmètre.

