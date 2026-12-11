# CURRENT_SPRINT.md — LCH-03 en cours

**Ouverture :** 2026-12-11
**État :** CLD-01 et CLD-02 fusionnés ; LCH-03 démarre sur une branche dédiée.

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

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts. CLD-01 est fusionné (PR #39) et ses critères sont archivés ; CI PR et CI post-fusion verts. CLD-02 est fusionné dans Portal (PR #139) et Automotive (PR #41), CI verte et parcours vérifié dans Safari sur le Portal local le 11/12/2026. Aucune validation sur autoradio réel n'est revendiquée.

---

## Tâche active

### LCH-03 — UI commune et système de widgets · ◐

- **Branche :** `lch-03-ui-commune-widgets`
- **Dépend de :** CLD-02 ☑, CORE-04 ☑
- **Fichiers prévus :** `apps/launcher/` et `apps/launcher/ui/`, APK build script, workflow Android, tests d'interface, README Launcher, roadmap, sprint, changelog, critères d'acceptation.
- **Fini quand :** le Launcher affiche la UI commune embarquée localement ; les outils diagnostic/paramètres restent accessibles par des liens sémantiques ; le parcours tactile diagnostic/paramètres passe sur émulateur ; l'UI n'utilise ni JavaScript, ni pont natif, ni réseau ; CI Android API 28/36 réussie. La navigation clavier reste à confirmer sur émulateur.

Le bundle HTML/CSS local est la source de rendu commune à reprendre dans Portal pour CLD-03. Les interactions natives restent une mince couche d'adaptation par liens `blobora://`; les données véhicule et commandes de bus sont hors périmètre.

