# Blobora Automotive Launcher

**Rôle :** interface d'accueil embarquée, widgets, navigation vers les applications et affichage des données véhicule disponibles.

Le Launcher consomme des états sémantiques depuis la Vehicle API et des contrats partagés. Il ne contient pas de logique spécifique à un véhicule ou de décodage direct de trames CAN. Les contraintes d'appareils Android peu puissants et le fonctionnement dégradé hors ligne restent prioritaires.

- Cadrage fonctionnel : [documentation du Launcher](../../docs/components/launcher/README.md)
- Architecture : [architecture](../../docs/ARCHITECTURE.md)
- Contrats : [répertoire partagé](../../contracts/README.md)

La cible prioritaire est un autoradio sous Android. À terme, le Launcher pourrait être porté sur un système dédié tournant sur la Blobbox, dont le matériel pourrait être un ordinateur de type Raspberry Pi sous Android AOSP ou une distribution GNU/Linux. Le choix technique et la séparation des couches portables restent à étudier.

## LCH-01 — Prototype de paramètres

Le Launcher de qualification ouvre une page Paramètres, puis le même écran diagnostic et le même collecteur que l'APK autonome. Aucun code de collecte dupliqué. Le fournisseur de rapports utilise une autorité propre à chaque application ; aucune permission réseau, véhicule ou stockage étendue. Ne remplace pas l'accueil Android. Build : `bash apps/core/android-diagnostic/probe/build.sh /tmp/blobora-launcher launcher`. CI API 28/36 : installation, navigation aller-retour et présence des actions ; export et matériel à vérifier manuellement. Aucun minSdk produit définitif.

## LCH-02 — Socle et démarrage

`LCH-02` a livré l'accueil minimal ; depuis `LCH-03`, `HomeActivity` héberge l'interface locale décrite ci-dessous. `LauncherApplication` collecte les capacités locales avec CORE-06 avant l'affichage. La décision suit le principe CORE-05 : seules les capacités marquées observées satisfont un prérequis ; les valeurs rapportées et inconnues gardent le profil léger dégradé. Les fonctions coûteuses restent inactives tant que leurs prérequis n'ont pas été définis et observés. L'accueil permet d'ouvrir le diagnostic, les paramètres du Launcher (LCH-01) et les paramètres Android ; une destination indisponible affiche une erreur lisible. Aucun accès réseau, véhicule ou remplacement de HOME Android n'est activé.

## Conseil de rapport (LCH-08)

Le widget est facultatif, désactivé par défaut, consultatif et sans commande véhicule. Le moteur Kotlin pur et les vecteurs communs `tests/fixtures/gear-advisor-vectors.csv` vérifient la parité avec `simulator/gear_advisor.py` en CI. Un libellé « stable » décrit uniquement la durée de stabilité configurée, jamais une probabilité ni une validation routière. Aucune source qualifiée de rapport, embrayage, charge ou profil mécanique n'est actuellement connectée au Launcher : l'activation du widget affiche donc « indisponible » et ne produit aucun conseil. Les seules sorties positives sont synthétiques dans les tests et le simulateur. Une intégration véhicule demeure conditionnée à J7 et à une validation sur matériel ; le widget ne donne aucune consigne de conduite.

Qualification : PR #83, CI contrat et Android Emulator API 28/36 vertes. Le workflow vérifie les vecteurs partagés Kotlin/Python, construit les APK, puis teste l'activation/désactivation du widget et ses états indisponibles. Les tests émulateur ne valident pas un autoradio réel, une source véhicule, ni la performance de tous les appareils.

## LCH-03 — UI commune

L'APK Android 9 (API 28) conserve un écran natif de compatibilité : le WebView système de cette version n'expose pas de façon exploitable les libellés HTML aux services d'accessibilité. Les actions Diagnostic et Paramètres restent accessibles ; les versions plus récentes utilisent le bundle commun embarqué.

## LCH-04 — Tableau de bord

Le tableau de bord sépare l'état du Launcher des widgets véhicule. Vitesse, carburant et ouvrants indiquent « Indisponible » tant qu'aucune source n'est connectée ; aucune valeur n'est simulée. Les actions Diagnostic et Paramètres restent des raccourcis distincts. L'affichage réel des données véhicule relève de LCH-06.

`apps/launcher/prototype/index.html` est l’unique source visuelle. `apps/launcher/ui/index.html` est sa copie locale identique, injectée par `HomeActivity` avec les applications installées, les réglages de thème et des actions natives `blobora://open/`. Portal distribue la même page dans ses ressources statiques ; provenance et synchronisation sont suivies dans `docs/components/launcher/UI_SOURCE_OF_TRUTH.md`. Le WebView autorise le JavaScript embarqué requis par les volets, mais bloque les chargements réseau et n’expose aucun pont JavaScript/natif. API 28 garde le fallback natif d’accessibilité.

Le WebView ne charge que l'interface locale et bloque toutes les navigations externes. Le mode réduit les surfaces d'interaction et conserve l'accueil disponible hors ligne.

## LCH-12 — Dispositions et bibliothèque d'applications

L'accueil propose les dispositions « véhicule au centre », « applications prioritaires » et « compacte ». La bibliothèque répertorie les applications qui déclarent une activité `MAIN`/`LAUNCHER`, dans l'ordre alphabétique, avec un choix local de 2 à 5 lignes. Le lancement repasse par un intent Android explicitement obtenu pour le paquet visible ; la liste est produite côté natif et injectée dans le HTML statique.

La visibilité des paquets est limitée par une requête de manifeste `MAIN`/`LAUNCHER` ; aucune permission `QUERY_ALL_PACKAGES`, aucun pont JavaScript et aucun chargement réseau ne sont ajoutés. Android 9 conserve une présentation native accessible. Les dispositions, lignes et volets n'impliquent ni découverte d'applications sans activité de lancement, ni favoris, ni réglage de fond/couleur, ni personnalisation de widgets.


## Référence visuelle active

Le prototype navigateur `apps/launcher/prototype/index.html` est l’unique référence d’interface Automotive et Mode Autoradio Portal. Les règles d’archivage de l’ancien thème vert et de synchronisation inter-dépôts sont décrites dans [UI_SOURCE_OF_TRUTH.md](../../docs/components/launcher/UI_SOURCE_OF_TRUTH.md). Le rendu vert historique est conservé dans `apps/launcher/themes/green/` comme thème alternatif futur.


## LCH-13 — Référence unique et reprise de l’interface

Le prototype est utilisé comme HTML embarqué de l’APK et comme source de la copie Portal. Les applications réellement lançables sont injectées par le code natif dans les marqueurs prévus ; les applications affichées dans un navigateur restent illustratives. Les choix de disposition et de thème sont initialisés depuis les préférences Android. L’ancienne interface et sa feuille CSS sont archivées dans `apps/launcher/themes/green/` comme thème alternatif futur.

La vue Automotive reste locale et hors ligne : pas de pont JavaScript, pas de requête réseau ni de données véhicule simulées. Les messages du simulateur sont réservés au cadre Portal de même origine. Le fallback Android 9 conserve l’accessibilité native.
