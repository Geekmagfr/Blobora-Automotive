# LCH-37 — Validation visuelle du Launcher (Origin)

**Autorisation Eric :** 17/12/2026. **Périmètre :** Blobora Origin seulement, en clair et sombre ; Horizon, Pulse, Héritage, Touring et Vision sont hors lot. Aucun développement de thème alternatif, aucun changement de l'APK, de son SDK minimum ou des capacités du WebView.

## Trois niveaux, trois preuves différentes

1. **Référence ergonomique** : Portal → Mode Autoradio Auto Cloud, comme établi par [la source de vérité](UI_SOURCE_OF_TRUTH.md). Les évolutions communes commencent là ; le prototype local Automotive peut être lancé via `python3 apps/launcher/prototype/server.py` (port 8765). Les valeurs du simulateur sont synthétiques.
2. **Aperçu rapide de l'adaptation Android** : depuis la racine Automotive, lancer `python3 tools/launcher_preview.py` et ouvrir [l'aperçu local](http://127.0.0.1:8766/) sur le poste de développement. Le serveur lit directement `apps/launcher/ui/index.html`, remplace les marqueurs par des données de présentation déterministes (horloge fictive, véhicule inconnu, tuiles d'exemple) et affiche les zones par défaut du gabarit. Enregistrer une modification HTML/CSS : l'aperçu sera rafraîchi au prochain contrôle (750 ms, hors temps de chargement). Choisir 800×480 ou 1280×720 pixels CSS et sombre/clair ; la bibliothèque CSS peut être ouverte, les actions Android sont neutralisées. Le JavaScript de rechargement est exclusivement dans la page hôte locale, jamais dans l'APK ni dans le gabarit affiché, qui reste sandboxé. Le serveur n'écoute que 127.0.0.1, refuse les autres en-têtes Host et expose seulement les routes de l'aperçu. Arrêt Ctrl+C. Ce n'est pas le WebView Android : le navigateur, les polices, les densités, les fragments générés par Kotlin et les vues natives peuvent différer.
3. **Qualification native** : Android Studio ouvre le projet Gradle `apps/open-headunit` ; sélectionner `githubDebug` et la configuration de lancement HomeActivity. Premier build/déploiement requis. Utiliser **Apply Changes and Restart Activity** pour les changements pris en charge ; les changements des assets générés, du manifeste, des dépendances ou de certaines classes peuvent imposer Run/rebuild. Les outils de débogage ne sont jamais activés dans une version de production.

La fonctionnalité nommée Live Edit dans Android Studio est réservée à Jetpack Compose ; le Launcher utilise Android Views programmatiques et WebView HTML/CSS. Ne pas migrer vers Compose simplement pour obtenir cette fonctionnalité. Dans ce projet, l'équivalent de retour visuel immédiat est le rechargement navigateur et, pour les modifications natives prises en charge, Apply Changes. Layout Inspector permet d'inspecter l'arbre natif ; Chrome DevTools peut inspecter une WebView débogable si le build debug et la version de WebView le permettent, sans désactiver les interdictions de réseau, JavaScript ou de pont natif. Aucun debug WebView permanent ajouté.

## Préparation Mac mini M4 (16 Go)

À exécuter sur le Mac connecté, après inventaire, non dans une VM Linux. Préférer l'installation Apple Silicon par [Android Studio officiel](https://developer.android.com/studio/install), son JDK intégré compatible avec AGP 8.13.2 et Gradle Wrapper 8.14.4 du dépôt. Installer le SDK via SDK Manager dans `~/Library/Android/sdk` (ou utiliser le chemin existant). Vérifier que les licences du SDK sont acceptées par le propriétaire ; ne pas accepter à sa place sans l'accord applicable. Le compte n'a pas besoin de clés de signature release.

Composants demandés par la configuration Gradle actuelle : Platform Android 36, Build Tools 36.0.0, Platform Tools (ADB), Android Emulator, Command-line Tools, NDK 29.0.14206865, CMake 3.22.1 ; image Google APIs ARM64 API 36. Ne pas installer un JDK ou SDK supplémentaire si un compatible est déjà présent. Vérifier la disponibilité des packages dans SDK Manager avant installation. Créer un AVD dédié à Origin, paysage, API 36 ARM64, 2–3 Go RAM et 2–4 CPU, sans compte utilisateur ni données réelles ; un seul émulateur à la fois sur les 16 Go. Placer SDK, AVD, caches Gradle et build sur APFS interne si l'espace le permet (éviter l'ExFAT USB mécanique pour ces écritures fréquentes). La CI conserve API 28/36 ; API 28 ARM64 local uniquement si une image officielle compatible existe, sinon émulation CI x86_64 (aucune prétention de disponibilité locale).

