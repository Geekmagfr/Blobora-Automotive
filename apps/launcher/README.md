# Blobora Automotive Launcher

**Rôle :** interface d'accueil embarquée, widgets, navigation vers les applications et affichage des données véhicule disponibles.

Le Launcher consomme des états sémantiques depuis la Vehicle API et des contrats partagés. Il ne contient pas de logique spécifique à un véhicule ou de décodage direct de trames CAN. Les contraintes d'appareils Android peu puissants et le fonctionnement dégradé hors ligne restent prioritaires.

- Cadrage fonctionnel : [documentation du Launcher](../../docs/components/launcher/README.md)
- Architecture : [architecture](../../docs/ARCHITECTURE.md)
- Contrats : [répertoire partagé](../../contracts/README.md)
- Prototype de navigation : [historique des pleins et coûts](prototype/README.md#historique-des-pleins-et-coûts-lch-34)

La cible prioritaire est un autoradio sous Android. À terme, le Launcher pourrait être porté sur un système dédié tournant sur la Blobbox, dont le matériel pourrait être un ordinateur de type Raspberry Pi sous Android AOSP ou une distribution GNU/Linux. Le choix technique et la séparation des couches portables restent à étudier.

## LCH-01 — Prototype de paramètres

Le Launcher de qualification ouvre une page Paramètres, puis le même écran diagnostic et le même collecteur que l'APK autonome. Aucun code de collecte dupliqué. Le fournisseur de rapports utilise une autorité propre à chaque application ; aucune permission réseau, véhicule ou stockage étendue. Le choix de l'accueil Android est décrit dans LCH-18. Build : `bash apps/core/android-diagnostic/probe/build.sh /tmp/blobora-launcher launcher`. CI API 28/36 : installation, navigation aller-retour et présence des actions ; export et matériel à vérifier manuellement. Aucun minSdk produit définitif.

## Projection Android Auto

Open Headunit est intégré au même APK, sous `apps/open-headunit/`, avec sa révision et son attribution dans ce répertoire. L'application combinée est distribuée sous AGPL-3.0 ; voir [`LICENSE`](../../LICENSE) et [`UPSTREAM_NOTICE.md`](../open-headunit/UPSTREAM_NOTICE.md). Dans Paramètres, « Activer Open Headunit » est désactivé par défaut. Une fois activé, le widget « Android Auto · Open Headunit » apparaît dans le sélecteur. Le toucher ouvre l'écran de connexion Open Headunit dans une tâche séparée ; Retour revient au Launcher. L'option ne lance pas seule une connexion.

Le transport sans fil doit être configuré et qualifié sur le couple autoradio/téléphone visé. Open Headunit signale une limitation des déclencheurs sans fil historiques avec Android Auto 17.4 et versions ultérieures ; le mode natif Wi-Fi Direct/point d'accès ou un dongle USB sans fil peut être nécessaire. Aucune connexion ni projection sur un téléphone ou autoradio réel n'est revendiquée par le build émulateur.

## LCH-02 — Socle et démarrage

`LCH-02` a livré l'accueil minimal ; depuis `LCH-03`, `HomeActivity` héberge l'interface locale décrite ci-dessous. `LauncherApplication` collecte les capacités locales avec CORE-06, en arrière-plan depuis LCH-19. La décision suit le principe CORE-05 : seules les capacités marquées observées satisfont un prérequis ; les valeurs rapportées et inconnues gardent le profil léger dégradé. Les fonctions coûteuses restent inactives tant que leurs prérequis n'ont pas été définis et observés. L'accueil permet d'ouvrir le diagnostic, les paramètres du Launcher (LCH-01) et les paramètres Android ; une destination indisponible affiche une erreur lisible. Aucun accès réseau ou véhicule n'est activé. Le Launcher peut être l'accueil Android depuis LCH-18.

## Conseil de rapport (LCH-08)

Le widget est facultatif, désactivé par défaut, consultatif et sans commande véhicule. Le moteur Kotlin pur et les vecteurs communs `tests/fixtures/gear-advisor-vectors.csv` vérifient la parité avec `simulator/gear_advisor.py` en CI. Un libellé « stable » décrit uniquement la durée de stabilité configurée, jamais une probabilité ni une validation routière. Aucune source qualifiée de rapport, embrayage, charge ou profil mécanique n'est actuellement connectée au Launcher : l'activation du widget affiche donc « indisponible » et ne produit aucun conseil. Les seules sorties positives sont synthétiques dans les tests et le simulateur. Une intégration véhicule demeure conditionnée à J7 et à une validation sur matériel ; le widget ne donne aucune consigne de conduite.

Qualification : PR #83, CI contrat et Android Emulator API 28/36 vertes. Le workflow vérifie les vecteurs partagés Kotlin/Python, construit les APK, puis teste l'activation/désactivation du widget et ses états indisponibles. Les tests émulateur ne valident pas un autoradio réel, une source véhicule, ni la performance de tous les appareils.

## LCH-03 — UI commune

L'APK Android 9 (API 28) conserve un écran natif de compatibilité : le WebView système de cette version n'expose pas de façon exploitable les libellés HTML aux services d'accessibilité. Les actions Diagnostic et Paramètres restent accessibles ; les versions plus récentes utilisent le bundle commun embarqué.

## LCH-04 — Tableau de bord

Le tableau de bord sépare l'état du Launcher des widgets véhicule. Vitesse, carburant et ouvrants indiquent « Indisponible » tant qu'aucune source n'est connectée ; aucune valeur n'est simulée. Les actions Diagnostic et Paramètres restent des raccourcis distincts. L'affichage réel des données véhicule relève de LCH-06.

apps/launcher/prototype/index.html est l’unique référence visuelle. Portal distribue exactement cette page. apps/launcher/ui/index.html en est l’adaptation Android sans script, avec les mêmes formes, styles et états initiaux ; HomeActivity y injecte les applications installées, le thème, la disposition et les actions blobora://open/. Les volets Android utilisent des ancres CSS ; la personnalisation complète reste dans les Paramètres natifs. Le WebView garde JavaScript désactivé, bloque le réseau et n’expose aucun pont natif. L’ancien thème vert complet est archivé dans apps/launcher/themes/green/. API 28 garde le fallback natif d’accessibilité. Synchronisation et provenance : docs/components/launcher/UI_SOURCE_OF_TRUTH.md.

Le WebView ne charge que l'interface locale et bloque toutes les navigations externes. Le mode réduit les surfaces d'interaction et conserve l'accueil disponible hors ligne.

## LCH-12 — Dispositions et bibliothèque d'applications

L'accueil propose les dispositions « véhicule au centre », « applications prioritaires » et « compacte ». La bibliothèque répertorie les applications qui déclarent une activité `MAIN`/`LAUNCHER`, dans l'ordre alphabétique, avec un choix local de 2 à 5 lignes. Le lancement repasse par un intent Android explicitement obtenu pour le paquet visible ; la liste est produite côté natif et injectée dans le HTML statique.

La visibilité des paquets est limitée par une requête de manifeste `MAIN`/`LAUNCHER` ; aucune permission `QUERY_ALL_PACKAGES`, aucun pont JavaScript et aucun chargement réseau ne sont ajoutés. Android 9 conserve une présentation native accessible. Les dispositions, lignes et volets n'impliquent ni découverte d'applications sans activité de lancement, ni favoris, ni réglage de fond/couleur, ni personnalisation de widgets.


## Référence visuelle active

Le prototype navigateur `apps/launcher/prototype/index.html` est l’unique référence d’interface Automotive et Mode Autoradio Portal. Les règles d’archivage de l’ancien thème vert et de synchronisation inter-dépôts sont décrites dans [UI_SOURCE_OF_TRUTH.md](../../docs/components/launcher/UI_SOURCE_OF_TRUTH.md). Le rendu vert historique est conservé dans `apps/launcher/themes/green/` comme thème alternatif futur.


## LCH-13 — Référence unique et reprise de l’interface

Le prototype est la source visuelle ; Portal en reprend le fichier exact, tandis que l’APK embarque une adaptation sans script de même apparence pour respecter le garde-fou de build. Les applications Android sont injectées nativement et lançables ; le navigateur garde des applications illustratives. Les préférences initiales de disposition et de thème viennent des réglages Android. Les volets Android utilisent des ancres CSS et ouvrent les réglages persistants dans l’activité native.

Le Launcher reste local et hors ligne, JavaScript désactivé, sans pont natif ni données véhicule synthétiques. Le simulateur Portal seul transmet ses snapshots à la maquette de même origine. Le fallback Android 9 conserve l’accessibilité native.

## Adaptation Android de la maquette

`ui/index.html` reprend la composition actuelle du tableau de bord bleu/verre de `prototype/index.html`. `HomeActivity` injecte les applications installées, les raccourcis et l’état local des bureaux. L’accueil est immersif et plein écran, sans rangée noire ni widget au-dessus de la maquette. Les six formats de grille, les bureaux, la sélection, le déplacement et le retrait des widgets sont persistés localement ; ces actions passent par des écrans Android natifs, sans pont JavaScript. Les valeurs véhicule sans source restent inconnues (« — »). Les vues natives Pioneer OEL et vu-mètre sont conservées dans le code, mais leur affichage dans les cellules du tableau de bord reste à intégrer sans JavaScript ni pont natif.

## LCH-16 — Widget Pioneer OEL (ID-17)

Le Launcher Android ajoute une grille native avec un emplacement Pioneer OEL au ratio 4:1. Au repos, le clip courant boucle sans passer seul au suivant. Un tap/clic bref passe au clip suivant ; le bouton « Choisir » apparaît au survol de la souris ou après un double tap tactile. Le sélecteur natif propose les catégories, la recherche par nom et la sélection directe. Après sélection, le clip choisi boucle et le passage manuel au suivant reste dans sa catégorie. Les 83 clips `.lkd` sont embarqués hors ligne ; le décodeur Kotlin lit leurs dimensions et nombre d’images BMP, préserve le ratio et désactive le lissage. Un seul clip est décodé à la fois et l’ancien est libéré avant le nouveau.

La maquette web locale propose les mêmes gestes et le même sélecteur. Le WebView du Launcher reste script-free, hors ligne et sans pont natif. Le widget ne transmet aucun signal média ou véhicule. Le fallback natif API 28 contient la même grille. La provenance et l’état de licence non déterminé des clips sont consignés dans [`oel-clips/README.md`](oel-clips/README.md). Aucune validation sur autoradio n’est revendiquée.

## LCH-17 — Vu-mètre stéréo à aiguilles

La rangée de widgets place le vu-mètre à côté du widget OEL, au même format 4:1. Deux cadrans rétroéclairés ambre, gauche (L) et droite (R), suivent l’échelle VU classique −20…+3, linéaire en tension, avec 0 VU calé sur −12 dBFS RMS (plutôt que −18 dBFS en diffusion, pour que la musique actuelle, mixée fort, ne colle pas les aiguilles en butée), zone rouge et lampe PEAK (crête ≥ −2 dBFS, maintenue 0,4 s). L’aiguille suit un mouvement du second ordre : 99 % d’un échelon en ≈ 300 ms et léger dépassement (≈ 1 %). Le dessin est original ; il s’inspire de l’annuaire Audio Macross sans en reprendre le code ni les images.

| État affiché | Source | Condition |
|---|---|---|
| INACTIF | aucune, aiguilles au repos | autorisation audio absente |
| MONO | `Visualizer` du mixage global (session 0) : les deux aiguilles suivent le même niveau | autorisation donnée, Android < 10 ou capture stéréo refusée |
| STÉRÉO | `AudioPlaybackCapture` en PCM 16 bits stéréo, niveaux G/D indépendants | Android 10+, accord de capture donné à ce démarrage |
| INDISPONIBLE | aucune | le système refuse la mesure |

Toucher le widget lance l’activation : autorisation audio, puis, sur Android 10+, la fenêtre système d’accord de capture. Toucher en stéréo arrête la capture, comme le bouton « Arrêter » de la notification du service au premier plan. Android ne permet pas de mémoriser l’accord de capture : il est redemandé après un redémarrage.

Seuls des niveaux RMS et crête sont calculés en mémoire ; aucun son n’est enregistré, stocké ni transmis, et le micro n’est pas utilisé. Limites : les applications qui interdisent la capture, les flux hors lecture média (appels, tuner FM matériel de certains autoradios) et les firmwares qui bloquent le `Visualizer` global n’animent pas les aiguilles. Le modèle pur `VuMeterModel.kt` est qualifié sur JVM (`tests/run_vu_meter_kotlin.sh`) ; la CI émulateur vérifie la présence, l’état inactif et le ratio du widget. Aucun autoradio ni appareil physique n’a été testé.

## LCH-18 — Écran d’accueil Android

`HomeActivity` se déclare comme application d’accueil (`HOME` et `DEFAULT`) tout en gardant son icône. Rien n’est imposé : l’utilisateur choisit dans **Paramètres du Launcher → Écran d’accueil Android → Choisir l’application d’accueil**, qui ouvre le réglage Android. Le même réglage permet de revenir à l’accueil d’origine. Si le firmware a retiré cet écran, le Launcher essaie les applications par défaut, puis les Paramètres Android.

| Situation | Comportement |
|---|---|
| Démarrage de l’appareil | Android affiche le Launcher, une fois l’appareil déverrouillé s’il a un code |
| Touche Accueil | Retour au tableau de bord ; les fenêtres de choix et les panneaux ouverts se ferment |
| Touche Retour | Ferme le panneau ouvert ; ne quitte jamais l’accueil |
| Arrêt du moteur web (`onRenderProcessGone`) | Écran natif utilisable, puis reconstruction de l’accueil |
| Plus de trois arrêts en cinq minutes | L’écran natif reste affiché, avec le bouton « Relancer l’interface » |
| Moteur web absent | Écran natif, comme sur Android 9 |

La requête de visibilité `MAIN`/`HOME` du manifeste sert uniquement à nommer l’accueil actuel. Aucune permission n’est ajoutée. Qualification : `tests/launcher-home-qualification.sh` (émulateur API 28/36) et `tests/run_web_engine_recovery_kotlin.sh` (JVM). Aucun autoradio réel n’a été testé ; la veille et le réveil relèvent de LCH-20.

## LCH-19 — Écran de démarrage natif

Au premier affichage après le démarrage du processus, `StartupScreen` couvre l’accueil avec le logo et l’étape en cours. Il est dessiné par Android dès la première image, au fond du thème choisi. Le diagnostic s’exécute en arrière-plan (3 s au plus, sinon profil léger dégradé) et le moteur web n’est créé qu’après cette première image. Les recréations suivantes de l’écran (thème, bureau, widget) ne le réaffichent pas.

| Étape affichée | Événement noté |
|---|---|
| Démarrage | écran affiché |
| Préparation de l’affichage | moteur web demandé |
| Chargement de l’accueil | moteur web prêt |
| Accueil chargé | page chargée |

| Fin | Cause |
|---|---|
| première image affichée | fonctionnement normal, en fondu |
| écran natif affiché | Android 9 ou moteur web absent |
| écran touché | l’utilisateur ne veut pas attendre |
| délai de 10 s dépassé | l’accueil natif reste utilisable derrière |
| moteur web arrêté | retrait immédiat, puis reprise LCH-18 |

**Logo.** Par défaut, le logo Blobora, en deux WebP sans perte produits par `tools/build_startup_logo.py` depuis `img/logo/Logo_BLOBORA.png` : marges retirées, nom éclairci pour le thème sombre, sans agrandissement de la source (1095 × 712 px). **Paramètres du Launcher → Écran de démarrage** permet de choisir une image PNG, WebP ou JPEG ; elle est réduite à 2048 px au plus et conservée sans perte sur l’appareil (WebP à partir d’Android 10, PNG avant). Une image illisible laisse place au logo Blobora. Le SVG est refusé. Aucun logo de constructeur n’est livré.

**Sans flash.** Le thème de fenêtre a déjà le fond du Launcher. Jusqu’à Android 11, l’aperçu de lancement est désactivé. À partir d’Android 12, le système impose sa propre fenêtre de lancement : elle reste unie, sans icône, et suit le thème du démarrage précédent.

**Journal.** `launcher-journal.txt`, dans le stockage privé, garde les 200 dernières lignes : date, étapes, durée, raison de fin et origine du logo. Il ne contient ni identifiant, ni position, ni donnée véhicule, et n’est jamais transmis. Les Paramètres affichent le dernier démarrage.

Qualification : `tests/launcher-startup-qualification.sh` (émulateur, moteur web gelé pour vérifier chaque sûreté) et `tests/run_startup_trace_kotlin.sh` (JVM). Les durées d’un émulateur ne disent rien d’un autoradio : elles seront relevées dans LCH-07.

## LCH-25 — Données de l’autoradio

`headunit/` lit ce que le boîtier CAN et l’autoradio ont déjà décodé (ADR-0019) ; le Launcher ne parle à aucun bus et n’envoie rien.

| Source | Ce qui est lu |
|---|---|
| Propriétés système `persist.vendor.cem.*` | ouvrants, clignotants, vitesse si elle vient du CAN |
| Service FYT `com.syu.ms` | ouvrants ; toutes les valeurs brutes servent aux apprentissages |
| Classe TopWay `android.tw.john.TWUtil` | ouvrants, marche arrière (coffre et capot supposés) |
| Diffusions des applications véhicule préinstallées | champs au nom sans ambiguïté |
| Journal (`READ_LOGS`, facultatif) | trames SimpleSoft au profil Volkswagen, portes Reglink |

Le journal n’est lu que si l’autorisation a été donnée une fois depuis un ordinateur, et seules les lignes `CanService` et `Reglink-Car` sont demandées :

```bash
adb shell pm grant org.blobora.automotive.launcher android.permission.READ_LOGS
```

`VehicleStore` garde une valeur par source et choisit la plus prioritaire encore fraîche. L’accueil, sans script, est rechargé au plus toutes les 3 secondes lorsqu’une valeur change ; « Mon véhicule » suit en direct. Les formats sont des observations sur quelques postes : aucun n’a encore été essayé par Blobora sur un autoradio réel.

## LCH-26 — Apprentissages

« Mon véhicule » propose :

- **Apprendre ma voiture** : huit secondes au repos pour écarter ce qui bouge seul, puis chaque élément ouvert et refermé. L’écran avance seul sur une source propre au véhicule ; une propriété générale d’Android, qui peut changer d’elle-même, n’est retenue que si l’utilisateur touche « C’est fait ». « C’est fait », « Passer » et « Arrêter » restent disponibles. Une valeur commune à toutes les portes est refusée : elle ne dit pas laquelle est ouverte. Un apprentissage partiel complète le précédent.
- **Ordinateur de bord sans application** : les nombres recopiés sont cherchés dans les messages et textes publiés, selon des écritures courantes (1 à 4 octets, deux ordres, échelles usuelles). « Probable » devient « Trouvé » après un second relevé de valeur différente ; seul « Trouvé » est affiché sur l’accueil.

Pendant ces écrans seulement, toutes les propriétés et tous les réglages système sont comparés en mémoire, sauf ceux qui portent un nom d’identifiant ou de compte. Seules les adresses retenues sont enregistrées, dans `vehicle-profile.json`, sur l’autoradio.

## LCH-27 — Ordinateur de bord de l’application véhicule

Pour les autoradios qui affichent l’ordinateur de bord dans une application sans publier ses valeurs. L’utilisateur active le service d’accessibilité « Blobora — application véhicule », choisit l’application, va jusqu’à la page et touche « Capturer ». Ses gestes sont notés puis rejoués (Android 7 minimum) ; « Main libre » suspend cette notation. Chaque valeur est ensuite confirmée ou corrigée.

À la relecture, un écran d’attente couvre l’application ; le toucher l’arrête. Une valeur est retrouvée par son identifiant, sinon par son libellé ; par son rang seulement si elle n’a ni l’un ni l’autre. Au moindre doute, elle reste inconnue. Une page dessinée comme une image n’est pas lisible. Les miles, mph et degrés Fahrenheit sont convertis ; une signification dont l’unité ne correspond pas est refusée. Si une autre application passe devant pendant la lecture, celle-ci s’arrête et la laisse en place.

Les gestes sont rejoués dans l’application véhicule, pas sur le véhicule : choisissez un chemin qui ouvre des pages, jamais un bouton qui commande quelque chose.


## LCH-28 — Apparence du diagnostic

Le diagnostic natif reprend la palette de l’accueil, les surfaces arrondies, les boutons et le champ de saisie. Depuis le Launcher, la préférence de thème résolue est transmise à l’activité ; l’APK autonome démarre en sombre. Les commandes sont en deux colonnes lorsque l’écran le permet, sinon empilées et accessibles par défilement. Les sondes, le rapport JSON, les exports et la configuration privée restent inchangés. Les captures sombre/claire sont jointes à la qualification Android ; aucun essai autoradio n’est revendiqué.
