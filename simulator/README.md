# SIM-01 — Banc véhicule virtuel

Depuis la racine, Python 3.11+ : `python -m simulator.server`, ouvrir http://127.0.0.1:8765. Arrêt Ctrl+C. Port alternatif `--port 8766`. Aucun paquet runtime, aucune connexion véhicule, aucun service tiers. Ce serveur de développement est uniquement local (loopback IPv4) ; ne pas exposer sur un réseau ou en production. Une session partagée en mémoire, effacée à l'arrêt ; pas d'authentification multi-utilisateur.

## Utilisation
Les compteurs analogiques et numériques sont alimentés par les observations synthétiques ; les curseurs et cases permettent de modifier les états indépendamment. Cocher Indisponible produit null, jamais zéro ; lors du rétablissement la valeur du contrôle est utilisée. Le journal conserve les 200 dernières modifications au maximum, puis exige réinitialisation. Exporter le scénario JSON avant de réinitialiser. Importer [exemple porte + warnings](examples/door-hazard.json) ; le scénario remplace l'état après validation complète, les étapes sont appliquées sans délai. Le format v2 temporisé est décrit ci-dessous ; v1 reste compatible.

## HTTP local
- GET /api/v1/state : snapshots d'observations Vehicle API v1, journal `events` (observations modifiées, conservé pour compatibilité) et `semanticEvents` (enveloppes `vehicle.observation.updated` conformes au schéma événementiel v1). Chaque événement sémantique encapsule l'observation synthétique source. Ce contrat ne fixe aucun transport inter-composants.
- POST /api/v1/change : changement synthétique signal/value ; POST /api/v1/reset : objet vide.
- GET et POST /api/v1/scenario : export/import local version 1 (origin SIMULATED, steps). Pas de script ni commande véhicule.
- JSON limité en taille et nombre d'étapes ; contrôle de Host/Origin, pas de CORS ; chemins statiques stricts. Pas de garantie de sécurité pour exposition distante.

## Tests
Installer `requirements-contracts.txt` dans un environnement isolé puis `python -m unittest discover -s tests -v`. Contrôle syntaxe JavaScript : `node --check simulator/static/app.js`. Les tests HTTP vérifient démarrage, observations conformes, roundtrip scénario, données indisponibles, rejet atomique et origines interdites. La revue visuelle navigateur reste distincte. Modèle mécanique, profil réel, 3D, bus, replay temporisé et authentification sont hors SIM-01. SIM-02 ajoute le jeu de scénarios temporisés sans capture ni ajustement de vitesse (SIM-06).

## Choix technique
Python standard library HTTP et HTML/CSS/JS/SVG natifs : aucun framework ni moteur graphique à embarquer. Les alternatives Flask/FastAPI et un framework UI restent des pistes si les besoins de service ou réutilisation augmentent ; ne pas les rendre obligatoires pour ce banc local. Le transport du futur Launcher et le framework de production ne sont pas figés.


Le contrôle navigateur automatisé (Chrome/Chromium installé, Node.js 22+ sans dépendance npm) se lance avec `node tests/browser/simulator.mjs` ; définir `CHROME_BIN` pour un exécutable différent. Il vérifie le démarrage, les commandes de vitesse/régime, les aiguilles SVG et valeurs numériques, la perte de signal et la réinitialisation. La CI l'exécute dans un navigateur headless via DevTools. Cette vérification DOM ne remplace pas l'inspection visuelle de l'ergonomie sur écran embarqué.

## Scénarios temporisés SIM-02

Importer un JSON avec scenarioVersion: 2, origin: SIMULATED, name (1 à 100 caractères) et steps (1 à 200). Chaque étape a exactement afterMs, signal, value. afterMs est un entier compris entre 0 et 600000, offset absolu depuis le départ ; ordre non décroissant, ordre du fichier conservé à égalité. Les signaux et valeurs suivent les limites du banc. Validation complète avant démarrage. Aucun code ni commande de véhicule. La lecture se déroule côté serveur sur horloge monotone, sans bloquer HTTP ; précision non temps réel. Le journal conserve les instants d'application observés, distincts des offsets prévus. La situation initiale est réinitialisée à chaque import. Arrêter fige l'état courant, réinitialiser annule la lecture et revient au mode manuel. Les commandes manuelles sont bloquées tant qu'un scénario v2 est chargé ; exporter renvoie le scénario intégral même si arrêté, pas seulement les étapes effectuées. V1 reste immédiat. GET /examples/sapin-noel.json charge la fixture ; POST /api/v1/stop avec objet vide arrête. GET /api/v1/state contient playback (status, name, applied, total).

