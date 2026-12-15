# ACCEPTANCE_TESTS.md — Historique des critères validés

Ce fichier archive les critères d'acceptation réellement satisfaits par tâche après validation et fusion de la PR correspondante.

## Règles

- Copier les critères depuis la tâche de sprint sans les reformuler au point d'en changer le sens.
- Indiquer identifiant, date, PR, commit fusionné, tests exécutés et validations manuelles.
- Ne pas archiver une tâche simplement parce que le code compile ou que la documentation est écrite.
- Distinguer test automatisé, test simulateur, test émulateur, test autoradio et validation véhicule.
- Si une vérification n'a pas été faite, l'indiquer explicitement.

## CLD-02 — Intégration à Blobora Portal et première maquette · ☑

**Branche :** `cld-02-cloud-portal` (Automotive), `cld-02-portal-integration` (Portal)
**Dépend de :** CLD-01 ☑.

**Fini quand**
- [x] Le module Portal privé est intégré ; la page `/cloud` exige `cloud.acceder` côté serveur.
- [x] Hello World s'affiche dans Portal ; le Mode Autoradio s'ouvre en plein écran et son bouton ramène au portail (revue visuelle Safari, Portal local, 11/12/2026).
- [x] L'icône, les traductions françaises, le manifeste et l'aide en ligne respectent les contrats Portal.
- [x] Aucune donnée véhicule, API, stockage ou connexion Cloud indépendante n'est ajoutée.
- [x] Les contrôles Portal de la PR #139 réussissent ; tests ciblés rapportés dans la PR : 26 tests / 257 assertions avant intégration de CORE-44, puis CI verte sur le commit final.

