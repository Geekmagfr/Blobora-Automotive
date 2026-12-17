# Changelog — Blobora Automotive

Les changements notables du projet sont consignés ici. Les dates correspondent à la date réelle de réalisation ou de validation, pas à une date prévisionnelle.

## Non publié

- **LCH-37 — Validation visuelle Origin** (17/12/2026, en cours) : aperçu local du HTML/CSS Android avec rechargement automatique, clair/sombre, 800×480 et 1280×720 ; tests Python ciblés et captures d'accueil prévues dans la qualification Android CI. Installation Mac et contrôle navigateur/émulateur non effectués. Pas de modification des thèmes ni de l'APK.

- **LCH-36 Open Headunit dans le Launcher Android** (17/12/2026) : révision amont `6eef519f4c9bcc4ee7b18807fd2f421b5e70eb53` intégrée sous AGPL-3.0 au même APK. La projection reçoit une barre latérale Blobora bleu/blanc : pompe ouvrant une saisie locale de plein au-dessus du miroir, et clé ouvrant Personnaliser, Véhicule, Paramètres et Infos autoradio. L’écran de projection et le prototype web ont les mêmes points d’entrée ; Retour ferme d’abord le volet. La langue reprend celle du Launcher/système, avec choix élargi conservé dans l’assistant de configuration. Vérification Android et validation physique non réalisées pour cette extension ; appairage et projection sans fil restent à qualifier, ainsi que l’inventaire des licences transitives avant distribution.

- **Extension VAN et commandes au volant (16/12/2026)** : le Launcher accepte les champs JSON VanLiveConnect des familles véhicule, afficheur, équipements, radio/CD et compteur/COM2000 (`0xE24`, `0x9C4`, `0x8C4`, `0x524`, `0x554`, `0x984`, `0x4D4`, `0x5E4`, `0x4EC`, `0x8EC`, `0x8D4`, `0x744`, `0x8FC`, `0x450`) dans « Mon véhicule » ; VIN masqué. `0x9C4` expose les appuis/relâchements suivant, précédent, source, volume ± et molette comme événements locaux. Les sept décodeurs VAN existants sont conservés. Aucun transport USB/réseau ni émission sur le bus ; compatibilité 307 à qualifier.

- **J9 — Synchronisation résiliente autoradio / Auto Cloud (cadrage, 16/12/2026)** : adaptation du document transmis par Eric dans [la spécification transversale](docs/LAUNCHER_CLOUD_SYNC.md) et ajout aux roadmaps. Conserve les contrats J2 et la séparation des données réelles/synthétiques ; outbox, push/pull, route IP/relais optionnel, conflits, sécurité et recette de coupure documentés. Aucune implémentation, modification du sprint, qualification matérielle ni nouvelle dépendance.

- **LCH-35 en cours** (16/12/2026) : widget facultatif « Coût du trajet » dans la maquette Launcher. Estimation depuis la distance et la consommation mesurée ou configurée, tarif issu du dernier plein complet, compteur et options propres à chaque instance ; devise autre qu’EUR avec taux saisi. Aucun bus réel connecté.

- **LCH-34 en cours** (16/12/2026) : icône pompe à essence et panneau « Historique des pleins et coûts » dans le prototype web. Saisie et correction locales, filtres par dates/véhicule/énergie, totaux et évolution mensuelle, kilométrage prérempli quand disponible, position GPS conservée sans affichage et ligne incomplète sur remontée stable du niveau synthétique. Aucun bus réel connecté.

- **LCH-28 en revue** (15/12/2026) : le diagnostic de l’autoradio reprend le thème clair/sombre et les surfaces du Launcher. Champ, boutons, état désactivé et sections adaptés aux écrans étroits ; aucun changement de rapport, sonde, permission ou partage. Captures de qualification Android prévues, aucun matériel testé.

- **LCH-27 en revue** (15/12/2026) : « Ordinateur de bord de l’application véhicule ». Vous montrez une fois la page à lire, vous confirmez le sens de chaque valeur, puis le Launcher la relit au démarrage et toutes les 15 minutes, seulement quand il est affiché. Service d’accessibilité facultatif, limité à l’application choisie et à la fenêtre des portes TopWay. Android 7 minimum. Aucun essai avec une vraie application de boîtier CAN.

