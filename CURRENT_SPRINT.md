# CURRENT_SPRINT.md — Sprint actif

**Ouverture :** 2026-12-07  
**Objectif :** poser le premier contrat Vehicle API exécutable, puis démarrer le simulateur et le diagnostic Android sur une base commune, sans engager prématurément l'intégration sur la Peugeot.

## Règles du sprint

- 3 à 6 tâches maximum ; chaque tâche a un identifiant, une branche, ses dépendances, les fichiers prévus et des critères « fini quand ».
- Claude travaille en priorité, une tâche à la fois.
- Une tâche absente de ce fichier ne démarre pas sans accord explicite d'Eric. Ne jamais enchaîner automatiquement sur la tâche suivante.
- Au démarrage, passer la tâche à ◐ ici et dans sa roadmap de composant.
- À la fin, les critères doivent refléter les tests réellement exécutés. La tâche passe ☑ dans sa roadmap et dans la roadmap maître uniquement après fusion de la PR ; elle est ensuite retirée de ce fichier et archivée dans `ACCEPTANCE_TESTS.md`.
- Une tâche bloquée porte [!] et la raison précise. Une dépendance normale est notée « Dépend de : … ».
- Ne pas coder une intégration véhicule réelle avant validation du banc, du matériel, du câblage et des règles de sécurité.

---

## CORE-09 — Diagnostic terrain enrichi et configuration privée · ◐

**Branche :** `core-09-diagnostic-partage`  
**Dépend de :** CORE-06 ☑. Activé à la demande d'Eric le 10/12/2026 ; prototype autonome, pas le Launcher final.

**Fichiers prévus**
- APK de diagnostic, configuration privée, partage par URI, qualification Android.
- Documentation ID-15, ID-16, roadmaps et exemple fictif.

**Fini quand**
- [x] Import local volontaire d'un fichier JSON v1 borné et validé, seul le destinataire est utilisé ; adresse visible et effaçable.
- [x] Export JSON, capture PNG de l'écran applicatif visible, partage et préremplissage d'un e-mail avec pièce jointe et confirmation ; aucune émission automatique ni permission réseau.
- [x] Données personnelles séparées du rapport et packs communautaires, diagnostic permanent Launcher et adaptation progressive documentés.
- [ ] Compilation, tests natifs et démarrage sur émulateur ; APK signé de qualification remis. Test interactif sur autoradio restant.

## CORE-11 — Correctif diagnostic Android moderne · ◐

**Branche :** `core-11-diagnostic-android-moderne`  
**Dépend de :** CORE-09 (#26 fusionnée). Priorité corrective demandée par Eric le 10/12/2026 après alerte Play Protect ; CORE-10 (#27) reste en revue séparée.

**Fichiers prévus**
- Manifeste du probe, activité, workflow Android, documentation de compatibilité et roadmaps.

**Fini quand**
- [x] Cible API 36, minimum technique inchangé ; gestion des marges système et visibilité des clients mail limitée.
- [ ] Qualification CI sur API 28 et 36 ; APK de test livré, validation interactive sur appareils restant distincte.
- [x] Exigence de compatibilité moderne et exploitation Blobbox documentée, sans figer le minSdk produit.

## LCH-01 — Écran de diagnostic Android · ☐

**Branche :** `lch-01-ecran-diagnostic-android`  
**Dépend de :** CORE-06 ☑.

**Fichiers prévus**
- `apps/launcher/` : écran de consultation du rapport de diagnostic.
- `docs/ANDROID_COMPATIBILITY.md`
- Tests d'interface ou tests de présentation adaptés à la pile retenue.

**Fini quand**
- [ ] L'écran présente les informations du rapport sans confondre valeurs déclarées, observées et inconnues.
- [ ] Les informations sont regroupées de façon lisible et adaptées à l'écran embarqué.
- [ ] Les capacités non disponibles sont présentées explicitement sans valeur inventée.
- [ ] L'utilisateur peut exporter le rapport JSON produit par le service Core.
- [ ] Les tests disponibles sont exécutés et leurs résultats consignés.
- [ ] L'écran est vérifié sur émulateur/BlueStacks ou appareil ; le niveau de validation est indiqué.

---

## Ensuite — hors sprint

- Les autres tâches des roadmaps composants restent planifiées ou à placer.
- Aucun travail sur le véhicule réel, la lecture VAN/OBD ou une commande de bus n'est autorisé par ce sprint.

