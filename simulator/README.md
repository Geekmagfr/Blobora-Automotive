# SIM-01 — Banc véhicule virtuel

Depuis la racine, Python 3.11+ : `python -m simulator.server`, ouvrir http://127.0.0.1:8765. Arrêt Ctrl+C. Port alternatif `--port 8766`. Aucun paquet runtime, aucune connexion véhicule, aucun service tiers. Ce serveur de développement est uniquement local (loopback IPv4) ; ne pas exposer sur un réseau ou en production. Une session partagée en mémoire, effacée à l'arrêt ; pas d'authentification multi-utilisateur.

## Utilisation
Les compteurs analogiques et numériques sont alimentés par les observations synthétiques ; les curseurs et cases permettent de modifier les états indépendamment. Cocher Indisponible produit null, jamais zéro ; lors du rétablissement la valeur du contrôle est utilisée. Le journal conserve les 200 dernières modifications au maximum, puis exige réinitialisation. Exporter le scénario JSON avant de réinitialiser. Importer [exemple porte + warnings](examples/door-hazard.json) ; le scénario remplace l'état après validation complète, les étapes sont appliquées sans délai. Le format v2 temporisé est décrit ci-dessous ; v1 reste compatible.

## HTTP local
- GET /api/v1/state : snapshots et journal d'observations Vehicle API v1 ; chaque snapshot est une nouvelle observation synthétique, les événements conservent leur date.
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


## SIM-09 — Conduite dynamique

Choisir un profil mécanique indépendant du profil électronique, puis Démarrer le mode dynamique (réinitialise le banc et annule les scénarios). Rapport N ou 1–5, embrayage couplé 0–100 %, accélérateur et frein 0–100 %. Avancer 1 s ou lancer une lecture continue (pas de 200 ms, sans promesse de temps réel). Pour démarrer : rapport 1, embrayage partiellement couplé et accélérateur, puis coupler progressivement. En cas de calage, sélectionner N ou ouvrir l'embrayage, avancer un pas et redémarrer. Réinitialiser revient au manuel. Les modifications manuelles sont bloquées pendant le mode dynamique. Importer un scénario existant quitte ce mode.

Le modèle intègre des pas fixes de 100 ms. Embrayage intégralement couplé : régime = vitesse × 1000 / développement, arrondi à l'affichage. Point mort ou embrayage ouvert : régime libre selon accélérateur, sans traction ; patinage : interpolation simplifiée. Frein et traînée réduisent la vitesse, le calage coupe la traction ; un régime hors plage du banc donne null et état explicite. Paramètres de traction, frein, traînée, ralenti et seuil de calage fictifs ; aucune courbe de couple, consommation, inertie moteur, diagnostic ou limite réelle. Les développements 2.0 HDi de la référence [km77](https://www.km77.com/coches/peugeot/307/2002/sw/estandar/307-sw-20-hdi-110-fapesp-clim/datos) proviennent du cadrage ID-11, ne sont pas ceux du 1.6 HDi d'Eric. Autres paramètres fictifs. Aucun conseil de conduite.

GET /api/v1/mechanical-profiles : catalogue. POST /api/v1/drive-mode avec {"id":"generic-diesel"} ; POST /api/v1/drive avec gear, engagement, throttle, brake, ms (entiers ; ms 100–1000 par multiples de 100). POST /api/v1/drive-restart avec {}. Snapshot : powertrain (métadonnées synthétiques distinctes des observations v1). Les observations vitesse/régime/moteur/feux stop sont mises à jour ; aucune nouvelle observation de rapport n'est ajoutée au contrat. Le journal et export des scénarios dynamiques ne sont pas encore implémentés (SIM-10/SIM-06) ; en dynamique GET scénario répond 409. Pas de connexion véhicule.