La démo Sapin de Noël combine portes, warnings, température synthétique élevée et perte/rétablissement du régime. Ce ne sont ni des seuils ni des défauts mesurés sur la Peugeot ; les signaux huile/DTC/ABS/ESP ne sont pas encore ajoutés.

## Profils logiques SIM-04

Le catalogue intégré propose générique sans réseau, Peugeot 307 SW 2004 (hypothèse VAN/OBD avec CAN réservé) et générique CAN. GET /api/v1/profiles renvoie le catalogue ; POST /api/v1/profile avec {"id":"generic-can-demo"} sélectionne un profil et réinitialise le banc, annule tout scénario et efface le journal. Exporter le scénario avant changement. Une sélection inconnue est refusée sans modification. GET /api/v1/state inclut profile (id, label, origin, channels, sources) ; chaque observation et événement porte l'identifiant actif, mais provider reste SIMULATOR et origin SIMULATED. Les sources sont des regroupements logiques hypothétiques (UNASSIGNED lorsque non attribué), pas un canal d'acquisition, ni une preuve de disponibilité. Les scénarios v1/v2 restent indépendants des profils et ne mémorisent pas la sélection ; reset et import conservent le profil actif. Les valeurs et contrôles restent identiques, sans trame physique, écriture, connecteur ou accès matériel. Le profil mécanique SIM-09 et les archives communautaires ID-13 sont des lots séparés.


## Profils Android SIM-05

Le banc expose un catalogue distinct des profils véhicule : GET `/api/v1/android-profiles` retourne trois profils synthétiques (diagnostic incohérent anonymisé, Android cohérent, capacités inconnues). POST `/api/v1/android-profile` accepte strictement `{"id":"..."}` et choisit un profil ; GET `/api/v1/state` contient `androidProfile`. Ce choix ne réinitialise pas le scénario ni les observations véhicule.