Commandes après installation (depuis la racine du dépôt) :

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$JAVA_HOME/bin:$PATH"
java -version
adb version
emulator -list-avds
cd apps/open-headunit
./gradlew --version
./gradlew :app:assembleGithubDebug
```

Adapter les chemins à l'installation observée. Ne jamais déployer automatiquement sur un téléphone/autoradio connecté ni modifier l'application HOME par défaut du Mac/Android réel. Dans Android Studio choisir explicitement l'AVD de test. Vérifier le lancement de `org.blobora.automotive.launcher.HomeActivity` (applicationId `org.blobora.automotive.launcher`), la navigation et les palettes. Le premier lancement utilise un APK debug ; aucune promesse d'absence de compilation native.

## Processus avant PR et CI

- Vérifier la référence Origin dans Auto Cloud local, puis son adaptation via l'aperçu ; mettre en pause les alternatives.
- Revoir le tableau de bord, les tuiles, cibles tactiles, textes, contrastes et débordements aux deux tailles et deux apparences. Tester les fonctions natives sur l'AVD, notamment réglages, retour, bibliothèque et fallback.
- Les tests Python de `tests/test_launcher_preview.py` font partie de la découverte de tests existante. Ils vérifient le gabarit réel, les marqueurs, les deux palettes, les changements de révision et les frontières HTTP. La qualification Android existante doit rester obligatoire. Elle capture désormais l'accueil après vérification de sa présence et de l'occupation de l'écran sur chaque API ; artefact CI `launcher-origin-api-28` et `launcher-origin-api-36`. L'API 28 est un fallback natif, pas une capture WebView. Les images sont des preuves de revue, pas une comparaison automatique de pixels.
- Sur poste de développement, sauvegarder les captures synthétiques dans `.local/reports/origin/` avec commit, état propre/sale, taille, API ou navigateur, palette, moteur et date. Employer exactement les mêmes conditions avant/après ; aucune image de référence automatiquement remplacée. Une différence doit être examinée humainement ; les horloges, densités et animations rendent une tolérance arbitraire peu fiable.
- Le stockage de références validées, les comparaisons visuelles automatisées et leur galerie privée dans Auto Cloud sont des étapes suivantes à intégrer au Portal (aucun serveur de dev exposé ni image d'autoradio réelle). Le Local Manager pourra proposer le contrôle des versions et lancer cette commande d'aperçu dans un checkout choisi sans installation automatique ni modification de l'environnement de production. Réutiliser la convention de logs Local Manager, limiter la sortie aux résultats. Ce premier lot n'ajoute pas encore ces interfaces dans les deux autres dépôts.

## Choix d'outils et audit de réemploi

| Outil | Décision |
|---|---|
| Android Studio / SDK / Android Emulator / Apply Changes | Utiliser l'outillage officiel, maintenu par Google, distribution et licences du SDK distinctes du dépôt ; pas de redistribution. |
| Chromium / Chrome DevTools | Réutiliser le navigateur et les tests Chrome/CDP déjà présents en CI ; pas de nouveau framework ou code copié. |
| Python standard (`http.server`, `hashlib`) | Réutiliser le runtime Python 3.11+ déjà prévu et ses bibliothèques standard (licence PSF) ; aucun paquet tiers, réseau limité à localhost. |
| Jetpack Compose Live Edit | Non applicable au WebView/Views actuels ; migration écartée, pas de dépendance embarquée. |
| Nouvel outil externe de live reload ou plateforme SaaS de screenshots | Écarté pour ce lot : le rechargement local suffit pour le gabarit, aucun besoin d'intégration réseau ou de transmission d'images. Réexaminer la comparaison automatisée après constitution de références stables. |

Sources officielles : [Live Edit Compose](https://developer.android.com/develop/ui/compose/tooling/iterative-development), [Apply Changes](https://developer.android.com/studio/run#apply-changes), [SDK Manager](https://developer.android.com/tools/sdkmanager), [debug WebView](https://developer.android.com/develop/ui/views/layout/webapps/debug-chrome-devtools).

## État de qualification

- Tests Python ciblés et compilation syntaxique du serveur : réussis sur Linux.
- Rendu graphique et rechargement dans un navigateur réel : à vérifier ; le Chromium du poste Linux de préparation n'avait pas son binaire.
- CI, installation Mac, AVD et Apply Changes : à vérifier sur leurs environnements respectifs.
- Autoradio réel et validation visuelle humaine : non effectués. Pas de nouveau thème ni de publication.
