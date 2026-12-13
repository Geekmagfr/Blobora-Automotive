# Roadmap — Launcher

**Préfixe :** LCH · **Progression :** 9/16

La liste des attentes IHM, leur état d'intégration et les validations restantes est suivie dans [la checklist fonctionnelle](FEATURE_CHECKLIST.md).

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| LCH-J1 | Diagnostic et socle | LCH-01 à LCH-02 | 2/2 |
| LCH-J2 | Interface et navigation | LCH-03 à LCH-05 | 3/3 |
| LCH-J3 | Données véhicule et validation | LCH-06 à LCH-07 | 0/2 |
| LCH-J4 | Aide consultative au changement de rapport | LCH-08 à LCH-09 | 1/2 |
| LCH-J5 | Préférences d'apparence | LCH-10 | 1/1 |
| LCH-J6 | Exploration de l'accueil | LCH-11 | 1/1 |
| LCH-J7 | Accueil et bibliothèque intégrés | LCH-12 | 1/1 |
| LCH-J8 | Widget Pioneer OEL | LCH-16 | 0/1 |

## Tâches

- ☑ **LCH-01 — Écran de diagnostic Android** : interface de consultation du rapport produit par le service CORE-06, avec distinction entre valeurs déclarées, observées et inconnues ; accessible durablement dans les paramètres, export/partage et configuration privée ID-15/16. Dépend de : CORE-06, CORE-09.
- ☑ **LCH-02 — Socle Launcher et démarrage** : application minimale, cycle de vie, démarrage, navigation de base et erreurs ; diagnostic au lancement avant activation des fonctionnalités coûteuses, profil léger conservateur et adaptation par CORE-05. Dépend de : CORE-04, CORE-05.
- ☑ **LCH-03 — UI commune et système de widgets** : bundle HTML/CSS local commun au Launcher, au Mode Autoradio Cloud et au Companion ; tuiles accessibles, interactions natives via navigation contrôlée. API 28 conserve un écran natif de compatibilité, son WebView n'exposant pas les libellés HTML de façon exploitable à l'accessibilité. CI Android API 28/36 et contract réussies. Dépend de : CLD-02, CORE-04.
- ☑ **LCH-04 — Tableau de bord et widgets essentiels** : écran d'accueil, actions rapides compactes et états véhicule explicitement indisponibles ; aucune mesure inventée avant LCH-06. CI contract et Android API 28/36 réussies. Dépend de : LCH-03, CORE-01.
- ☑ **LCH-05 — Navigation et raccourcis applications** : ordre local des destinations intégrées personnalisable, tabulation alignée sur l'ordre affiché, retour fiable entre écrans et lancement protégé ; aucune découverte d'applications tierces. CI contract et Android API 28/36 réussies. Dépend de : LCH-02, LCH-04.
- ☐ **LCH-06 — Affichage des états véhicule** : vitesse, régime, carburant, ouvrants et éclairage selon disponibilité, fraîcheur et provenance. Dépend de : CORE-03, SIM-01, J7.
- ☐ **LCH-07 — Performance et compatibilité autoradios** : démarrage, mémoire, fluidité et mode dégradé sur émulateurs et appareils représentatifs. Dépend de : LCH-02 à LCH-06.