- **LCH-26 en revue** (15/12/2026) : « Apprendre ma voiture » guide l’ouverture puis la fermeture de chaque porte, du coffre, du capot, la marche arrière et les feux, et retient les valeurs de l’autoradio qui suivent. « Ordinateur de bord sans application » retrouve les nombres recopiés du tableau de bord ; une valeur n’est affichée qu’une fois confirmée. Menus et états dans « Mon véhicule ». Données conservées sur l’autoradio. Aucun essai dans une voiture.

- **LCH-25 en revue** (15/12/2026), extension VAN demandée le 16/12/2026 : le Launcher lit, en lecture seule, ce que le boîtier CAN et l’autoradio ont déjà décodé (propriétés système, service FYT, classe TopWay, diffusions des applications véhicule, journal si autorisé). Vitesse, régime, carburant, température extérieure, kilométrage et ouvrants s’affichent sur l’accueil et dans « Mon véhicule », avec leur source ; une valeur absente ou périmée reste inconnue. Les décodeurs VanLiveConnect traitent les IDEN `0x8A4`, `0x564`, `0x664`, `0x4FC`, `0x464`, `0x4DC` et `0x824`, climatisation incluse ; Radio et Navigation sont écartées. Le transport passif doit fournir l’IDEN et un payload CRC-validé. Codes non qualifiés sur 307 ; aucun autoradio ni véhicule testé. ADR-0019. LCH-26 et LCH-27 (apprentissages) planifiées.

- **Documentation commandes au volant de la 307** (15/12/2026) : nouveau document `docs/hardware/peugeot-307-commandes-au-volant.md`. Boîtiers du commerce pour la 307 VAN (Connects2 `CTSPG006.2` + `CTMULTILEAD.2`, alternative KARAA `SW1PSAV`) avec liens revendeurs, câblage `KEY1`/`KEY2`/`GND` sur l'autoradio `ac8257` et apprentissage ; limites (aucune donnée VAN transmise) ; faisceau du boîtier comme point de piquage d'une carte VAN ; remplacement par une carte ESP32 (USB vers le Launcher ou sortie résistive émulée) et gestion de l'après-contact. Renvois ajoutés dans le guide du bus VAN, J7.1, le profil 307, le récepteur passif et ID-05. Documentation seule ; aucun matériel acheté ni testé.

- **LCH-18 et LCH-19 terminées** (15/12/2026) : fusion des PR #110 et #111 validée par Eric. Launcher 13/24 ; critères archivés. Le choix automatique du logo selon le véhicule reste à livrer (HOME-09), la veille et le réveil relèvent de LCH-20. Documentation seule.

- **LCH-19 en revue** (15/12/2026) : écran de démarrage natif, affiché dès la première image avec le logo et l’étape réelle en cours, au fond du thème choisi. Il disparaît à la première image de l’accueil, au toucher, si le moteur web s’arrête ou après 10 s. Les Paramètres permettent de choisir un logo et affichent la durée du dernier démarrage, notée dans un journal local. Le diagnostic ne retarde plus l’affichage. Aucun autoradio testé.

- **LCH-18 en revue** (15/12/2026) : le Launcher peut être choisi comme écran d’accueil Android et s’affiche alors au démarrage. Les Paramètres indiquent l’accueil actuel et ouvrent le réglage Android. La touche Accueil ramène au tableau de bord, la touche Retour ne quitte plus l’accueil. Le changement de minute ne referme plus la bibliothèque ouverte. Si le moteur web s’arrête, l’accueil est reconstruit, trois fois au plus en cinq minutes, puis l’écran natif reste disponible. Aucune permission ajoutée ; aucun autoradio testé.

- **LCH-24 terminée** (15/12/2026) : clôture demandée par Eric après fusion des PR #103 et #106. Launcher 11/24 ; critères archivés. L’intégration des vues OEL et vu-mètre dans les cellules reste suivie par LCH-16 et LCH-17. Documentation seule.