Le profil `autoradio-api28-anonymized-demo` reprend de manière anonymisée le rapport remis pour qualification : API 28, version déclarée 15, `Build.VERSION.RELEASE` 12 (l'API 28 est attendue avec Android 9), ABI ARM64/ARM32, 4 Gio de RAM, volume total app observé de 64 Gio, affichage 1280 × 720 à 160 dpi, WebView 66 et OpenGL ES déclaré 3.2. Les champs constructeur, modèle et carte sont retirés. Cinq sondes d'API ciblées reproduisent leur résultat (API 21/23/24/26 accessibles ; API 30 absente). Le profil et son diagnostic portent `SIMULATED`.

Une contradiction de versions est signalée comme incohérence, sans conclusion de falsification. Les propriétés rapportées par l'OS restent distinctes des capacités vérifiées par sondes. La taille du volume app ne signifie pas l'espace libre ; RAM/stockage/OpenGL/WebView ne constituent pas une mesure de performance. Un profil de simulateur ne qualifie pas l'autoradio réel.

## SIM-09 — Conduite dynamique

Choisir un profil mécanique indépendant du profil électronique, puis Démarrer le mode dynamique (réinitialise le banc et annule les scénarios). Rapport N ou 1–5, embrayage couplé 0–100 %, accélérateur et frein 0–100 %. Avancer 1 s ou lancer une lecture continue (pas de 200 ms, sans promesse de temps réel). Pour démarrer : rapport 1, embrayage partiellement couplé et accélérateur, puis coupler progressivement. En cas de calage, sélectionner N ou ouvrir l'embrayage, avancer un pas et redémarrer. Réinitialiser revient au manuel. Les modifications manuelles sont bloquées pendant le mode dynamique. Importer un scénario existant quitte ce mode.

Le modèle intègre des pas fixes de 100 ms. Embrayage intégralement couplé : régime = vitesse × 1000 / développement, arrondi à l'affichage. Point mort ou embrayage ouvert : régime libre selon accélérateur, sans traction ; patinage : interpolation simplifiée. Frein et traînée réduisent la vitesse, le calage coupe la traction ; un régime hors plage du banc donne null et état explicite. Paramètres de traction, frein, traînée, ralenti et seuil de calage fictifs ; aucune courbe de couple, consommation, inertie moteur, diagnostic ou limite réelle. Les développements 2.0 HDi de la référence [km77](https://www.km77.com/coches/peugeot/307/2002/sw/estandar/307-sw-20-hdi-110-fapesp-clim/datos) proviennent du cadrage ID-11, ne sont pas ceux du 1.6 HDi d'Eric. Autres paramètres fictifs. Aucun conseil de conduite.

GET /api/v1/mechanical-profiles : catalogue. POST /api/v1/drive-mode avec {"id":"generic-diesel"} ; POST /api/v1/drive avec gear, engagement, throttle, brake, ms (entiers ; ms 100–1000 par multiples de 100). POST /api/v1/drive-restart avec {}. Snapshot : powertrain (métadonnées synthétiques distinctes des observations v1). Les observations vitesse/régime/moteur/feux stop sont mises à jour ; aucune nouvelle observation de rapport n'est ajoutée au contrat. Le journal et export des scénarios dynamiques ne sont pas encore implémentés (SIM-10/SIM-06) ; en dynamique GET scénario répond 409. Pas de connexion véhicule.


## SIM-10 — Conseil de rapport et scénarios de conduite

Conseil consultatif synthétique (flèche et rapport cible), calculé par un module Python indépendant du transport. Seuils du profil mécanique : montée à partir de 2500 tr/min avec accélérateur inférieur à 65 %, descente sous 1500 tr/min avec demande positive, régime projeté 1750–3000 tr/min, confirmation 1000 ms, hystérésis 100 tr/min. Ce sont des paramètres fictifs de test ; l'accélérateur n'est qu'un proxy de charge, aucune consigne mécanique réelle. Aucun conseil si rapport inconnu, embrayage non couplé, frein, calage, régime indisponible, données invalides ou incohérentes, projection hors plage ; changement de rapport réinitialise la temporisation. LCH-08 ajoute une implémentation Kotlin pure au Launcher et vérifie la parité par les vecteurs synthétiques partagés avec Python dans la CI (PR #83, Android Emulator API 28/36). Le Launcher garde le conseil désactivé par défaut et indisponible sans source qualifiée. Aucune intégration ni calibration véhicule n'est revendiquée.

Scénario de conduite v1 distinct du format sémantique v1/v2 : driveScenarioVersion:1, origin:SIMULATED, name, profile (identifiant mécanique), steps (1–200 commandes gear/engagement/throttle/brake/ms, mêmes limites que /drive). POST /api/v1/drive-scenario valide intégralement puis réinitialise et joue les commandes côté serveur ; chaque commande est appliquée à l'issue de son délai, intégration par pas fixes de 100 ms. Le profil électronique reste celui sélectionné. GET /api/v1/state contient driveScenario (name/status/applied/total). POST /api/v1/stop fige et retire le conseil ; reset annule et quitte. GET /api/v1/scenario exporte la définition intégrale, même après arrêt. Le mode libre ne possède pas encore d'enregistrement (SIM-06). Le bouton Promenade charge la fixture qui parcourt les cinq rapports, produit des conseils de montée et de descente, puis s'arrête. Les scénarios v1/v2 existants restent compatibles. Aucun accès réel au bus.


## SIM-06 — Journaux temporels et replay

Le journal enregistré est distinct d’un scénario (une intention éditable). Format JSON v1 :

```json
{
  "recordingVersion": 1,
  "origin": "SIMULATED",
  "profileId": "generic-demo",
  "records": [
    {"atMs": 0, "signal": "vehicle.rpm", "value": 900},
    {"atMs": 250, "signal": "vehicle.speed", "value": 12}
  ]
}
```

Seuls les changements faits pendant un enregistrement sont capturés ; les valeurs sont validées par le catalogue synthétique. Les horodatages sont des millisecondes relatives monotones depuis le début. Les imports exigent exactement les clés documentées, un profil connu, des offsets entiers non décroissants sur 10 minutes maximum et au plus 200 entrées. Toute origine est normalisée à `SIMULATED`.

- `POST /api/v1/recording/start` et `POST /api/v1/recording/stop` avec `{}` démarrent/terminent la capture en mode manuel.
- `GET /api/v1/recording` exporte le journal courant ; `POST /api/v1/recording` valide et charge un journal.
- `POST /api/v1/replay` reçoit `{"recording": <journal>, "speed": 0.5|1|2|4}`. La validation précède toute modification, le replay est annulable par Stop/Reset, et la vitesse est dans cette liste fixe.
- Les événements de replay sont reconstruits comme observations synthétiques actuelles ; les horodatages d’origine ne sont pas présentés comme des timestamps de véhicule.

Toutes les routes restent loopback uniquement. Ce format ne transporte aucune trame ou donnée véhicule réelle.