- ☑ **LCH-08 — Estimation du rapport et widget consultatif (ID-12)** : moteur Kotlin pur conforme au simulateur Python par vecteurs synthétiques communs ; entrées inadmissibles, périmées ou incohérentes supprimées, stabilité temporelle et hystérésis vérifiées. Widget local facultatif, désactivé par défaut et explicitement indisponible sans source qualifiée ; aucun accès ni commande véhicule. PR #83 : CI contrat et Android Emulator API 28/36 vertes. Aucun matériel, calibration ou essai routier revendiqué. Dépend de : LCH-03, CORE-03, SIM-10.
- ☐ **LCH-09 — Calibration et validation véhicule (ID-12)** : analyse hors trajet de relevés autorisés et stables, validation du profil moteur/boîte et de la pertinence des conseils ; différencier mesures et estimations. Dépend de : LCH-08, J7. Critères : rapport de calibration, essais réels documentés et validation humaine avant activation sur véhicule ; aucune interaction exigée du conducteur roulant.
- ☑ **LCH-10 — Préférences de thème clair/sombre** : choix manuel clair/sombre ou automatisation selon les horaires locaux de lever/coucher du soleil ou le signal de phares disponible. Le calcul solaire fonctionne hors ligne avec une position approximative conservée localement et un repli par fuseau horaire ; le mode phares suit le signal véhicule lorsqu'il sera fourni et utilise le calcul solaire en attendant. Dépend de : LCH-03, LCH-05. Critères : préférence persistante, bascule aux transitions solaires, explication des replis et qualification Android API 28/36. Fusionnée PR #76 (990862e) ; CI PR API 28/36 et contract verte, contract post-fusion verte. Le signal de phares véhicule reste à fournir ; aucun matériel réel testé.
- ☑ **LCH-11 — Maquette navigable de l’accueil et bibliothèque d’applications** : prototype local [apps/launcher/prototype/](../../../apps/launcher/prototype/) pour comparer trois dispositions, volets dynamiques et nombre de lignes réglable. PR #78 fusionnée (`53ae667`) ; validate-contract et qualifications Android API 28/36 vertes, revue visuelle navigateur 16:9 et 800×480. Dépend de : LCH-03, LCH-05, LCH-10. Les entrées sont fictives ; aucune intégration Android, découverte d’apps installées ou validation matérielle.
- ☑ **LCH-12 — Dispositions d’accueil et bibliothèque d’applications** : trois dispositions et réglage de 2 à 5 lignes intégrés au Launcher ; bibliothèque basée sur les activités Android `MAIN`/`LAUNCHER`, avec lancement d’application. API 28 conserve sa liste native accessible ; le volet Bibliothèque CSS a été ouvert/fermé par la CI sur API 36. Les préférences sont locales et le WebView reste sans JavaScript. Dépend de : LCH-03, LCH-05, LCH-11. Fusionnée par [PR #80](https://github.com/Geekmagfr/Blobora-Automotive/pull/80) et [PR #81](https://github.com/Geekmagfr/Blobora-Automotive/pull/81) ; CI Android API 28/36 et contrat PR vertes, contrat post-fusion vert. Le panneau Véhicule n’a pas été vérifié séparément par interaction CI. Aucun test matériel.

LCH-01 ajoute le diagnostic aux paramètres et LCH-02 l'accueil minimal. LCH-03 apporte l'UI commune locale, avec un écran natif accessible conservé pour API 28. LCH-04 ajoute le tableau de bord sans fabriquer de valeurs véhicule. LCH-05 permet de réordonner les destinations intégrées. LCH-08 apporte un conseil de rapport synthétique et consultatif sans source véhicule ; LCH-10 propose des préférences locales d'apparence sans service météo en ligne. LCH-11 a livré la maquette de référence navigateur. LCH-12 a intégré les dispositions et la bibliothèque d’applications au Launcher Android ; les autres attentes restent suivies dans la checklist. Le Launcher ne remplace pas l'accueil Android ; l'intégration véhicule reste hors lot jusqu'aux tâches correspondantes.


## Réalignement de la référence visuelle (12/12/2026)

- ◐ **LCH-13 — Maquette unique dans Android et Portal** : `apps/launcher/prototype/index.html` est l’unique référence visuelle ; Portal en distribue une copie exacte. `apps/launcher/ui/index.html` est l’adaptation Android sans script, de même composition et apparence. `HomeActivity` injecte les applications Android et les préférences natives, garde le fallback accessible API 28, le réseau et JavaScript bloqués, sans pont natif. L’ancien thème vert (HTML/CSS) est archivé dans `apps/launcher/themes/green/`. Le Mode Autoradio Portal utilise la même référence ; le simulateur synthétique l’alimente en même origine. Dépend de : LCH-11, LCH-12, CLD-04. Critères dans `CURRENT_SPRINT.md` et [UI_SOURCE_OF_TRUTH.md](UI_SOURCE_OF_TRUTH.md).
- ◐ **LCH-16 — Widget d’animations Pioneer OEL (ID-17)** : widget 4:1 d’animation seule, en grille du Launcher Android ; lecture hors ligne en boucle des 83 clips `.lkd`, un seul clip décodé en mémoire à la fois, dimensions de frames lues depuis chaque BMP et ratio préservé. Aucun texte, sélection, contrôle média, télémétrie ou façade interactive. Décodage Kotlin natif, sans JavaScript ni pont. Dépend de : LCH-03, LCH-04, LCH-12 ; branche empilée sur LCH-13. Critères et contrôles prévus dans `CURRENT_SPRINT.md`. Licence des clips à statut non déterminé, documentée dans `apps/launcher/oel-clips/README.md`.
