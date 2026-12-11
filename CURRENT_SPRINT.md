# CURRENT_SPRINT.md — LCH-04 en cours

**Ouverture :** 2026-12-11
**État :** CLD-01, CLD-02 et LCH-03 fusionnés ; LCH-04 démarre sur une branche dédiée.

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

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts. CLD-01 est fusionné (PR #39) et ses critères sont archivés ; CI PR et CI post-fusion verts. CLD-02 est fusionné dans Portal (PR #139) et Automotive (PR #41), CI verte et parcours vérifié dans Safari sur le Portal local le 11/12/2026. LCH-03 est fusionné (PR #43, commit `653d6d7`) ; CI contract et Android API 28/36 verts. L'API 28 utilise l'écran natif de compatibilité car son WebView n'expose pas les libellés HTML à l'accessibilité. Aucune validation sur autoradio réel n'est revendiquée.

---

## Tâche active

### LCH-04 — Tableau de bord et widgets essentiels · ◐

- **Branche :** `lch-04-dashboard-essential-widgets`
- **Dépend de :** LCH-03 ☑, CORE-01 ☑
- **Fichiers prévus :** `apps/launcher/ui/`, adaptation minimale dans `apps/launcher/`, README Launcher, roadmap, sprint, changelog et critères d'acceptation.
- **Fini quand :** le tableau de bord organise les widgets essentiels dans l'UI commune et reste lisible sur les formats compact et large ; chaque action a une zone tactile et un libellé accessibles ; les états non disponibles sont explicites, sans valeur véhicule simulée ou inventée ; diagnostic, paramètres et mode local restent accessibles ; CI Android API 28/36 et contrôle contract réussissent.

Les mesures véhicule et leur provenance relèvent de LCH-06 et restent hors périmètre. Aucun accès aux données véhicule ni commande de bus n'est ajouté dans LCH-04.