Fusion : [Automotive PR #41](https://github.com/Geekmagfr/Blobora-Automotive/pull/41), commit `00918c1c723cfb44c6aac92e367c7fcb70d0700a` ; contrôle `validate-contract` réussi. [Portal PR #139](https://github.com/Geekmagfr/Blobora-Portal/pull/139), commit `909da1c7ed3554e09d600bec52e52d1f99b2bed7` ; CI PHP 8.2/8.4, qualification des changements, contrôles documentaires, stack locale et recette OIDC réussis. Vérification navigateur locale réussie le 11/12/2026. Aucun essai autoradio ou véhicule réel.

## CLD-03 — UI commune et Mode Autoradio · ☑

**Branche :** `cld-03-cloud-ui` (Portal)
**Dépend de :** CLD-02 ☑, LCH-03 ☑.

**Fini quand**
- [x] Le Mode Autoradio Portal réutilise l'UI commune et les libellés du Launcher.
- [x] Le Mode Autoradio s'ouvre à la demande ; dans Safari, la boîte remplit la zone de contenu et reste utilisable avec les commandes du navigateur visibles.
- [x] Retour au portail vérifié au pointeur et au clavier ; l'ouverture du Mode Autoradio au clavier est vérifiée.
- [x] Vitesse, carburant et ouvrants restent indisponibles ; aucune donnée véhicule n'est lue ou inventée.
- [x] Les contrôles Portal de la PR #144 réussissent ; CI PHP 8.2/8.4, qualification, documentation, stack locale et recette OIDC vertes.
- [x] Revue visuelle locale Safari, bureau, le 11/12/2026. Aucun test sur écran tactile, téléphone, autoradio ou véhicule réel.

Fusion : [Portal PR #144](https://github.com/Geekmagfr/Blobora-Portal/pull/144), commit `a845c0f824a1db335348456380041f6fb79c9687`. [CI](https://github.com/Geekmagfr/Blobora-Portal/actions/runs/48768563709) verte. Aucune validation matérielle.

## LCH-03 — UI commune et système de widgets · ☑

**Branche :** `lch-03-ui-commune-widgets`
**Dépend de :** CLD-02 ☑, CORE-04 ☑.

**Fini quand**
- [x] Le Launcher utilise le bundle HTML/CSS local commun sur les versions Android prises en charge ; API 28 conserve un écran natif accessible de compatibilité.
- [x] Diagnostic et paramètres restent accessibles via des actions explicites ; aucun pont JavaScript, script embarqué ou chargement réseau n'est ajouté.
- [x] Le parcours tactile diagnostic/paramètres passe sur les émulateurs Android API 28 et 36.
- [x] CI `validate-contract` et qualification Android API 28/36 réussies sur le commit `1ef74aa695c97ceb3383c97eedceeb6211cfbfe6`.
- [ ] Navigation clavier vérifiée sur émulateur : non effectuée dans cette tâche.

Fusion : [PR #43](https://github.com/Geekmagfr/Blobora-Automotive/pull/43), 11/12/2026, commit de fusion `653d6d7685ddea1a2371fae13d7effb25411d392`. Aucun essai sur autoradio réel ni validation matérielle.

## LCH-04 — Tableau de bord et widgets essentiels · ☑

**Branche :** `lch-04-dashboard-essential-widgets`
**Dépend de :** LCH-03 ☑, CORE-01 ☑.

**Fini quand**
- [x] Le tableau de bord sépare l'état du Launcher, les états véhicule et les actions rapides.
- [x] Vitesse, carburant et ouvrants sont explicitement indisponibles sans source ; aucune valeur n'est simulée ou inventée.
- [x] Les actions restent visibles dans la fenêtre compacte et accessibles sur API 28 (écran natif) et API 36 (UI commune).
- [x] `validate-contract` et qualification Android API 28/36 réussis sur le commit `23412fc26865cc52e4a1623cdc65b9255f272e48`.
- [x] Aucun raccordement à une source véhicule, aucune donnée véhicule réelle et aucun essai autoradio ne sont revendiqués.

Fusion : [PR #44](https://github.com/Geekmagfr/Blobora-Automotive/pull/44), 11/12/2026, commit de fusion `fcdbd9390ef1e830482221e7b54dac80ec5cc2e8`. CI Android : workflow [qualification](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48759718496), reruns API 28/36 réussis ; [validate-contract](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48759718554) réussi.

## LCH-05 — Navigation et raccourcis applications · ☑

**Branche :** `lch-05-navigation-app-shortcuts`
**Dépend de :** LCH-02 ☑, LCH-04 ☑.

**Fini quand**
- [x] L'ordre des trois destinations intégrées peut être modifié et conservé localement.
- [x] Le même ordre est appliqué au DOM WebView et à l'écran natif API 28 ; la tabulation suit donc l'ordre affiché.
- [x] Depuis les paramètres, les destinations prises en charge sont lançables ; Android Settings gère proprement une activité absente ou refusée.
- [x] `validate-contract` et qualification Android API 28/36 réussis sur le commit `34dd3243d181ea251459e531bfe4e7f06ea86e3d`.
- [x] Aucune découverte d'applications tierces ni permission de visibilité de packages n'est ajoutée.

Fusion : [PR #45](https://github.com/Geekmagfr/Blobora-Automotive/pull/45), 11/12/2026, commit de fusion `ac7678f44e1694b08f01a0be90eea17a7d6f5704`. [CI Android](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48763125492) API 28/36 et [validate-contract](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48763125553) réussis. Aucun lancement d'application tierce ni essai sur autoradio réel.

## J1-02 — Vocabulaire partagé d'erreurs · ☑

**Branche :** `j1-02-error-contract`  
**Dépend de :** J1-01 ☑.

**Fini quand**
- [x] Schéma strict et exemples synthétiques du vocabulaire d'erreurs v1 validés.
- [x] Codes documentés sans détail sensible ; `ACCESS_DENIED` référencé par la politique Cloud sans fuite d'existence.
- [x] Télémétrie sémantique clarifiée comme une suite d'observations Vehicle API v1.
- [x] CI PR et post-fusion réussies ; validation ciblée locale : 2 tests.
- [x] Aucun statut HTTP, transport, identifiant de corrélation ni règle de reprise n'est défini.

Fusion : [Automotive PR #52](https://github.com/Geekmagfr/Blobora-Automotive/pull/52), commit `f2aabe5dd9e82202fa68140209061c4c25870ec8`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48794603336) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48794775321) réussies. Aucun test matériel ou véhicule réel.

## LCH-11 — Maquette navigable : accueil et bibliothèque d’applications · ☑

**Branche :** lch-11-home-ui-prototype  
**Dépend de :** LCH-03 ☑, LCH-05 ☑, LCH-10 ☑.

**Fini quand**
- [x] Les parcours de disposition, ouverture/fermeture des volets et réglage des lignes fonctionnent dans la maquette navigateur locale ; les applications affichées sont explicitement fictives.
- [x] Les formats paysage 16:9 et compact 800×480 ont été revus visuellement dans Safari, y compris l’ouverture et le défilement du volet bibliothèque.
- [x] Les limites et décisions restant à prendre sont inscrites dans [la checklist fonctionnelle](docs/components/launcher/FEATURE_CHECKLIST.md). Le prototype n’est pas intégré à l’APK et ne découvre ni ne lance les applications Android installées.
- [x] CI PR #78 sur le commit 997d66b9eba548e182952952f809658eb58cb247 : validate-contract et qualifications Android API 28/36 réussies. CI post-fusion : validate-contract réussi.
- [x] Aucune intégration Android ni validation sur autoradio ou véhicule réel n’est revendiquée.

Fusion : [Automotive PR #78](https://github.com/Geekmagfr/Blobora-Automotive/pull/78), commit de fusion 53ae6678f1a68c3737cfbb3600f6adebd18df0bc. [CI PR validate-contract](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48884520579), [qualifications Android API 28/36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48884520596) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48885171110) vertes. Revue visuelle Safari le 11/12/2026, écran large et viewport 800×480. Aucun test matériel.

## Historique

## J1-01 — Contrat d'événement sémantique et parcours simulé · ☑

**Branche :** `j1-01-semantic-events-datahub`  
**Dépend de :** CORE-01 ☑, CORE-03 ☑, SIM-01 ☑, SIM-03 ☑.

**Fini quand**
- [x] Le schéma versionné `vehicle.observation.updated` enveloppe une observation Vehicle API v1 complète.
- [x] Les fixtures synthétiques sont valides et les enveloppes incomplètes, versions inconnues et propriétés supplémentaires sont rejetées.
- [x] Le simulateur publie `semanticEvents` sans modifier la forme déjà consommée du champ `events`.
- [x] Un test transfère des observations synthétiques directement du simulateur au Data Hub en mémoire et vérifie valeur résolue et provenance.
- [x] La suite locale compte 97 tests réussis ; la CI PR et post-fusion est verte, dont syntaxe JS et smoke Chrome.
- [x] Aucun choix de transport, échange réseau, authentification ou validation matérielle n'est revendiqué.

Fusion : [Automotive PR #50](https://github.com/Geekmagfr/Blobora-Automotive/pull/50), commit `a9b6d92c01916e98b31c831f84e1475025c15e89`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48792599560) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48792848356) réussies.


## SIM-03 — Compatibilité Vehicle API · ☑

**Branche :** `sim-03-vehicle-api-compat`  
**Dépend de :** CORE-01 ☑, CORE-02 ☑.

**Fini quand**
- [x] Les observations du simulateur sont validées contre le schéma versionné Vehicle API v1.
- [x] Les événements du journal réutilisent cette enveloppe d'observation et sont validés contre le même schéma strict.
- [x] Les observations et événements indiquent `origin=SIMULATED` et `provider=SIMULATOR`.
- [x] Le code correspondant était déjà fusionné avec SIM-01 ; cette tâche clôt le suivi et n'ajoute pas de nouveau schéma ni de transport.
- [x] La CI de PR et la CI post-fusion réussissent, tests Python, vérification syntaxique JS et smoke test Chrome inclus.
- [x] Aucun essai matériel ou véhicule réel n'est revendiqué.

Fusion : [Automotive PR #48](https://github.com/Geekmagfr/Blobora-Automotive/pull/48), commit `7e3c1ff1274db10d4554c0f83bc6bd8771506a24`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48788513695) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48788813631) réussies. Pas de schéma événementiel autonome, de transport, ni de validation matérielle.


## CORE-01 — Contrat machine-readable Vehicle API v1 · ☑

**Branche :** `core-01-vehicle-api-contract-v1`  
**Dépend de :** cadrage existant dans `docs/VEHICLE_API.md`, `docs/VEHICLE_NETWORKS.md` et `contracts/README.md`.

**Fichiers prévus**
- `contracts/README.md`
- `contracts/vehicle-api/v1/` (schéma, exemples et documentation de version)
- `docs/VEHICLE_API.md`
- Tests de validation du schéma et exemples synthétiques ; workflow CI dédié et dépendances de test.

**Fini quand**
- [x] Les champs obligatoires et facultatifs sont définis et validés par un schéma versionné.
- [x] Validité, qualité, unité, fournisseur, origine, profil, horodatage et TTL sont explicitement définis.
- [x] Une donnée absente, invalide ou périmée ne peut pas être confondue avec zéro.
- [x] Les exemples couvrent au moins régime moteur, porte, coffre et valeur indisponible.
- [x] Les exemples sont identifiés comme synthétiques ; aucune donnée véhicule n'est inventée.
- [x] Les tests de validation du schéma passent en environnement distant Python 3.12.16 (7 tests), commande dans la PR ; CI Python 3.11 réussie après correction Node.js 24, revue humaine et fusion confirmées.
- [x] La documentation décrit la compatibilité et la règle de versionnement.


Fusion : [PR #15](https://github.com/Geekmagfr/Blobora-Automotive/pull/15), 2026-12-10, commit 2f94fa349065fedadee45187d8d2a8e9d29f4078. [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48552314074) : 7 tests réussis, aucune validation véhicule applicable.

## CORE-02 — Interfaces DataProvider et cycle de vie · ☑

**Branche :** `core-02-dataprovider`
**Dépend de :** CORE-01 ☑.

**Fini quand**
- [x] Connexion, découverte, lecture sémantique bornée et déconnexion avec état explicite.
- [x] Validation atomique, erreurs sans données brutes, nettoyage et reconnexion.
- [x] Tests locaux de référence exécutés (7 réussis).
- [x] CI complète verte ; portage natif et matériel hors lot.

Validation locale : 7 tests DataProvider réussis avant fusion. Validation distante : [PR #30](https://github.com/Geekmagfr/Blobora-Automotive/pull/30) fusionnée le 10/12/2026 ; workflow [Vehicle API contract](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48624455112) réussi sur le commit de fusion `54f216bc7a0e5b24737230ba805521f09fa2d852`. Aucun portage natif, test matériel ou validation véhicule dans le périmètre.

## CORE-03 — Vehicle Data Hub et arbitrage multi-sources · ☑

**Branche :** `core-03-vehicle-data-hub`
**Dépend de :** CORE-01 ☑, CORE-02 ☑.

**Fini quand**
- [x] Conservation indépendante de la dernière observation par profil, signal et fournisseur ; lot strictement validé de manière atomique.
- [x] Fraîcheur recalculée à la lecture selon `observedAt`/`receivedAt` et `ttlMs`, avec états courant, périmé, indisponible et inconnu.
- [x] Arbitrage configurable par profil et signal, conflits traçables, aucune moyenne ni valeur périmée présentée comme courante.
- [x] Tests locaux dédiés exécutés (7 réussis) et documentation des limites ; aucune intégration matérielle.
- [x] CI complète verte ; portage natif hors lot.

Validation locale : 7 tests CORE-03 ciblés et suite Python complète (55 tests) réussis. Validation distante : [PR #31](https://github.com/Geekmagfr/Blobora-Automotive/pull/31) fusionnée le 10/12/2026, commit de fusion `fff596e02f338de7ffd95702418f34a786b3f757` ; workflow [Vehicle API contract](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48641452353) réussi. Aucune validation matérielle.

## CORE-04 — Permissions et frontière de sécurité · ☑

**Branche :** `core-04-permissions-security`
**Dépend de :** CORE-01 ☑, CORE-03 ☑.

**Fini quand**
- [x] Catalogue fermé de permissions et refus par défaut pour chaque extension.
- [x] Les extensions ne peuvent recevoir que les permissions qu'elles ont demandées et qui leur ont été explicitement accordées.
- [x] `vehicle.write`, `obd.write` et `can.write` restent refusées ; l'accès véhicule exposé est sémantique et médiatisé, sans bus brut.
- [x] Tests locaux dédiés (7) et documentation des limites ; le contrôle de permission ne prétend pas isoler le processus d'une extension. Suite Python complète : 62 tests réussis.
- [x] CI complète verte ; sandbox OS et intégration Android hors lot.

Validation distante : [PR #32](https://github.com/Geekmagfr/Blobora-Automotive/pull/32) fusionnée le 10/12/2026, commit de fusion `13c44f0b7c6d4b920eaa96d3e52f9689689eb57e` ; workflows [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48645475999) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48647486797) réussis. Aucune validation Android, sandbox OS ou matérielle revendiquée.

## CORE-05 — Capability Manager · ☑

**Branche :** `core-05-capability-manager`
**Dépend de :** CORE-04 ☑.

**Fini quand**
- [x] Le manifeste exprime des prérequis matériels et logiciels requis ou facultatifs avec validation stricte.
- [x] Seules des capacités explicitement observées satisfont un prérequis ; une déclaration firmware seule reste une information non vérifiée.
- [x] Le résultat est déterministe : incompatible si un prérequis requis est absent ou inconnu, dégradé si seuls des prérequis facultatifs sont absents/inconnus, compatible si tous sont observés disponibles.
- [x] Chaque décision expose des raisons stables et lisibles, sans données véhicule sensibles.
- [x] Tests locaux dédiés (8) et documentation exécutés ; aucune détection matérielle réelle n'est revendiquée. Suite Python complète : 70 tests réussis.
- [x] CI complète verte ; aucune intégration Android ni qualification matérielle revendiquée.

Validation distante : [PR #33](https://github.com/Geekmagfr/Blobora-Automotive/pull/33) fusionnée le 10/12/2026, commit de fusion `4a7199fb3707c49963ee840d7b46199c1127a5a7` ; workflows [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48648910730) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48651036452) réussis. Le manager n'effectue aucune détection matérielle.

## CORE-07 — Extension Manager et cycle de vie · ☑

**Branche :** `core-07-extension-manager`
**Dépend de :** CORE-04 ☑, CORE-05 ☑.

**Fini quand**
- [x] Le manifeste strict valide identité, versions, licence, prérequis et permissions sans accepter d'identifiants inconnus.
- [x] L'activation exige des prérequis compatibles et des permissions explicitement approuvées ; refus par défaut et écritures véhicule toujours désactivées.
- [x] Les transitions enregistrée, activée, désactivée et supprimée sont explicites, cohérentes et testées, y compris les refus et révocations.
- [x] Aucune extension n'est chargée ni exécutée sans adaptateur de runtime de confiance ; ce prototype ne prétend pas fournir une sandbox OS.
- [x] Tests locaux dédiés (11) et documentation exécutés ; aucune intégration Android ni exécution d'extension réelle n'est revendiquée. Suite Python complète : 81 tests réussis.
- [x] CI complète verte ; l'isolation OS et l'intégration Android restent hors lot.

Validation distante : [PR #34](https://github.com/Geekmagfr/Blobora-Automotive/pull/34) fusionnée le 10/12/2026, commit de fusion `7bfb8eb702fe18a097d599c60c0e1795c986159c` ; workflows [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48652830950) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48653185979) réussis. Aucune exécution d'extension réelle, sandbox OS ou validation matérielle.

## CORE-08 — Mise à jour et récupération du Core · ☑

**Branche :** `core-08-update-recovery`
**Dépend de :** CORE-07 ☑.

**Fini quand**
- [x] Le manifeste de mise à jour est validé strictement : version, cible et empreinte attendue du paquet.
- [x] L'empreinte est recalculée sur le contenu reçu et une mise à jour n'est acceptée que si un vérificateur de signature de confiance la valide ; aucun vérificateur permissif ni aucune clé embarquée ne sont fournis par cette référence.
- [x] Compatibilité et politique de version sont contrôlées avant staging ; rollback uniquement selon une décision explicite et vérifiée.
- [x] Les transitions de transaction (préparation, staging, activation, validation de santé, commit ou rollback) sont atomiques et testées avec fautes injectées ; l'échec préserve la version active.
- [x] Tests locaux dédiés (13) et documentation exécutés ; aucun téléchargement réseau, remplacement de fichiers système ni déploiement Android réel n'est revendiqué. Suite Python complète : 94 tests réussis.
- [x] CI complète verte ; gestion des clés et intégration de production hors lot.

Validation distante : [PR #35](https://github.com/Geekmagfr/Blobora-Automotive/pull/35) fusionnée le 10/12/2026, commit de fusion `0973ae6cf630d801bd9ce00ede4e98e4d3b92499` ; workflows [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48654816880) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48655608700) réussis. Aucune gestion de clés, persistance de récupération ou mise à jour Android réelle.


## SIM-01 — Socle du simulateur web · ☑

**Branche :** `sim-01-simulateur-web-socle`  
**Dépend de :** CORE-01 ☑ (contrat validé avant implémentation du consommateur).

**Fichiers prévus**
- `simulator/` : structure du service, interface web et documentation d'exécution.
- `docs/SIMULATOR.md`
- Fixtures, tests d'intégration et adaptation CI.

**Fini quand**
- [x] Le simulateur démarre localement selon une procédure documentée.
- [x] L'interface permet de visualiser et modifier les états synthétiques prévus ; vitesse et régime sont affichés simultanément sous forme de compteurs à aiguille et de valeurs numériques, avec un état visuel distinct pour donnée indisponible.
- [x] Les événements sont transmis selon le contrat Vehicle API versionné.
- [x] Les données simulées sont toujours identifiées comme telles.
- [x] Export/import JSON d'un scénario minimal fonctionne.
- [x] Les tests automatisés couvrent au moins une séquence porte + warnings.
- [x] Le simulateur fonctionne sans véhicule ni connexion à une voiture réelle.

Contrôles SIM-01 : PR #17 et #18 fusionnées. CI Chrome headless : démarrage, valeurs numériques, déplacement de l'aiguille de vitesse, commandes, perte de signal et reset ; 13 tests Python réussis. Inspection visuelle ergonomique sur écran embarqué non effectuée (distincte du critère fonctionnel).

Fusion : PR #17, commit 17cf36022cbc8ef8852740450e452d9d77fc0035 ; PR #18, commit 4892f5a1dcb7acdf7152947e463fff380b63d71f, 10/12/2026. [CI navigateur](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48564823429).


## CORE-06 — Service de diagnostic des capacités Android · ☑

**Branche :** `core-06-diagnostic-capacites-android`  
**Dépend de :** CORE-01 ☑ pour le format de rapport partagé. Cette tâche est indépendante du Capability Manager : elle collecte et qualifie les informations système.

**Fichiers prévus**
- `apps/core/android-diagnostic/` : source Kotlin candidate ; futur module natif à intégrer.
- `contracts/android-diagnostic/v1/` : rapport JSON, schéma et fixtures.
- `docs/ANDROID_COMPATIBILITY.md`
- Tests unitaires et fixtures de profils Android simulés.

**Fini quand**
- [x] Le diagnostic distingue les valeurs déclarées par le firmware des valeurs réellement exposées par les API Android.
- [x] SDK/API, version RELEASE, fabricant/modèle et ABI sont collectés avec la méthode de lecture.
- [x] RAM, stockage, résolution/densité, WebView et capacités graphiques sont collectés lorsque l'API le permet.
- [x] Une capacité inconnue ou inaccessible est indiquée comme inconnue, jamais devinée.
- [x] Un rapport JSON conforme au format défini est produit.
- [x] Les fixtures de contrat couvrent un profil cohérent, un profil incohérent et une capacité indisponible ; trois rapports natifs validés sur Android 9.
- [x] Les résultats sont vérifiés sur émulateur/BlueStacks ou appareil ; le niveau de validation est consigné dans la PR.

Contrôles CORE-06 : PR #20 et #21 fusionnées ; CI de qualification Android 9/API 28 réussie (48583944728 puis 48585163413), trois rapports natifs conformes au schéma v1 ; APK terrain démarré, export interactif et validation autoradio réelle non exécutés. minSdk produit non décidé.

Fusion : PR #20 et #21, commit b395d75541c4f9d684aaae02c2de1765ef0d6f67, 10/12/2026. [CI Android](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48585163413).

## SIM-02 — Événements et scénarios temporisés · ☑

**Branche :** `sim-02-scenarios-temporises`  
**Dépend de :** CORE-01 ☑, SIM-01 ☑. Activé à la suite de la demande d'Eric du 10/12/2026 de poursuivre un chantier indépendant en attendant son diagnostic terrain.

**Fichiers prévus**
- `simulator/server.py`, interface et fixture synthétique.
- Tests HTTP et navigateur, documentation de format.

**Fini quand**
- [x] Format v2 avec offsets temporels absolus, validation intégrale avant modification et compatibilité v1.
- [x] Séquence non bloquante, ordre stable à offset égal, arrêt et réinitialisation sans événement résiduel.
- [x] Export du scénario v2 complet ; aucune confusion entre scénario et journal exécuté.
- [x] Démonstration synthétique « Sapin de Noël » avec les signaux déjà disponibles ; aucune nouvelle donnée véhicule.
- [x] Vérification navigateur de démarrage, arrêt et retour au mode manuel (CI réussie).

Contrôles : 22 tests Python locaux réussis (4 nouveaux), syntaxe JavaScript OK. CI Chrome headless réussie. Inspection visuelle ergonomique non effectuée.

Fusion : [PR #22](https://github.com/Geekmagfr/Blobora-Automotive/pull/22), 10/12/2026, commit 364f2f58c351ee951155424c295bb0254c93ed81. [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48591556321) réussie.

## SIM-04 — Profils véhicule et réseaux logiques · ☑

**Branche :** `sim-04-profils-logiques`  
**Dépend de :** SIM-01 ☑ (activé sur accord d'Eric le 10/12/2026).

**Fichiers prévus**
- `simulator/profiles.py`, serveur et interface.
- Tests HTTP et navigateur, documentation de catalogue.

**Fini quand**
- [x] Catalogue sélectionnable générique, Peugeot et générique CAN ; hypothèses explicites, origine SIMULATED.
- [x] Cartographie logique des signaux sans prétendre décoder une trame physique ; source inconnue explicite.
- [x] Observations et événements portent le profil actif, provider SIMULATOR ; changement réinitialise le banc sans événement résiduel.
- [x] API et scénarios v1/v2 compatibles avec profil sélectionné, rejet atomique d'un identifiant inconnu.
- [x] Tests HTTP, contrat et navigateur exécutés et consignés.

Fusion : [PR #23](https://github.com/Geekmagfr/Blobora-Automotive/pull/23), 10/12/2026, commit 6193a18cd27e7b590b6301ed235642dcd4afc59f. [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48597382200) : 24 tests et Chrome réussis. Pas de qualification matérielle ni inspection visuelle.

## SIM-09 — Simulation dynamique moteur/transmission · ☑

**Branche :** `sim-09-modele-mecanique`  
**Dépend de :** SIM-01 ☑, SIM-04 ☑. Activé à la demande d'Eric le 10/12/2026.

**Fichiers prévus**
- `simulator/powertrain.py`, serveur et interface.
- Tests unitaires, HTTP et navigateur, documentation.

**Fini quand**
- [x] Profils mécaniques séparés et provenance explicite ; modèle générique sans dépendance Peugeot.
- [x] Corrélation reproductible vitesse/régime/rapport, embrayage ouvert/point mort indépendants, patinage, accélération/freinage.
- [x] Calage, redémarrage et régime hors plage traités explicitement ; observations synthétiques conformes.
- [x] Mode manuel préservé ; export dynamique non disponible explicitement, scénarios dynamiques et conseil hors lot.
- [x] Tests unitaires, HTTP et navigateur exécutés et consignés.

Contrôles locaux : 30 tests Python réussis (6 nouveaux), syntaxe JavaScript OK ; CI Chrome réussie, inspection visuelle non effectuée.

Fusion : [PR #24](https://github.com/Geekmagfr/Blobora-Automotive/pull/24), 10/12/2026, commit d14e2db114e09d96ae214266a8e787520700eac7. [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48598351508) réussie.

## SIM-10 — Scénarios de conduite et indicateur de rapport · ☑

**Branche :** `sim-10-conseil-rapport`  
**Dépend de :** SIM-02 ☑, SIM-09 ☑. Activé à la demande d'Eric le 10/12/2026.

**Fichiers prévus**
- Moteur de conseil et scénarios de conduite, serveur et interface.
- Tests unitaires, HTTP et navigateur, documentation.

**Fini quand**
- [x] Conseil adjacent consultatif paramétrable, temporisation, hystérésis, absence de conseil en cas d'incertitude et transitions.
- [x] Scénario de conduite reproductible avec montée et descente, import/export intégral, arrêt/reset et validation atomique.
- [x] Compatibilité des scénarios existants ; aucune écriture véhicule ni validation terrain revendiquée.
- [x] Tests unitaires, HTTP et navigateur exécutés et consignés.

Contrôles locaux : 35 tests Python réussis (5 nouveaux), syntaxe JavaScript OK ; CI Chrome réussie. Inspection visuelle non effectuée.

Fusion : [PR #25](https://github.com/Geekmagfr/Blobora-Automotive/pull/25), 10/12/2026, commit d3568085923d64f3680b9868637d5167ac13eb0d. [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48600284258) réussie.

## CORE-09 et CORE-11 — Diagnostic terrain et modernisation · ☑

PR [#26](https://github.com/Geekmagfr/Blobora-Automotive/pull/26) et [#28](https://github.com/Geekmagfr/Blobora-Automotive/pull/28) fusionnées. Import, partage et export implémentés ; configuration privée exclue du JSON de diagnostic. Qualification CORE-09 sur API 28 [CI](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48611989869). CORE-11 : cible API 36, minimum technique 19 inchangé ; [CI API 28 et 36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48615996942) réussie. APK 0.2 et 0.3 livrés. Vérification interactive des exports, mail, USB, Play Protect et autoradio toujours distincte et non revendiquée.

## LCH-01 — Écran de diagnostic permanent · ☑

PR [#29](https://github.com/Geekmagfr/Blobora-Automotive/pull/29) fusionnée. [CI Android](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48618950504) : compilation/signature, diagnostic partagé, navigation aller-retour sur API 28/36 et présence des actions ; [non-régression](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48618950490) réussie. Export interactif, partage et matériel réel restent à qualifier. Aucun rôle HOME.

## CORE-10 — Contrat et inspection de packs véhicule · ☑

PR [#27](https://github.com/Geekmagfr/Blobora-Automotive/pull/27) fusionnée (04492d357cfcb1185144c857155afa0021e3ed1c). Contrat strict, sections facultatives, lecture bornée, vérification intégrité, séparation privé/partageable, aucune extraction ni activation. [CI après résolution](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48620479105) verte (contrats et navigateur). Installation, signature et qualification sémantique restent hors lot.


## LCH-02 — Socle Launcher et démarrage · ☑

**Branche :** `feature/lch-02-launcher-foundation`  
**Dépend de :** CORE-04 ☑, CORE-05 ☑.

**Fini quand**
- [x] L'application lance un accueil léger après collecte locale des capacités ; les inconnues gardent le profil léger dégradé et aucune fonction coûteuse n'est activée.
- [x] L'accueil ouvre le diagnostic, les paramètres du Launcher et les paramètres Android ; une destination qui échoue affiche une erreur lisible.
- [x] Aucun accès réseau ou véhicule n'est ajouté ; le remplacement de HOME Android reste désactivé.
- [x] Build APK et parcours de navigation qualifiés par la CI sur Android API 28 et 36.
- [x] Les limites sont documentées : tests émulateur seulement, aucun autoradio réel vérifié ; build local non exécuté faute d'Android SDK dans cet environnement.

Fusion : [PR #37](https://github.com/Geekmagfr/Blobora-Automotive/pull/37), 10/12/2026, commit de fusion `acbd22e6f7b9ca0a04b92e26d7250ebca7fd4af2`. [CI Android API 28/36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48661427757) réussie ; [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48662936105) réussi. Aucun essai autoradio ou validation matérielle.


## CLD-01 — Accès privé, identité et rôles · ☑

**Branche :** `docs/cld-01-cloud-access-model`  
**Dépend de :** aucune.

**Fini quand**
- [x] Portal reste l'autorité d'identité ; aucun compte ou mot de passe Cloud parallèle n'est défini.
- [x] L'accès privé exige une permission globale et une appartenance explicite à chaque véhicule ; les rôles Portal seuls ne donnent pas accès aux données.
- [x] Les rôles propriétaire, éditeur et lecteur définissent consultation, édition, import, export, suppression et gestion des membres.
- [x] Le refus par défaut, la révocation, la séparation entre véhicules, les journaux sûrs et les limites techniques sont documentés.
- [x] Les tests d'isolation sont recensés pour les futures routes ; aucune implémentation d'authentification ou de stockage n'est revendiquée par CLD-01.

Fusion : [PR #39](https://github.com/Geekmagfr/Blobora-Automotive/pull/39), 10/12/2026, commit de fusion `c955d75c8b77f655d1e4d6fe1ba24027966318cb`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48665416513) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48665998627) réussies. Le modèle est spécifié ; l'authentification, les contrôles par route et les tests d'isolation restent à implémenter dans les tâches suivantes.


## J2-01 — Contrat de communication Cloud–Companion · ☑

**Branche :** `j2-01-cloud-companion-transport`, `j2-01-cloud-companion-contract-test`  
**Dépend de :** J1 ☑, CLD-01 ☑, CLD-02 ☑.

**Fini quand**
- [x] Options de transport comparées ; HTTPS/JSON de même origine retenu pour le Companion PWA servi par Portal.
- [x] Session Portal réutilisée ; contrôles CSRF, permission par requête, statut HTTP et erreur sémantique J1 documentés.
- [x] Enveloppe versionnée stricte et exemple synthétique validés.
- [x] Test de conformité producteur Cloud synthétique → consommateur Companion synthétique réussi ; CI PR et post-fusion vertes.
- [x] OIDC séparé, WebSocket/SSE et transfert de fichier explicitement différés pour ce parcours.
- [x] Aucune API de production, commande véhicule ou validation matérielle n'est revendiquée.

Fusion : [Automotive PR #54](https://github.com/Geekmagfr/Blobora-Automotive/pull/54), commit `81c9cc94296383b7a294e3dea89ade6740c9e479`, puis [PR #55](https://github.com/Geekmagfr/Blobora-Automotive/pull/55), commit `1b33612b338dce737ad2294cfd585b850f802f6d`. CI PR [#54](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48796411608), post-fusion [#54](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48796711591), CI PR [#55](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48796994496) et post-fusion [#55](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48797238999) réussies. Aucun test sur appareils réels.


## J2-02 — Canal de télécommande du simulateur en ligne · ☑

**Branche :** `j2-02-simulator-control-channel`  
**Dépend de :** J2-01 ☑, CLD-01 ☑, CLD-02 ☑, SIM-01 ☑.

**Fini quand**
- [x] Polling HTTPS/JSON et POST de même origine documentés et comparés à WebSocket/SSE pour le Portal sur hébergement mutualisé.
- [x] Sessions et commandes versionnées, bornées, authentifiées par la session Portal, autorisées au propriétaire, expirables et protégées contre rejeu/conflit.
- [x] Le test synthétique Companion → simulateur → Mode Autoradio valide la commande `setSpeed`, la provenance `SIMULATED`, la déduplication et le rejet d'une révision périmée.
- [x] CI PR et post-fusion vertes.
- [x] Aucune intégration véhicule, commande réelle ou validation matérielle n'est revendiquée.

Fusion : [Automotive PR #57](https://github.com/Geekmagfr/Blobora-Automotive/pull/57), commit `62e8c8360774ba6082ffa10ae55def34e65e7dad`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48798960867) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48799242147) réussies.


## J2-03 — Identité et appairage Launcher–Cloud · ☑

**Branche :** `j2-03-launcher-cloud-pairing`  
**Dépend de :** J2-01 ☑, CLD-01 ☑, CORE-04 ☑, CORE-06 ☑.

**Fini quand**
- [x] Capacités OIDC Portal actuelles comparées au parcours d'autorisation d'appareil RFC 8628 ; la nécessité d'une évolution Portal est explicitée.
- [x] Le modèle choisit un compte, un appareil et un véhicule par consentement explicite ; portée lecture seule, durée de code, renouvellement rotatif et révocation définis.
- [x] Aucun secret APK, compte concurrent, droit d'écriture véhicule ou accès implicite d'administrateur n'est ajouté.
- [x] Schéma strict et fixture synthétique validés ; CI PR et post-fusion vertes.
- [x] La sélection du véhicule n'est pas revendiquée comme preuve d'installation matérielle ; tout accès réel attend J7.1.

Fusion : [Automotive PR #59](https://github.com/Geekmagfr/Blobora-Automotive/pull/59), commit `4429a8666e55ae210aa5356c089ee425245aad5d`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48800708842) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48801054024) réussies.


## J2-04 — Package et transfert de configuration Cloud → Launcher · ☑

**Branche :** `j2-04-config-package-transfer`  
**Dépend de :** J2-01 ☑, J2-03 ☑, CORE-08 ☑.

**Fini quand**
- [x] Le transport HTTPS authentifié et l'import local hors ligne sont motivés pour le même package JSON borné, sans archive.
- [x] Le package v1 et son schéma strict sont versionnés ; seuls les trois raccourcis pris en charge sont acceptés.
- [x] JWS Compact RS256 signe les octets exacts du payload ; une clé privée n'est ni fournie ni conservée dans le dépôt, et les clés publiques sont prévues dans une version de Launcher digne de confiance.
- [x] La limite de 64 KiB, l'absence d'expiration pour permettre l'import hors ligne, l'idempotence, le rejet des révisions anciennes et le rollback explicite sont documentés.
- [x] Le test génère une clé RSA temporaire, vérifie un token signé et confirme qu'une altération réelle des octets du payload invalide la signature ; versions inconnues, champs privés et commandes véhicule sont rejetés par le schéma.
- [x] La CI de PR et post-fusion est verte : validation contrats/fixtures, syntaxe JavaScript et smoke test Chrome.
- [x] Aucun transfert réel, endpoint Portal, gestion de clé, import Android, package réel ou essai matériel n'est revendiqué.

Fusion : [Automotive PR #61](https://github.com/Geekmagfr/Blobora-Automotive/pull/61), commit `da3ff880f25a1936b4acf3343cdde341248d8d8b`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48803382365) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48803638351) réussies.


## J2-05 — Upload opt-in des traces GPX Launcher → Cloud · ☑

**Branche :** `j2-05-trip-gpx-upload`  
**Dépend de :** J2-01 ☑, J2-03 ☑, CLD-01 ☑.

**Fini quand**
- [x] L'upload d'un GPX 1.1 sélectionné après trajet utilise HTTPS et un grant Portal séparé `trip.gpx.upload`, approuvé explicitement et lié à un seul appareil/véhicule ; le rôle actuel `cloud.trajet.importer` est contrôlé à chaque appel.
- [x] Le corps XML, la limite 5 MiB, le maximum d'un track / 100 000 points, les éléments acceptés et le refus DTD/entités/références externes sont définis.
- [x] `Content-Digest` SHA-256 (RFC 9530), UUID d'upload stable, déduplication sur contenu identique et conflit sur contenu modifié sont définis et testés.
- [x] La file hors ligne avec opt-in, bornes et délai, les retries transitoires avec mêmes octets/UUID et les réponses HTTP/erreurs sont définis.
- [x] Les schémas/fixtures synthétiques passent ; la suite CI de PR a exécuté 117 tests, syntaxe JavaScript et smoke test Chrome avec succès. Une assertion de format du digest détectée par revue a été corrigée avant fusion.
- [x] Aucun endpoint Portal, grant/token, parser de production, upload Launcher, trace ou validation véhicule réelle n'est revendiqué.

Fusion : [Automotive PR #63](https://github.com/Geekmagfr/Blobora-Automotive/pull/63), commit `aa812e52ffd5db9940b71dc540f6b7955e093543`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48806575492) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48806835567) réussies.


## SIM-05 — Profils Android et diagnostic · ☑

**Branche :** `sim-05-android-device-profiles`  
**Dépend de :** SIM-01 ☑, CORE-06 ☑, contrat Android Diagnostic v1 ☑.

**Fini quand**
- [x] Les profils Android cohérent, incohérent et inconnu sont sélectionnables dans le simulateur.
- [x] Le profil dérivé anonymisé affiche SDK/API, version déclarée/rapportée/attendue, ABI, RAM, volume total du stockage applicatif, résolution/densité, WebView, OpenGL ES et sondes API.
- [x] L'incohérence de version est signalée sans conclure à une falsification ; les valeurs inconnues restent inconnues.
- [x] Les profils et le rapport imbriqué portent `SIMULATED`; fabricant, modèle et carte sont retirés du profil dérivé.
- [x] Les tests API valident le diagnostic contre Android Diagnostic v1, les sondes d'API et l'indépendance du profil Android vis-à-vis des observations véhicule.
- [x] La CI de PR a validé schémas/fixtures, syntaxe JavaScript et smoke test Chrome ; la CI post-fusion est verte.
- [x] Aucun test de performance ou de compatibilité physique de l'autoradio n'est revendiqué.

Fusion : [Automotive PR #67](https://github.com/Geekmagfr/Blobora-Automotive/pull/67), commit `f45b28b5bae2140c87970a9d46eef1653f736d99`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48848216457) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48848439425) réussies. Le rapport réel brut n'est pas publié. Aucun essai sur autoradio ou véhicule réel.


## BBX-01 — Cadrage matériel et choix de plateforme · ☑

**Dépend de :** CORE-01 à CORE-05 ☑, stratégie véhicule/Vehicle API ☑.

**Fini quand**
- [x] L’adaptateur OBD-II/EOBD commercial en lecture seule est comparé aux voies USB/Bluetooth et à une conception OBD propre ; OBDLink MX+ reste un candidat, pas une sélection ferme.
- [x] Deux offres françaises et leurs prix/déclarations de livraison/stock sont datés du 11/12/2026, avec l’incertitude fournisseur, les frais au panier et les garanties explicités ; aucune commande n’est effectuée.
- [x] Le calculateur Blobbox est distingué de la passerelle : CM5, Jetson Orin Nano Super Developer Kit et carrier conçu par Blobora sont comparés sur fonctions, prix publiés, puissance, cycle de vie, approvisionnement, coûts et risques.
- [x] La sélection ferme est conditionnée aux exigences caméra/IA, puissance, thermique, budget complet et disponibilité régionale ; la conception propre est conditionnée à des besoins mesurés et au chiffrage NRE/validation.
- [x] CI PR #69 et #70 réussies : validation schémas/fixtures, syntaxe JavaScript et smoke Chrome ; CI post-fusion des deux PR réussies.
- [x] Aucun matériel acheté, benchmark, test autoradio ou test véhicule revendiqué ; aucune conception électrique détaillée n’est réalisée.

Fusion : [Automotive PR #69](https://github.com/Geekmagfr/Blobora-Automotive/pull/69), commit `9af6db0fc4e46cebbd98cbc630bf7a9c32013fe3`, puis [PR #70](https://github.com/Geekmagfr/Blobora-Automotive/pull/70), commit `40cf4d24f7bc7f841e88b59dcec7b6d8464a58ca`. [CI PR #69](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48849961850), [CI post-fusion #69](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48850190916), [CI PR #70](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48850973014) et [CI post-fusion #70](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48851179153) réussies.


## SIM-06 — Enregistrement et replay · ☑

**Branche :** `sim-06-recording-replay`  
**Dépend de :** SIM-01 ☑, SIM-02 ☑, SIM-03 ☑, SIM-04 ☑.

**Fini quand**
- [x] Le journal temporel v1 est distinct du format de scénario et ne contient que des changements synthétiques validés.
- [x] Les imports sont stricts et atomiques ; profils, clés, nombre d'entrées, durée, offsets et vitesses de replay sont bornés.
- [x] L'enregistrement et le replay peuvent être arrêtés/réinitialisés sans travail différé résiduel ; les observations reconstruites restent `SIMULATED`.
- [x] Tests Python/API, syntaxe JavaScript et smoke navigateur exécutés par la CI de PR ; un défaut de contrôle de replay trouvé par le premier smoke a été corrigé avant le run vert.
- [x] Aucun enregistrement matériel ni validation autoradio/véhicule réel n'est revendiqué.

Fusion : [Automotive PR #72](https://github.com/Geekmagfr/Blobora-Automotive/pull/72), commit `73f13867570797ade442e2a9a77712820faac239`. [CI PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48854018424) et [CI post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48854233472) réussies (122 tests Python, syntaxe JS, smoke Chrome).


## SIM-07 — Intégration Android Emulator / BlueStacks · ☑

**Branche :** `sim-07-emulator-integration`  
**Dépend de :** SIM-05 ☑, LCH-05 ☑.

**Fini quand**
- [x] La CI construit et installe les APK Diagnostic et Launcher sur Android Emulator API 28 et 36, puis vérifie instrumentation, navigation et export.
- [x] Les résultats sont explicitement qualifiés d'émulation ; ils ne prouvent pas le fonctionnement sur autoradio physique.
- [x] Aucune intégration BlueStacks n'est revendiquée : le parcours vérifié repose sur l'Android Emulator configuré par Android SDK dans GitHub Actions.

Fusion : [Automotive PR #45](https://github.com/Geekmagfr/Blobora-Automotive/pull/45). [CI Android](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48763125492), API 28 et API 36, réussie. Cette preuve préexistante a été auditée pour SIM-07, sans relancer la qualification Android dans la PR de clôture.


## SIM-08 — Simulateur en ligne et télécommande Cloud · ☑

**Branche :** `sim-08-cloud-simulator-conformance` (clôture Automotive)  
**Dépend de :** CLD-04 ☑, J2 périmètre Cloud/Launcher ☑, SIM-06 ☑.

**Fini quand**
- [x] Le simulateur Portal prend en charge des sessions synthétiques privées et pilotables depuis plusieurs clients ; Mode Autoradio et télécommande partagent les snapshots de session.
- [x] Authentification/autorisation, CSRF, réponses privées, validation stricte, TTL, taille, cadence, révisions et déduplication sont couverts par l'implémentation et les tests d'intégration.
- [x] Les PR Portal #147 et #148 ainsi que leurs CI de PR et post-fusion réussissent.
- [x] Les valeurs restent synthétiques ; aucune connexion OBD-II, CAN/VAN, publication réelle, installation sur téléphone/autoradio ou validation véhicule n'est revendiquée.

Livraison fonctionnelle : [Portal PR #147](https://github.com/Geekmagfr/Blobora-Portal/pull/147), commit `8bf01bb2091ab7be9cd228f7b345786699b88d99` ; limites et critères : [Portal PR #148](https://github.com/Geekmagfr/Blobora-Portal/pull/148), commit `78be753c62b7a08dce782ee9717b550d28f83e65`. [CI PR #147](https://github.com/Geekmagfr/Blobora-Portal/actions/runs/48823559327), [CI post-fusion #147](https://github.com/Geekmagfr/Blobora-Portal/actions/runs/48826531543), [CI PR #148](https://github.com/Geekmagfr/Blobora-Portal/actions/runs/48827654315) et [CI post-fusion #148](https://github.com/Geekmagfr/Blobora-Portal/actions/runs/48830418686) réussies. Les runs post-fusion cités correspondent aux commits fusionnés sur `main` ; les tests multi-clients sont automatisés, aucun second appareil physique n'a été testé.


## LCH-08 — Estimation du rapport et widget consultatif (ID-12) · ☑

**Branche :** `lch-08-gear-advisor`

**Dépend de :** LCH-03 ☑, CORE-03 ☑, SIM-10 ☑. LCH-06/J7 reste indépendant ; aucun raccordement véhicule n’est inclus.

**Fini quand**
- [x] Le moteur Kotlin pur et le simulateur Python respectent des vecteurs synthétiques communs pour les cas positifs et négatifs, temporisation et hystérésis.
- [x] Les entrées invalides, périmées, incohérentes, non fraîches ou d’origine inconnue, ainsi que l’incertitude, le changement de rapport, le freinage ou les conditions non admissibles, ne produisent aucun conseil.
- [x] Le widget est facultatif, désactivé par défaut et conserve un état « indisponible » explicite sans source véhicule qualifiée ; l’activation ne crée pas de source de données.
- [x] Aucun accès de lecture ou d’écriture au véhicule, aucune commande véhicule et aucun conseil de conduite ne sont ajoutés.
- [x] Le scénario du réglage et de l’état du widget passe sur Android Emulator API 28 et 36 ; le contrôle de contrat PR #83 est vert.
- [x] La [PR #83](https://github.com/Geekmagfr/Blobora-Automotive/pull/83) est fusionnée ; tête de code qualifiée `d08367b69b56ff70a2bd5cee339957d72b942f87`.
- [x] Aucun téléphone physique, autoradio, véhicule ou matériel OBD n’a été testé ; aucune calibration ni validation routière n’est revendiquée.

CI PR : [Vehicle API contract #193](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48918463313) et [Android Emulator API 28/36 #57](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48918463289), tous deux verts. Les tests Python ciblés et les vecteurs Kotlin sont aussi exécutés dans le workflow Android. La qualification ne constitue pas une preuve matérielle.

## LCH-10 — Préférences de thème clair/sombre · ☑

**Branche :** lch-theme-options  
**Dépend de :** LCH-03 ☑, LCH-05 ☑.

**Fini quand**
- [x] Les choix manuel clair, manuel sombre et automatique sont proposés et conservés dans les préférences Launcher.
- [x] Le mode solaire calcule localement le lever/coucher, utilise une position approximative facultative enregistrée sur l’appareil et explique le repli par fuseau horaire ; aucun service météo ou réseau n’est appelé.
- [x] Les transitions mettent à jour l’accueil ; le décalage d’heure UTC relevé en revue a été corrigé.
- [x] Le choix phares est exposé et son état est expliqué ; sans observation véhicule vehicle.lights.lowBeam, il suit le calcul solaire.
- [x] La checklist fonctionnelle du Launcher est ajoutée dans [FEATURE_CHECKLIST.md](docs/components/launcher/FEATURE_CHECKLIST.md).
- [x] CI PR #76 : validate-contract et qualifications Android API 28/36 vertes sur le commit 053a0d40cdf77637864e4e2da9a6e59b68a0484a.
- [x] CI post-fusion : validate-contract vert sur le commit de fusion ; aucun test Android post-fusion distinct n’a été nécessaire/rapporté.
- [x] Aucun essai autoradio ou véhicule réel n’est revendiqué ; le signal de phares réel reste dépendant d’une future source Vehicle API.

Fusion : [Automotive PR #76](https://github.com/Geekmagfr/Blobora-Automotive/pull/76), commit 990862e34717def2c4eaf3c0a27d4116e93258b7. [CI Android PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48875871937) : API 28/36 vertes ; [CI contract PR](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48875872108) et [CI contract post-fusion](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48880166207) vertes. Aucun matériel testé.

## CMP-01 — Socle web responsive · ☑

**Branche :** `cmp-01-companion-shell`
**Dépend de :** aucune.

**Fini quand**
- [x] Une coquille locale présente Accueil, Véhicule et Réglages, avec état sans véhicule/données et route inconnue.
- [x] La mise en page s’adapte aux vues larges et étroites ; les liens sont utilisables au clavier, le lien d’accès au contenu ne perturbe pas le routeur et le titre d’erreur reçoit le focus.
- [x] Aucune valeur véhicule fictive, API, ressource distante, compte, PWA ou donnée persistée n’est ajoutée.
- [x] `node --check`, parseur HTML standard Python, contrôle de patch et revue Safari exécutés ; vues principales, route inconnue et lien clavier contrôlés.
- [x] CI PR [#197](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48954203162) et post-fusion [#198](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48954379321) réussies.
- [x] [PR #84](https://github.com/Geekmagfr/Blobora-Automotive/pull/84) fusionnée, commit `cd9b50cf8fa7f7342c1541f560ec23551acd0ca7`.
- [x] Aucun test sur téléphone réel, autoradio, véhicule ou hardware n’est revendiqué ; aucune PWA ni connexion Cloud n’est livrée.

## CMP-02 — Parcours d’installation PWA · ☑

**Dépend de :** CMP-01 ☑.

**Fini quand**
- [x] Le manifeste et les icônes PWA existent aux tailles attendues ; le démarrage autonome et les métadonnées iOS sont déclarés.
- [x] Le service worker ne conserve que la coquille et les ressources statiques, permet l’ouverture hors ligne après première visite et ne met en cache aucune API.
- [x] L’invitation comprend « Installer » et « Rappeler plus tard » ; le report est de sept jours, le refus durable empêche les relances et l’aide reste accessible dans Réglages.
- [x] Les parcours natif et de repli Android/iOS/générique ont un test navigateur Chrome ; manifeste, icônes, états différés/refusés et absence de cache API sont vérifiés.
- [x] Revue Safari desktop : invitation, report, accès à l’aide, repli sans invite native et dialogue accessible contrôlés. Aucun téléphone physique testé.
- [x] CI PR [#201](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48957023554) et post-fusion [#202](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48957139598) vertes ; smoke Chrome du simulateur et du Companion PWA inclus.
- [x] [PR #86](https://github.com/Geekmagfr/Blobora-Automotive/pull/86) fusionnée, commit `7aba92965d57690c97cafc8c9b36bd979d959b2d`.
- [x] La PWA n’ajoute ni identité, ni session, ni données véhicule ; aucun test sur téléphone réel, autoradio ou véhicule n’est revendiqué.

## LCH-12 — Dispositions d’accueil et bibliothèque d’applications · ☑

**Dépend de :** LCH-03 ☑, LCH-05 ☑, LCH-11 ☑.

**Fini quand**
- [x] Les trois dispositions sont intégrées au Launcher Android et le réglage de 2 à 5 lignes est conservé localement.
- [x] La bibliothèque repose sur les activités Android `MAIN`/`LAUNCHER` visibles ; la CI ouvre Blobora Diagnostic depuis la grille. Aucun inventaire global n’est demandé.
- [x] Le volet Bibliothèque CSS s’ouvre et se ferme sur API 36, sans JavaScript ni réseau ; API 28 conserve une liste native accessible et le lancement est qualifié.
- [x] La CI règle quatre lignes et vérifie leur rendu au retour à l’accueil sur API 28/36. Le nombre de lignes est accessible à l’écran.
- [x] Le panneau Véhicule est présent ; son ouverture/fermeture n’a pas été vérifiée séparément par interaction automatisée.
- [x] CI PR #80 : [contrat véhicule](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48893657743) et [Android API 28/36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48893657750) vertes. CI PR #81 : [contrat véhicule](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48900062819) et [Android API 28/36](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48900062851) vertes.
- [x] La [PR #80](https://github.com/Geekmagfr/Blobora-Automotive/pull/80) est fusionnée avec le commit `70c970772cc1d6b3c772fa8473684b14024c44db` ; la [PR #81](https://github.com/Geekmagfr/Blobora-Automotive/pull/81) avec le commit `10656ca2fc05dd8a74db22baaea2c02c95c0920d`. Le [contrôle contrat post-fusion #81](https://github.com/Geekmagfr/Blobora-Automotive/actions/runs/48901429493) est vert ; aucun run Android post-fusion distinct n’est revendiqué.
- [x] Aucun appareil Android physique, autoradio ou véhicule réel n’a été testé ; cette validation matérielle reste à planifier.

## LCH-21 — Sélecteur de widgets lisible et filtrable · ☑

**Demande :** Eric, 14/12/2026. **Dépend de :** LCH-13, LCH-16 ☑, LCH-17 ☑.

**Fini quand**
- [x] Aucune tuile n’affiche « Ajouter un widget » ; seule la ligne « Déjà sur ce bureau » apparaît, quand elle s’applique.
- [x] Le volet occupe 96 % de la largeur et de la hauteur (768×461 en 800×480, 1536×864 en 1600×900) ; toutes les tuiles ont la largeur du libellé le plus long, en français et en anglais ; 3 colonnes en 800×480, 6 en 1600×900.
- [x] Les catégories filtrent les widgets, affichent leur nombre, masquent la catégorie vide « Divers » et rouvrent sur le dernier filtre.
- [x] Grisage des widgets trop grands : sans objet pour les widgets actuels, l’OEL et le vu-mètre se réduisent dans toute zone (mesuré le 14/12/2026) ; reporté à LCH-22 (taille minimale des widgets Android).
- [x] Revue dans le navigateur intégré en 800×480, 800×600 et 1600×900, à la souris et au clavier ; aucune erreur console. Les appuis longs ont été simulés par événements de pointeur ; aucun écran tactile réel.
- [x] Sélecteur reporté dans la copie Portal par CLD-23 ([Portal PR #183](https://github.com/Geekmagfr/Blobora-Portal/pull/183), commit `42e72b7`, CI PHP 8.2/8.4 verte), dernière reprise Automotive → Portal (ADR-0018).
- [x] [PR #99](https://github.com/Geekmagfr/Blobora-Automotive/pull/99) fusionnée (commit `d5783e3`) ; aucun test automatisé ne couvre la maquette. Aucun appareil Android, autoradio ni véhicule testé.

## LCH-24 — Adaptation Android à la maquette Launcher Cloud · ☑

**Demande :** Eric, 14/12/2026 ; clôture demandée par Eric le 15/12/2026. **Dépend de :** LCH-13, LCH-21 ☑, LCH-23.

**Fini quand**
- [x] L’adaptation Android reprend la composition, la palette, les widgets et la hiérarchie de la référence Cloud. Clôture sur décision d’Eric ; aucune capture 16:9 ou 800×480 de l’APK n’est archivée.
- [x] Le WebView (API 36) ou le fallback natif (API 28) remplit l’écran en mode immersif ; la CI contrôle ses limites et l’absence de rangée native hors cadre.
- [x] Bureaux, six formats de grille et widgets suivent l’état local et sont persistés sur l’appareil. La CI vérifie la présence des choix de grille, pas chaque déplacement de widget.
- [x] Les valeurs véhicule absentes restent inconnues (« — ») ; aucun état du simulateur web n’est injecté dans l’APK.
- [x] Applications installées, raccourcis et réglages restent fonctionnels ; les vues OEL et vu-mètre ne sont pas affichées hors des cellules. Leur intégration dans les cellules n’est pas livrée : elle reste suivie par LCH-16 et LCH-17.
- [x] Aucun JavaScript, réseau ni pont natif ajouté au WebView ; repli accessible API 28 conservé.
- [x] [PR #103](https://github.com/Geekmagfr/Blobora-Automotive/pull/103) (`9b29adb`) et [PR #106](https://github.com/Geekmagfr/Blobora-Automotive/pull/106) (`2bc5c64`) fusionnées ; CI `validate-contract` et Android API 28/36 vertes. Aucun autoradio testé.

## LCH-18 — Launcher écran d’accueil Android · ☑

**Demande :** Eric, 13/12/2026 et 15/12/2026 ; fusion validée par Eric le 15/12/2026. **Dépend de :** LCH-02 ☑, LCH-12 ☑.

**Fini quand**
- [x] En émulation API 28 et 36, le Launcher est proposé comme application d’accueil et peut être choisi.
- [x] Il s’affiche après le redémarrage de l’émulateur et revient au premier plan par la touche Accueil depuis une autre application.
- [x] La touche Retour ne quitte jamais l’accueil ; elle ferme la bibliothèque d’applications quand elle est ouverte (API 36).
- [x] Les Paramètres indiquent l’accueil Android actuel et ouvrent le réglage Android correspondant.
- [x] L’arrêt forcé du moteur web ne ferme pas le Launcher : l’accueil est reconstruit (API 36) ; au-delà de trois arrêts en cinq minutes, l’écran natif reste affiché avec « Relancer l’interface » (budget qualifié sur JVM).
- [x] Aucun accès réseau ou véhicule ajouté ; documentation à jour. Validation sur autoradio réel à documenter séparément.
- [x] [PR #110](https://github.com/Geekmagfr/Blobora-Automotive/pull/110) fusionnée (`11610f6`) ; CI `validate-contract` et Android API 28/36 vertes. Essai manuel d’Eric : « Test ok », appareil non précisé. Aucun essai sur autoradio documenté.

## LCH-19 — Écran de démarrage natif · ☑

**Demande :** Eric, 13/12/2026 et 15/12/2026 ; fusion validée par Eric le 15/12/2026. **Dépend de :** LCH-18 ☑, LCH-10 ☑.

**Fini quand**
- [x] En émulation API 28/36, aucune image blanche n’est relevée entre le lancement et l’accueil ; le fond suit le thème clair ou sombre. Des teintes intermédiaires, d’origine non vérifiée, apparaissent en émulation pendant le passage depuis l’application précédente ; transition jugée à l’œil et validée par Eric (« Test ok », 15/12/2026).
- [x] Le logo est net et sans fond rectangulaire sur les deux thèmes ; logo choisi, illisible ou absent traités.
- [x] Chaque sûreté est vérifiée : toucher, délai de 10 s, arrêt du moteur web (API 36), écran natif (API 28).
- [x] Le journal local contient les étapes, la durée et la raison de fin.
- [x] Un logo importé depuis les Paramètres est conservé sans perte et affiché au démarrage suivant. Affichage qualifié en CI avec un fichier déposé directement ; sélecteur de fichiers vérifié par Eric (« Test ok », 15/12/2026).
- [x] Documentation à jour ; durées sur autoradio réel relevées dans LCH-07.
- [x] [PR #111](https://github.com/Geekmagfr/Blobora-Automotive/pull/111) fusionnée (`824978c`) ; CI `validate-contract` et Android API 28/36 vertes. Essai manuel d’Eric : « Test ok », appareil non précisé. Aucun essai sur autoradio documenté.
- Non livré : choix automatique du logo selon le véhicule, suivi par HOME-09.
