# CURRENT_SPRINT.md — clôture CMP-02

**Ouverture :** 2026-12-12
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

Le lot initial Core est terminé (CORE-01 à CORE-11). LCH-02 est fusionné (PR #37) et ses critères sont archivés ; CI Android API 28/36 et CI post-fusion verts. CLD-01 est fusionné (PR #39) et ses critères sont archivés ; CI PR et CI post-fusion verts. CLD-02 est fusionné dans Portal (PR #139) et Automotive (PR #41), CI verte et parcours vérifié dans Safari sur le Portal local le 11/12/2026. LCH-03 est fusionné (PR #43, commit `653d6d7`) ; CI contract et Android API 28/36 verts. LCH-04 est fusionné (PR #44, commit `fcdbd93`) ; CI contract et Android API 28/36 verts, états véhicule marqués indisponibles sans données simulées. LCH-05 est fusionné (PR #45, commit `ac7678f`) ; ordre local des raccourcis, navigation clavier et CI Android API 28/36 validés. LCH-10 est fusionné (PR #76, commit `990862e`), CI PR Android API 28/36 et contract vertes, contrôle post-fusion contract vert ; aucun test sur autoradio. LCH-11 est fusionné (PR #78, commit `53ae667`), CI PR validate-contract et Android API 28/36 vertes sur le commit `997d66b`, contrôle post-fusion validate-contract vert ; prototype relu visuellement en navigateur en 16:9 et 800×480. Aucun appareil Android, autoradio ou véhicule réel n'a été testé. L'API 28 utilise l'écran natif de compatibilité car son WebView n'expose pas les libellés HTML à l'accessibilité. CLD-03 est fusionné dans Portal (PR #144, commit `a845c0f`) ; CI PHP 8.2/8.4 verte et tableau de bord revu dans Safari local le 11/12/2026. Dans Safari, la boîte remplit la zone de contenu tandis que les commandes du navigateur restent visibles ; retour souris et clavier vérifiés. Aucune validation tactile sur téléphone ni validation sur autoradio réel n'est revendiquée.

---

## Résultat SIM-08

SIM-08 est livré et fusionné côté Portal (PR #147/#148) ; SIM-J3 et la roadmap du Simulateur sont complets. Aucun test Cloud public, téléphone réel, autoradio, adaptateur ou véhicule n'a été effectué.

## Résultat LCH-10

LCH-10 est fusionné dans Automotive par la [PR #76](https://github.com/Geekmagfr/Blobora-Automotive/pull/76), commit de fusion 990862e34717def2c4eaf3c0a27d4116e93258b7. La CI de PR a validé validate-contract et Android API 28/36 sur la tête 053a0d4. Le contrôle validate-contract post-fusion est vert. Les choix clair/sombre et le calcul solaire hors ligne sont disponibles ; le mode phares reste en repli solaire tant qu’aucune source véhicule ne fournit vehicle.lights.lowBeam. Aucun autoradio ni véhicule réel n’a été testé.


## Résultat LCH-11

LCH-11 est fusionné par la [PR #78](https://github.com/Geekmagfr/Blobora-Automotive/pull/78), commit `53ae6678f1a68c3737cfbb3600f6adebd18df0bc`. La maquette navigateur locale explore trois dispositions, les volets, les lignes de bibliothèque, l’échelle, l’effet verre, la barre système simulée et les palettes claire/sombre. La revue Safari couvre le grand format et le viewport exact 800×480. Les applications et le véhicule sont des illustrations ; aucune intégration Android, découverte/lancement d’applications réelles ou validation matérielle n’est revendiquée.

## Résultat LCH-12

LCH-12 est livré et fusionné. L’implémentation est dans la [PR #80](https://github.com/Geekmagfr/Blobora-Automotive/pull/80), commit `70c970772cc1d6b3c772fa8473684b14024c44db` ; la qualification d’accessibilité et l’extension CI sont dans la [PR #81](https://github.com/Geekmagfr/Blobora-Automotive/pull/81), commit `10656ca2fc05dd8a74db22baaea2c02c95c0920d`.

- Les dispositions « véhicule au centre », « applications prioritaires » et « compacte » ainsi que le choix de 2 à 5 lignes sont intégrés au Launcher Android.
- La bibliothèque découvre les applications exposant une activité `MAIN`/`LAUNCHER` et peut en lancer une ; aucun inventaire global ni pont JavaScript n’est utilisé.
- Le panneau Bibliothèque CSS s’ouvre et se ferme sur API 36 ; API 28 conserve une liste native accessible. Le panneau Véhicule est présent, mais son ouverture/fermeture n’a pas été vérifiée séparément par la CI.
- CI PR #80 : [contrat véhicule](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48893657743) et [Android API 28/36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48893657750) vertes. CI PR #81 : [contrat véhicule](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48900062819) et [Android API 28/36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48900062851) vertes. Le [contrôle contrat post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48901429493) est vert ; aucun run Android post-fusion distinct n’est revendiqué.
- Aucun appareil Android physique, autoradio ou véhicule n’a été testé. La validation matérielle reste à planifier.

## Résultat LCH-08

LCH-08 est livré par la [PR #83](https://github.com/Geekmagfr/Blobora-Automotive/pull/83), tête `d08367b69b56ff70a2bd5cee339957d72b942f87`.

- Le moteur Kotlin pur et le simulateur Python partagent les mêmes vecteurs synthétiques. Les entrées invalides, périmées, incohérentes, d’origine inconnue ou non admissibles ne produisent pas de conseil ; la stabilité temporelle et l’hystérésis sont vérifiées.
- Le widget est désactivé par défaut, activable localement, consultatif et indisponible faute de source véhicule qualifiée. Le Launcher ne lit ni n’écrit aucun signal du véhicule pour cette fonction.
- Le contrôle de contrat PR #83 (run [#193](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48918463313)) et la qualification Android Emulator API 28/36 (run [#57](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48918463289)) sont verts.
- Aucun téléphone physique, autoradio, véhicule ou matériel OBD n’a été testé ; aucune calibration ni validation routière n’est revendiquée.

## Résultat CMP-01

CMP-01 est fusionné par la [PR #84](https://github.com/Geekmagfr/Blobora-Automotive/pull/84), commit `cd9b50cf8fa7f7342c1541f560ec23551acd0ca7`.

- La coquille web Companion comporte Accueil, Véhicule, Réglages, états vides et route inconnue ; la navigation est responsive et accessible au clavier.
- `node --check`, parseur HTML Python, `git diff --check` et vérification de l’absence de client réseau/ressource distante passent.
- Safari a vérifié les vues desktop et fenêtre étroite, le routage d’erreur et le lien « Aller au contenu ». Aucune validation sur téléphone physique.
- CI PR [#197](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48954203162) et post-fusion [#198](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48954379321) vertes. La CI Android ne couvre pas `apps/companion/`.
- Aucune PWA, API, donnée véhicule, connexion Cloud, autoradio ou validation matérielle n’est livrée.

## Résultat CMP-02

CMP-02 est fusionné par la [PR #86](https://github.com/Geekmagfr/Blobora-Automotive/pull/86), commit `7aba92965d57690c97cafc8c9b36bd979d959b2d`.

- Le manifeste, les icônes Android/iOS et le mode autonome sont présents ; le Companion reste utilisable dans le navigateur.
- L’invitation d’installation permet « Installer » ou « Rappeler plus tard » ; le report expire après sept jours et un refus durable supprime les relances automatiques. L’aide reste accessible dans Réglages.
- Le service worker met en cache la coquille et ses ressources statiques seulement ; aucune réponse API ou donnée véhicule n’est conservée. Le shell fonctionne hors ligne après son premier chargement.
- La CI PR [#201](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48957023554) et post-fusion [#202](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48957139598) sont vertes, dont les smoke tests Chrome simulateur et Companion PWA.
- La revue Safari desktop a contrôlé l’invitation, le report, l’aide et le repli sans invite native. Aucun appareil iOS/Android physique n’a été testé ; cette PWA n’est pas une intégration Cloud/véhicule.

## Prochaine tâche envisagée

CMP-03 — Identité, appairage et autorisations dépend de CLD-01, CORE-04 et du contrat Cloud–Companion J2-01. Le contrat définit la session Portal same-origin, mais précise que l’API ressource authentifiée Portal n’est pas encore disponible. Le périmètre de la prochaine intervention (coordination d’une intégration Automotive + Portal ou prototype/contrat limité à Automotive) doit être confirmé avant de l’ajouter comme tâche active.

---

## LCH-13 — Référence Launcher unique et UI alignée · ◐
Branche `lch-13-canonical-launcher-interface` · tâche explicitement autorisée le 12/12/2026.

**Fichiers prévus** : `apps/launcher/prototype/index.html`, adaptation `apps/launcher/ui/`, archive `apps/launcher/themes/green/`, `docs/components/launcher/UI_SOURCE_OF_TRUTH.md`, `docs/components/launcher/ROADMAP.md`, `docs/components/launcher/FEATURE_CHECKLIST.md`, `apps/launcher/README.md`, `CURRENT_SPRINT.md`. La copie Portal et son suivi sont livrés dans la PR CLD-13 liée.

**Fini quand**
- [ ] `prototype/index.html` reste l’unique référence visuelle ; Portal en distribue une copie exacte et `ui/index.html` garde l’adaptation Android sans script de même composition. Automotive et Mode Autoradio restent visuellement alignés. *Remplacé le 14/12/2026 par l’ADR-0018 : la référence est la copie Portal ; l’alignement visuel reste exigé.*
- [ ] L’APK injecte les applis et réglages Android dans les marqueurs, garde les actions natives et le fallback accessibilité API 28.
- [ ] Le WebView reste script-free, hors ligne, sans pont natif, conformément au contrôle de build Android.
- [ ] Le simulateur Portal met à jour le même écran par snapshots synthétiques same-origin v1.
- [ ] En maquette web, la barre système, l’horloge latérale et le widget principal affichent l’heure locale du serveur via `/api/clock` et se resynchronisent au changement de minute et au retour dans l’onglet.
- [ ] Le thème vert HTML/CSS et l’ancienne vue Portal sont archivés et documentés.
- [ ] Roadmap, sprint, checklist et provenance inter-dépôts concordent ; CI Android API 28/36, Portal et revue navigateur réussissent. Aucune validation matérielle n’est revendiquée.

## LCH-16 — Widget d’animations Pioneer OEL (ID-17) · ◐

**Demande :** Eric, 13/12/2026. **Branche :** `feature/id17-pioneer-oel`, empilée sur `lch-13-canonical-launcher-interface`.
**Dépend de :** LCH-03, LCH-04, LCH-12 ; l’alignement visuel LCH-13 est la base de cette branche. LCH-14/15 sont réservées dans le cadrage d’entretien en revue.
**Périmètre :** une grille Android avec widget rectangulaire de ratio 4:1, qui affiche seulement l’animation et lit en boucle les 83 clips embarqués hors ligne. Sur web et Android, le clip courant boucle sans changer seul ; un tap/clic bref passe au suivant, le survol souris ou le double tap tactile révèle le sélecteur. Celui-ci permet de choisir une catégorie, rechercher et lancer un clip ; l’avance manuelle reste dans la catégorie choisie. Les fichiers source varient de dimensions et de nombre d’images ; ceux-ci sont lus du BMP, sans supposer 256×64. Un clip est décodé à la fois et le ratio est préservé.
**Frontières :** aucune façade Pioneer, horloge, contrôle média/système, télémétrie, permission réseau/véhicule ou pont JavaScript/natif. Le sélecteur et le passage manuel au clip suivant sont disponibles dans la maquette web et l’interface Android native.
**Fichiers :** `apps/launcher/OelLkdDecoder.kt`, `PioneerOelWidgetView.kt`, `HomeActivity.kt`, `ui/index.html`, `oel-clips/`, `apps/launcher/prototype/index.html`, `pioneer-oel.js`, `pioneer-oel.css`, `pioneer-oel-clips.json`, `apps/core/android-diagnostic/probe/build.sh`, `tests/kotlin/OelLkdDecoderQualification.kt`, `tests/run_oel_decoder_kotlin.sh`, `.github/workflows/android-diagnostic.yml`, IDEES, documentation et roadmaps.

**Fini quand**

- [ ] Les 83 clips source sont présents dans l’APK de qualification et se décodent ; le décodeur rejette les conteneurs invalides et borne les tailles.
- [ ] Le Launcher Android affiche un widget noir 4:1 qui boucle sur l’animation courante ; le tap/clic bref charge le clip suivant, le survol souris ou double tap tactile révèle le bouton, et le sélecteur natif permet catégorie, recherche et choix direct, sans charger plusieurs clips en mémoire.
- [ ] La grille reste utilisable sur API 28 et 36 ; aucun script, réseau, stockage, média système ou signal véhicule n’est ajouté.
- [ ] CI vérifie les 83 ressources, le décodeur, le build et l’affichage du widget sur API 28/36 ; limites matérielles consignées, aucun test autoradio revendiqué.
- [ ] La maquette web et Android permettent de filtrer par catégorie, rechercher et choisir parmi les 83 clips ; le clip choisi boucle et un tap/clic bref passe au suivant dans cette catégorie.
- [ ] La provenance de Carozerra est maintenue. Le statut de licence des clips est noté **non déterminé** dans `apps/launcher/oel-clips/README.md`.

## LCH-17 — Widget vu-mètre stéréo à aiguilles · ◐

**Demande :** Eric, 13/12/2026 (référence visuelle : annuaire Audio Macross, collection « Aiguilles »). **Branche :** `lch-17-vumetre-stereo`, depuis `main` (LCH-16 fusionné).
**Choix d’Eric (13/12/2026) :** style rétro ambré ; format 4:1 comme le widget OEL ; vraie stéréo sur Android 10+, repli mono signalé ailleurs.
**Dépend de :** LCH-03, LCH-12, LCH-16.
**Périmètre :** un widget natif 4:1 placé à côté du widget OEL ; deux cadrans G/D −20…+3 VU, 0 VU = −12 dBFS, balistique VU, lampe PEAK, ligne d’état. Source : AudioPlaybackCapture (API 29+, accord de capture à chaque démarrage, service au premier plan `mediaProjection`), sinon Visualizer session 0 (mono). Toucher le widget active la mesure ou arrête la stéréo.
**Frontières :** aucun enregistrement, stockage ni envoi audio ; seuls des niveaux RMS/crête sont calculés en mémoire. Aucun micro utilisé, aucun signal véhicule, aucun pont JavaScript. Pas de réemploi du code ni des images PeppyMeter (GPL-3.0) : dessin original.
**Fichiers :** `apps/launcher/prototype/stereo-vu-meter.js`, `stereo-vu-meter.css`, `index.html`, `README.md`, `apps/launcher/VuMeterModel.kt`, `VuMeterCapture.kt`, `StereoVuMeterView.kt`, `HomeActivity.kt`, `AndroidManifest.xml`, `apps/core/android-diagnostic/probe/build.sh`, `tests/kotlin/VuMeterQualification.kt`, `tests/run_vu_meter_kotlin.sh`, `tests/android-diagnostic-qualification.sh`, `.github/workflows/android-diagnostic.yml`, `docs/DECISIONS.md` (ADR-0017), `docs/OSS_AUDIT.md`, README, checklist, roadmaps, CHANGELOG.

**Fini quand**

- [ ] Le modèle Kotlin pur est qualifié sur JVM : échelle (0 VU à 70,8 %, +3 VU en butée), balistique (99 % d’un échelon en 250–350 ms, dépassement 0,5–2 %), lampe PEAK, analyse PCM stéréo G/D indépendante, fraîcheur des échantillons.
- [ ] Le Launcher Android affiche le vu-mètre 4:1 à côté du widget OEL sur API 28 et 36 ; sans autorisation audio il est « inactif », aiguilles au repos, sans valeur inventée.
- [ ] L’APK se construit avec les nouvelles permissions et le service `mediaProjection` ; la CI Android API 28/36 vérifie la présence, l’état inactif et le ratio du widget.
- [ ] Revue manuelle sur un appareil Android 10+ : accord de capture, aiguilles G/D distinctes, arrêt par toucher et par la notification ; puis repli mono. Non réalisable en CI ; à faire par Eric.
- [ ] La maquette web (`apps/launcher/prototype/`) propose le même widget et le même comportement (INACTIF → STÉRÉO → MONO), animé par les vrais niveaux G/D du lecteur audio du dock.
- [ ] Documentation, ADR, audit open source, checklist et roadmaps à jour ; aucun test autoradio revendiqué.

## LCH-23 — Widget Voiture dans la maquette locale du Launcher · ◐

**Demande :** Eric, 14/12/2026 (« assure-toi que la vraie version Android du Launcher reproduise le fonctionnement ») ; périmètre arbitré le 14/12/2026 : maquette d’abord, packs de vues WebP ; report depuis la référence Portal conformément à ADR-0018. **Branche :** `lch-23-widget-voiture`, depuis `main`.
**Dépend de :** LCH-13, LCH-21 ; reprend CLD-21 et CLD-22 de Portal.
**Périmètre :** widget Voiture dans `apps/launcher/prototype/` : import local du pack, rotation, figeage, mode déplacement, ouvrants prioritaires, orientation selon la vitesse synthétique, vue de conduite côte à côte avec compteur de vitesse, cadrage sans troncature.
**Frontières :** maquette web uniquement ; aucun changement Android natif, aucune donnée véhicule réelle, aucun accès réseau ; le portage dans l’écran Android sera une tâche distincte.
**Fichiers :** `apps/launcher/prototype/index.html`, `vehicle-model.js`, `vehicle-model.css`, `README.md` ; `tests/browser/launcher-car-widget.mjs`, `.github/workflows/vehicle-contract.yml` ; checklist, roadmaps, CHANGELOG.

**Fini quand**

- [x] Le volet Véhicule importe un pack de vues WebP, le conserve dans IndexedDB et le recharge au démarrage ; « Voiture » apparaît dans la catégorie Identité du sélecteur. *Vérifié en navigateur avec un pack réel (Peugeot 307, non versionné) le 14/12/2026.*
- [x] Orientation CLD-21 et vue de conduite côte à côte CLD-22 identiques à Portal (`vehicle-model.js` identique). *Test `tests/browser/launcher-car-widget.mjs` vert localement (Microsoft Edge, moteur Chromium) ; détecte une règle de largeur cassée.*
- [x] Aucune vue tronquée dans les six dispositions en 800×480 et 1280×720 (26 emplacements mesurés) ; seule l’antenne peut l’être.
- [x] Glissement = rotation, clic = figer, double-clic = mode déplacement, vérifiés à la souris ; toucher réel non testé.
- [x] CI `validate-contract` verte avec le nouveau test Chrome (« Launcher car widget smoke test: OK », PR #100) ; qualification Android API 28/36 verte.
- [x] Documentation, checklist et roadmaps à jour ; aucun test autoradio revendiqué.

## LCH-25 — Lecture des données de l’autoradio · ◐

**Demande :** Eric, 15/12/2026 ; extension VAN explicitement demandée le 16/12/2026. **Branche :** `lch-25-donnees-autoradio-van`, depuis `main`. **Dépend de :** LCH-24. LCH-26 et LCH-27 suivent dans des PR séparées, demandées dans le même message.

**Fichiers :** `apps/launcher/headunit/`, `HomeActivity.kt`, `LauncherApplication.kt`, `SettingsActivity.kt`, `AndroidManifest.xml`, `ui/index.html`, `probe/build.sh`, tests, workflow Android, ADR-0019 et documentation.

**Extension VAN :** catalogue des 35 IDEN et parseurs actifs de VanLiveConnect conservé avec attribution MIT ; décodeurs purs Kotlin pour `0x8A4`, `0x564`, `0x664`, `0x4FC`, `0x464`, `0x4DC` et `0x824` conservés. Les événements JSON `display/data` acceptent aussi les champs véhicule, afficheur, équipements, radio/CD, compteur et COM2000 de `0xE24`, `0x9C4`, `0x8C4`, `0x524`, `0x554`, `0x984`, `0x4D4`, `0x5E4`, `0x4EC`, `0x8EC`, `0x8D4`, `0x744`, `0x8FC` et `0x450` ; radio/CD ne sont pas convertis en signaux véhicule. Le VIN est masqué dans « Mon véhicule ». `0x9C4` expose suivant, précédent, source, volume ± et molette en événements locaux d’appui/relâchement. Navigation exclue. Aucun transport USB/réseau n’est raccordé et aucune compatibilité 307 n’est revendiquée.

**Fini quand**

- [ ] Les décodeurs refusent toute trame, valeur ou forme inconnue et sont vérifiés sur JVM par des données synthétiques.
- [ ] Les payloads VanLiveConnect `0x8A4`, `0x564`, `0x664`, `0x4FC`, `0x464`, `0x4DC` et `0x824` décodent les signaux documentés, dont les états de climatisation. Longueurs insuffisantes, identifiants inconnus et marqueurs invalides ne produisent aucune valeur.
- [ ] Une valeur périmée, une source perdue ou l’absence de source redonnent « inconnu », jamais zéro ni « fermé ».
- [ ] Une diffusion reçue s’affiche sur l’accueil et dans « Mon véhicule », avec sa source, sur API 28 et 36.
- [ ] Aucune commande n’est envoyée au poste, au boîtier ou au véhicule ; la lecture peut être coupée.
- [ ] CI verte ; limites matérielles consignées, aucun essai sur autoradio revendiqué.

## LCH-26 — Apprendre les portes et retrouver l’ordinateur de bord · ◐

**Demande :** Eric, 15/12/2026. **Branche :** `lch-26-apprentissage-portes`, empilée sur LCH-25. **Dépend de :** LCH-25 ; écrans présentés dans la maquette de référence par CLD-28.

**Fichiers :** `GuidedLearning.kt`, `ValueFinder.kt`, `VehicleProfile.kt`, `LearningActivities.kt`, `HeadUnitMonitor.kt`, `VehicleActivity.kt`, manifeste, tests, documentation.

**Fini quand**

- [ ] Un élément n’est appris que si sa valeur change à l’ouverture, revient à la fermeture et le distingue des autres ; sinon il est annoncé « non reconnu ».
- [ ] Une valeur du tableau de bord n’est affichée qu’après confirmation par un second relevé différent (ou un kilométrage exact).
- [ ] Le parcours complet depuis le menu, l’enregistrement et la relecture après redémarrage passent sur API 28 et 36.
- [ ] L’apprentissage refuse de démarrer si la voiture roule ; rien n’est enregistré sans validation de l’utilisateur.
- [ ] CI verte ; aucun essai dans une voiture revendiqué.

## LCH-27 — Apprendre l’ordinateur de bord depuis l’application véhicule · ◐

**Demande :** Eric, 15/12/2026. **Branche :** `lch-27-ordinateur-de-bord-application`, empilée sur LCH-26. **Dépend de :** LCH-26.

**Fichiers :** `ScreenReader.kt`, `VehicleAppProfile.kt`, `VehicleAppService.kt`, `VehicleAppActivity.kt`, `res/xml/vehicle_app_service.xml`, `res/values/strings.xml`, manifeste, tests, documentation.

**Fini quand**

- [ ] Le service reste éteint tant que l’utilisateur ne l’active pas ; seules l’application choisie et la fenêtre des portes TopWay sont lues, aucun texte lu n’entre dans le journal.
- [ ] Chaque valeur est confirmée par l’utilisateur ; à la relecture, une valeur introuvable n’est jamais remplacée par une autre.
- [ ] La relecture ne démarre que si le Launcher est affiché, jamais en marche arrière, et s’arrête au toucher.
- [ ] La capture d’une page revient dans le Launcher sur API 28 et 36.
- [ ] CI verte ; aucun essai sur un autoradio revendiqué.


## LCH-28 — Harmonisation du diagnostic Android · ◐

**Demande :** Eric le 15/12/2026. **Branche :** `lch-28-diagnostic-design`, depuis main.

**Fichiers** : DiagnosticActivity, HomeActivity, SettingsActivity, qualification Android, documentation Launcher.

**Fini quand**
- [ ] Diagnostic natif avec palette claire/sombre du Launcher, surfaces de même forme, boutons et champs tactile/clavier accessibles, sans nouveau WebView.
- [ ] Collecte, export, partage, configuration privée et navigation inchangés ; aucune nouvelle permission.
- [ ] CI API 28/36 verte et captures sombre/claire disponibles ; validation sur autoradio réel distincte.
- [ ] La simulation web suivante reprend ces surfaces et n’invente aucune mesure.

## LCH-29 — Cadrage des thèmes et widgets universels · ◐

**Autorisation explicite Eric :** 15/12/2026. **Branche :** `docs-lch-29-moteur-themes`. Cadrage seul dans Automotive ; CLD-31 constitue une tâche Portal distincte, autorisée après le cadrage. Le sprint comporte déjà des tâches en revue : ne pas les retirer ni ouvrir d'autres tâches d'implémentation Android.

**Fichiers :** cahier des charges §12, ADR-0020, OSS_AUDIT, documentation Launcher, source d'inspiration et roadmaps.

**Fini quand**
- [x] Rôles d'Origin et Horizon, contrat de widgets, contraintes Android, catalogue futur et critères web documentés ; analyse de l'existant et licence OpenLauncher non déclarée.
- [ ] Relecture et fusion de la PR documentaire ; CLD-31 à valider visuellement séparément.

## LCH-34 — Historique des pleins et coûts dans le Launcher virtuel · ◐

**Demande :** Eric, 16/12/2026. **Branche :** `lch-34-fuel-history`, créée depuis `main`.
**Dépend de :** maquette de référence du Launcher ; données synthétiques uniquement.
**Périmètre :** icône pompe ouvrant le panneau ; formulaire de plein/recharge, modification, filtres et résumés ; kilométrage prérempli lorsqu’un snapshot le fournit, saisie manuelle sinon ; remontée stable du niveau synthétique créant une ligne incomplète et une alerte non bloquante ; enregistrement facultatif des coordonnées GPS sans affichage, avec consentement de géolocalisation navigateur. Les entrées restent dans le stockage local.
**Frontières :** prototype web uniquement ; aucune connexion au bus réel, aucune modification du contrat simulateur, aucune adaptation Android ou copie Portal dans cette tâche. Les données synthétiques sont explicitement signalées.
**Fichiers prévus :** `apps/launcher/prototype/index.html`, `refuel-history.js`, `refuel-history.css`, README du prototype et du Launcher, `docs/components/launcher/ROADMAP.md`, `CURRENT_SPRINT.md`, `CHANGELOG.md`.

**Fini quand**

- [ ] L’icône pompe ouvre et ferme le panneau au tactile, à la souris et au clavier.
- [ ] Un plein se saisit, calcule son coût, se conserve après rechargement et peut être corrigé.
- [ ] Les filtres et résumés séparent les énergies et unités ; les entrées incomplètes restent exclues des calculs.
- [ ] Une hausse stable de niveau dans les snapshots `SIMULATED` crée une entrée à compléter ; aucun flux véhicule réel n’est revendiqué.
- [ ] L’odomètre est prérempli uniquement lorsqu’il existe dans le snapshot ; sinon il reste manuel.
- [ ] Les coordonnées GPS sont enregistrées seulement si permission/position disponibles et ne sont jamais rendues dans l’interface.
- [ ] Revue navigateur en grand format et 800×480 ; documentation et limites mises à jour ; aucun test matériel revendiqué.

## LCH-35 — Widget coût du trajet · ◐

**Demande :** Eric, 16/12/2026. **Branche :** `lch-35-trip-cost-widget`, empilée sur `lch-34-fuel-history`.
**Dépend de :** historique des pleins LCH-34 ; snapshots véhicule synthétiques.
**Périmètre :** widget optionnel dans la catégorie Données véhicule ; estimation par intégration de consommation/distance, tarif du dernier plein complet, options locales par instance pour consommation moyenne, devise et taux de conversion, remise à zéro du compteur propre au widget.
**Frontières :** maquette navigateur uniquement ; les valeurs ne sont pas une facture ni une mesure certifiée. Aucune connexion au bus réel, aucune modification du contrat simulateur, aucune intégration Android ou copie Portal.
**Fichiers prévus :** `apps/launcher/prototype/index.html`, `trip-cost.js`, `trip-cost.css`, `refuel-history.js`, README du prototype et du Launcher, `docs/components/launcher/ROADMAP.md`, `CURRENT_SPRINT.md`, `CHANGELOG.md`.

**Fini quand**

- [ ] Le widget est proposé mais reste facultatif, et ses options ne déclenchent pas son déplacement.
- [ ] Distance prioritaire à l’odomètre, puis au compteur trajet, vitesse en repli ; consommation mesurée si fournie, moyenne configurée sinon.
- [ ] Le coût suit le tarif du dernier plein complet correspondant au véhicule/à l’énergie ; les entrées incomplètes sont ignorées.
- [ ] Options indépendantes par instance : moyenne, EUR/USD/GBP/CHF avec taux saisi si nécessaire, compteur réinitialisable.
- [ ] Sans tarif, consommation ou taux requis, le widget présente un état explicite et ne fabrique pas de valeur.
- [ ] Revue navigateur en grand format et 800×480 ; documentation et limites mises à jour ; aucun bus réel, APK, Portal ou test matériel revendiqué.

## LCH-36 — Intégration Open Headunit au Launcher Android · ◐

**Demande :** Eric, 17/12/2026. **Licence confirmée :** AGPL-3.0 pour l'application combinée. **Source amont :** Open Headunit `6eef519f4c9bcc4ee7b18807fd2f421b5e70eb53`.
**Périmètre :** Open Headunit compilé dans le même APK que Blobora Launcher ; option désactivée par défaut ; widget « Android Auto » disponible après activation ; toucher ouvre la connexion. L’écran de projection intègre la barre latérale Blobora, son volet de saisie carburant superposé au miroir et le menu Personnaliser / Véhicule / Paramètres / Infos autoradio. La langue est héritée du Launcher/système, mais le choix étendu de langue reste dans l’assistant.
**Livré dans cette branche :** sources Android, variante GitHub, ressources et licences amont importées ; adaptation d’identité et manifeste ; build Gradle intégré à `apps/core/android-diagnostic/probe/build.sh` ; UI Android et prototype web adaptés. Le build antérieur `assembleGithubDebug` avait réussi avant l’ajout de la barre Blobora ; cette extension n’a pas été compilée ni installée.
**Limites :** aucune installation ni projection sur appareil réel ; configuration de connexion sans fil non qualifiée ; saisie des pleins locale au Launcher et non synchronisée avec la maquette web ; inventaire de licences transitives à terminer avant distribution.

**Fini quand**

- [x] Open Headunit et Launcher sont compilés dans un APK unique signé debug avec l'identité `org.blobora.automotive.launcher`.
- [x] Le réglage est désactivé par défaut ; activer/désactiver le réglage gouverne la tuile et l'entrée du widget.
- [x] L'écran Open Headunit est lancé dans une tâche séparée pour que Retour revienne au Launcher.
- [ ] La projection affiche la barre Blobora et permet d’ouvrir/fermer la saisie carburant et le menu des quatre destinations sans quitter le miroir ; Retour ferme d’abord le volet.
- [ ] La langue de projection suit le Launcher/système si aucune langue n’a été choisie dans l’assistant ; les autres langues disponibles restent sélectionnables dans cet assistant.
- [ ] Le prototype web montre la barre et les volets au-dessus de la projection simulée ; ses quatre entrées de menu ouvrent les volets correspondants.
- [ ] Installer, activer, démarrer une connexion, revenir et désactiver sur un appareil Android ; qualifier l'autoradio et le téléphone séparément.
- [ ] Inventorier et intégrer les notices de licences des dépendances transitives avant toute distribution.

## LCH-37 — Validation visuelle Origin · ◐

**Demande :** Eric, 17/12/2026. **Branche :** `lch-37-origin-visual-validation`. **Dépend de :** LCH-24, ADR-0018. Outillage uniquement, thème Origin en clair/sombre ; toutes les alternatives sont différées. Ne pas modifier le WebView embarqué ni ajouter Compose.

**Fichiers :** `tools/launcher_preview.py`, `tests/test_launcher_preview.py`, qualification et workflow Android existants, documentation Launcher, roadmaps et CHANGELOG.

**Fini quand**

- [x] Aperçu du gabarit Android sans APK, écoute localhost, deux formats et palettes, marqueurs et actions natives neutralisés, tests HTTP et révision passés localement.
- [ ] Relecture graphique dans le navigateur, actualisation automatique au changement de fichier, sans modification de l'APK ni de la référence Portal.
- [ ] Android Studio/SDK/AVD installés ou vérifiés sur le Mac mini Apple Silicon ; qualification Apply Changes et inspection native selon compatibilité réelle (Live Edit Compose non applicable).
- [ ] CI API 28 et 36 verte, captures d'accueil téléchargeables séparément ; validation humaine Origin et autoradio réel distinctes.
- [ ] Formaliser le prochain lot Local Manager / galerie privée Auto Cloud après revue de ce premier outillage.

**Blocage environnement :** Mac non connecté à la session de préparation Linux. La procédure est dans [la validation visuelle](docs/components/launcher/VISUAL_VALIDATION.md). Le code produit est réservé à la préparation locale et le build Android reste inchangé.