- **LCH-24 en revue** (14/12/2026) : adaptation Android de l’accueil à la maquette Launcher référencée dans Auto Cloud. Bureaux, six grilles et widgets sont stockés localement ; édition native, valeurs véhicule inconnues sans source. L’accueil passe en immersif plein écran ; l’ancienne rangée noire OEL/vu-mètre hors-cadre est retirée. Le sélecteur reprend les catégories Cloud sans activer de JavaScript ni de réseau dans le WebView. Intégration de ces vues audio dans les cellules et revue visuelle Android à terminer.
- **Fiche 307 1.6 HDi : phases I et II** (14/12/2026) : comparatif transmis par Eric ajouté (mécanique et étagement BE4R/5L identiques, différences de dépollution, d'EGR et de multiplexage VAN/CAN puis Full CAN, MCP6 en phase II seulement). Le point « phase I / phase II » devient une indication documentaire ; renvoi depuis l'hypothèse réseau du profil 307. Documentation seule.
- **Fiche technique Peugeot 307 1.6 HDi** (14/12/2026) : caractéristiques constructeur transmises par Eric (moteurs DV6 90/110 ch, boîte BE4R/5L, pont 19 × 72, développements et vitesses par rapport aux régimes repères), intégrées comme données `documented` pour le futur pack véhicule et le simulateur. Points à vérifier relevés (source phase II pour une voiture phase I, note de vitesse maximale, circonférences). Renvois depuis le profil 307, les idées ID-11/12/13 et les index. Documentation seule ; simulateur inchangé.

- **LCH-21 terminée** (14/12/2026) : sélecteur de widgets fusionné (PR #99) et reporté dans la maquette de référence Portal par CLD-23 (Portal PR #183, Cloud 0.8.0). LCH-21 et WID-11 passent à ☑, Launcher 10/23 ; critères archivés. Documentation seule.

- **LCH-23 en revue** (14/12/2026) : widget Voiture reporté de Portal (CLD-21, CLD-22) dans la maquette locale du Launcher, conformément à ADR-0018. Import local d’un pack de vues WebP depuis le volet Véhicule, conservé dans IndexedDB ; widget « Voiture » dans la catégorie Identité du sélecteur. La voiture s’oriente selon la vitesse synthétique (arrière en roulant, profil à l’arrêt, tap pour figer, double-tap pour déplacer) ; dans un widget large, elle se range à gauche en roulant et le compteur de vitesse apparaît à droite ; elle n’est jamais tronquée. Test navigateur `tests/browser/launcher-car-widget.mjs` ajouté à la CI (pack synthétique). Revue navigateur en 800×480 et 1280×720 ; aucun test autoradio, aucun changement Android natif.

- **Maquette de référence dans Portal** (14/12/2026, ADR-0018) : décision d’Eric, la référence visuelle de l’écran du Launcher est la copie Portal du Mode Autoradio. Les évolutions visuelles partent de Portal ; la synchronisation va de Portal vers Automotive, jamais l’inverse. Les exigences fonctionnelles restent ici. `UI_SOURCE_OF_TRUTH.md`, checklist, roadmap, sprint et README de la maquette alignés. Documentation seule.

- **LCH-21 en cours** (14/12/2026) : sélecteur de widgets de la maquette refait. Fenêtre à 96 % de l’écran, catégories filtrantes (Tous, Données véhicule, Identité, Audio, Divers, Android) avec compteurs et dernier filtre mémorisé, tuiles de même largeur calée sur le nom le plus long, grille à colonnes automatiques et vignettes. La mention répétée « Ajouter un widget » est remplacée par l’état « Déjà sur ce bureau » quand il s’applique. Revue navigateur en 800×480, 800×600 et 1600×900, en français et en anglais ; aucun test autoradio.

- **Planification du sélecteur de widgets** (14/12/2026) : ajout de LCH-21 (sélecteur lisible et filtrable : volet à 96 %, tuiles de même largeur sur plusieurs colonnes, catégories, suppression de la mention répétée « Ajouter un widget ») et LCH-22 (widgets natifs Android dans un filtre dédié) dans un nouveau jalon LCH-J11 ; WID-11 et WID-12 ajoutés à la checklist. Documentation seule.

- **Planification de l'accueil Android** (13/12/2026) : ajout de LCH-18 (Launcher écran d'accueil Android), LCH-19 (écran de démarrage natif, sans pont ni JavaScript) et LCH-20 (veille, réveil et écran noir) dans un nouveau jalon LCH-J10 ; HOME-13 ajouté à la checklist. Format des logos fixé pour LCH-19 : SVG en original, WebP sans perte de 2048 px avec transparence lu par le Launcher, même fichier pour l'écran de démarrage et les widgets. La roadmap et la README ne présentent plus « ne remplace pas l'accueil Android » comme un choix durable. Documentation seule.


- **Marche arrière de la 307 et état de conduite du simulateur** (14/12/2026, accompagne Portal CLD-24, PR #185) :
  - la fiche 307 1.6 HDi reçoit la marche arrière BE4R/5L : rapport non synchronisé, pignons 12 × 31 × 40, 9,17 km/h à 1 000 tr/min, vitesses aux régimes repères, coupure théorique à 44 km/h ;
  - elle décrit aussi les règles appliquées par le simulateur Auto Cloud ;
  - le contrat `simulator-control` v1 gagne, sans rupture, la commande `setDrive` et les champs facultatifs `gear`, `gearMode` et `driveStatus` ; le régime peut valoir `null` (inconnu) ;
  - tests de contrat étendus.

- **LCH-17 en cours** (13/12/2026) : widget vu-mètre stéréo à aiguilles, deux cadrans rétro ambrés G/D au format 4:1 à côté du widget OEL. Vraie stéréo par capture de la lecture audio sur Android 10+ après accord, repli Visualizer mono signalé ailleurs, état « inactif » sans autorisation. Niveaux calculés en mémoire, aucun son enregistré ni transmis. Modèle Kotlin pur qualifié sur JVM en CI. La maquette web propose le même widget, animé par les vrais niveaux gauche/droite de son lecteur audio. Le 0 VU est calé sur −12 dBFS pour la musique actuelle. Aucun appareil physique ni autoradio testé.

- **Documentation bus VAN de la 307** (13/12/2026) : guide débutant et technique du bus VAN (architecture AEE2001, couche physique, trames, chaîne matérielle, connecteurs, protocoles internes, commandes au volant, alimentation) avec schémas Mermaid ; étude d'un récepteur VAN passif comparant VanLiveConnect/VanBus et PSAVanCanBridge ; glossaire des sigles avec équivalents français ; audit open source complété (VanBus, VanLiveConnect, esp32_rmt_van_rx). Aucun matériel acheté ni testé.

- **LCH-16 / ID-17 en cours** : widget Android Pioneer OEL 4:1 et ses 83 clips hors ligne. Le clip courant boucle ; le tap/clic bref passe au suivant, le bouton « Choisir » apparaît au survol souris ou au double tap tactile, et les sélecteurs web et natif filtrent par catégorie avec recherche. Décodage Kotlin natif adapté aux dimensions variables. CI Android à effectuer ; licence des clips non déterminée ; aucun matériel testé.

- **LCH-11 livré** (Automotive PR #78, commit `53ae667`) : prototype navigateur de l’accueil et de la bibliothèque, avec trois dispositions, volets, lignes réglables et options d’apparence en aperçu. CI contract et Android API 28/36, puis contract post-fusion vertes ; revue visuelle 16:9 et 800×480. Aucune intégration Android ou qualification matérielle.

- **LCH-10 livré** (Automotive PR #76) : thèmes clair/sombre manuels et automatiques selon le soleil, checklist fonctionnelle complète des attentes connues du Launcher. CI PR Android API 28/36 et contract vertes, contrôle post-fusion contract vert ; aucun test sur autoradio réel. Le mode phares reste en repli solaire tant que la source Vehicle API n’est pas branchée.

- **SIM-08 et CLD-04 clôturés** : simulateur Cloud Portal multi-appareils, authentifié et limité, vérifié par tests d'intégration. CI PR/post-fusion Portal #147/#148 vertes. Données exclusivement synthétiques ; aucun matériel ou déploiement public qualifié.


- **SIM-07 clôturé** : CI Android Emulator API 28/36 existante (PR #45) archivée comme preuve d'émulation. BlueStacks et autoradio physique non testés.


- **SIM-06 livré** (Automotive PR #72) : journal synthétique versionné, capture/replay temporisés avec validation stricte et import atomique. CI PR/post-fusion verte ; aucun essai matériel.


- **SIM-05 livré** (Automotive PR #67) : profils Android cohérent, incohérent et inconnu dans le simulateur, avec diagnostic d'autoradio anonymisé ; tests API/contrat, JavaScript et smoke Chrome réussis. CI PR et post-fusion vertes. Aucune qualification matérielle.

- **BBX-01 livré** (Automotive PR #69/#70) : offres OBD-II françaises datées et présélection documentaire CM5 / Jetson Orin Nano Super / carrier Blobora, sans achat ni test matériel ; choix calculateur laissé ouvert faute d’exigences caméra/IA et de devis locaux confirmés. CI PR et post-fusion vertes.

- **J1 clôturé** : contrats sémantiques Vehicle API et erreurs partagées, identité/permissions et flux logiques documentés, parcours simulé conforme simulateur → Data Hub validé en mémoire. CI PR et post-fusion vertes.


- **J2-01 livré** (Automotive PR #54/#55) : contrat Cloud–Companion v1 en HTTPS/JSON de même origine, avec session Portal, tests de schéma et échange synthétique producteur–consommateur ; CI PR et post-fusion vertes.
- **J2-02 livré** (Automotive PR #57) : canal HTTPS/JSON de télécommande du simulateur, snapshots SIMULATED, révisions et déduplication ; tests deux clients et CI PR/post-fusion vertes. Aucune commande véhicule.
- **J2-03 livré** (Automotive PR #59) : appairage Launcher–Cloud défini par OAuth Device Authorization, consentement Portal, lecture seule et révocation ; CI PR/post-fusion vertes. Évolution Portal et preuve véhicule J7.1 nécessaires avant données réelles.
- **J2-04 livré** (Automotive PR #61, commit `da3ff88`) : contrat du package Launcher v1 en JWS Compact RS256, limité aux raccourcis supportés ; CI PR et post-fusion vertes. Les transferts Portal/Android restent à implémenter.


- **J2-05 livré** (Automotive PR #63, commit `aa812e5`) : upload opt-in de GPX Launcher → Cloud, grant distinct, Content-Digest SHA-256, bornes XML, file hors ligne et idempotence. CI PR/post-fusion vertes (117 tests, syntaxe JS, smoke Chrome).
- **J2 périmètre Cloud/Launcher clôturé** : J2-01 à J2-05 livrent les contrats nécessaires au simulateur synthétique multi-appareils ; le transport véhicule local est explicitement différé vers BBX-01/03/04.
- **Passerelle véhicule documentée** : OBD-II/EOBD standard en lecture seule avec adaptateur commercial traçable prioritaire ; PSAVanCanBridge reste soumis à audit sécurité, révision, approvisionnement et banc. La conception propre est une option à étudier, sans décision d'achat ou de fabrication. Voir `docs/hardware/vehicle-gateway-plan.md`.
- **CLD-04 débloqué** : peut implémenter le simulateur en ligne sur les contrats J2 existants, avec données exclusivement synthétiques.

- **J1-01 livré** (Automotive PR #50) : contrat d'événement sémantique et vérification sans transport de l'ingestion simulateur → Data Hub ; 97 tests locaux, CI PR et post-fusion vertes.

- **SIM-03 livré** (Automotive PR #48) : conformité Vehicle API v1 des observations et événements du simulateur documentée ; CI PR et post-fusion vertes. Aucun schéma événementiel autonome ni transport ajouté.
- **CLD-02 livré** : module Auto Cloud fusionné dans Portal et première maquette vérifiée visuellement ; aucun accès aux données véhicule n'est ajouté.
- **LCH-03 livré** (PR #43) : UI HTML/CSS locale commune intégrée au Launcher, liens natifs contrôlés et écran de compatibilité accessible sur Android 9 ; CI API 28/36 et contract verte.
- **LCH-04 livré** (PR #44) : tableau de bord, états véhicule explicitement indisponibles et actions rapides visibles sur écran compact ; CI API 28/36 et contract verte.
- **LCH-05 livré** (PR #45) : ordre local des raccourcis intégrés personnalisable, tabulation alignée sur l’ordre affiché et lancement protégé ; CI API 28/36 et contract verte.
- **CLD-03 livré** (Portal PR #144) : UI commune LCH-03 dans le Mode Autoradio, retour portail et valeurs véhicule indisponibles ; CI Portal et revue visuelle locale Safari réussies. Les commandes du navigateur restent visibles dans Safari.
- **CLD-04 planifié, bloqué par J2** : la télécommande multi-appareils attend les contrats de communication sécurisée.

- Mise en place du pilotage par roadmaps de composants et d'une roadmap maître.
- Ajout du sprint courant, de la boîte à idées et des instructions communes pour les assistants IA.
- Aucune fonctionnalité applicative n'est déclarée livrée par cette réorganisation.

- CORE-01 : premier contrat d'observation Vehicle API v1 proposé avec schéma, fixtures synthétiques et tests ciblés ; aucune intégration matérielle.

- CORE-01 : PR #15 fusionnée après CI verte sous Node.js 24.
- SIM-01 : banc local manuel proposé, compteurs analogiques/numériques, observations synthétiques et scénario minimal import/export.

- SIM-01 : PR #17 fusionnée ; ajout proposé d’un test navigateur headless des compteurs et commandes, sans dépendance npm.

- SIM-01 : PR #18 fusionnée, test Chrome headless réussi.
- CORE-06 : contrat Android v1 et collecteur Kotlin candidat ; compilation et validation native restantes.

- CORE-06 : banc CI natif isolé (compilation Kotlin, APK test éphémère et qualification sur émulateur Android 9), résultat à confirmer.

- CORE-06 : qualification native Android 9 réussie ; APK de diagnostic terrain autonome (comparaison version, sondes API, export JSON) proposé à Eric.

- CORE-06 : qualification native Android 9 validée, APK terrain disponible, PR #21 fusionnée.
- SIM-02 : scénarios v2 temporisés, arrêt et retour manuel, démo synthétique Sapin de Noël proposés.

- SIM-02 : PR #22 fusionnée, CI navigateur réussie.
- SIM-04 : catalogue de profils et sources logiques proposé ; aucune qualification physique.

- SIM-04 : PR #23 fusionnée, CI verte.
- SIM-09 : modèle mécanique dynamique synthétique proposé, distinct du profil électronique.

- SIM-09 : PR #24 fusionnée après CI verte.
- SIM-10 : conseil de rapport synthétique et scénario de conduite reproductible proposés.

- SIM-10 : PR #25 fusionnée après CI verte.
- CORE-09 : import de contact privé et exports/partage du diagnostic, cible Launcher adaptative documentée.

- CORE-11 : correctif de cible Android moderne (API 36), minSdk technique conservé, gestion des marges système et visibilité mail ; CI API 28/36 proposée. Exploitation des capacités avancées et Blobbox documentée.

- CORE-09 et CORE-11 : PR #26/#28 fusionnées, qualification émulateur et APK de test remis ; matériel restant.
- LCH-01 : prototype Paramètres Launcher, réutilisation du diagnostic natif, provenance des champs affichée et CI navigation API 28/36 proposée.

- LCH-01 : PR #29 fusionnée, CI API 28/36 verte.
- CORE-10 : manifeste v1 et inspection hors ligne de packs véhicules, sans extraction ni activation.

- CORE-10 : PR #27 fusionnée après réconciliation et CI verte.
- CORE-02 : interface et cycle de vie du DataProvider, référence Python hors véhicule et sept tests locaux réussis.
- CORE-03 : référence Vehicle Data Hub hors véhicule, conservation multi-fournisseurs, fraîcheur à la lecture, arbitrage configurable et conflits visibles ; 7 tests ciblés et suite Python complète (55 tests) réussis localement, CI de la PR #31 verte.
- CORE-04 : référence hôte de permissions fusionnée (PR #32) ; refus par défaut, octroi explicite et lecteur sémantique médiatisé, sans sandbox OS ni écriture véhicule ; 7 tests ciblés, suite Python complète (62 tests) et CI réussis.
- CORE-05 : référence hôte du Capability Manager fusionnée (PR #33) ; 8 tests ciblés, suite Python complète (70 tests) et CI réussis.
- CORE-07 : Extension Manager fusionné (PR #34) ; manifeste et transitions d'autorisation testés, sans exécution d'extension ni sandbox OS revendiquée. 11 tests ciblés, suite complète (81 tests) et CI réussis.
- CORE-08 : référence hôte fusionnée (PR #35) pour la vérification d'intégrité et le modèle transactionnel de rollback ; 13 tests ciblés, suite Python complète (94 tests) et CI PR/post-fusion réussis. Aucun déploiement sur appareil.
