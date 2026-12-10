# SIM-01 — Banc véhicule virtuel

Depuis la racine, Python 3.11+ : `python -m simulator.server`, ouvrir http://127.0.0.1:8765. Arrêt Ctrl+C. Port alternatif `--port 8766`. Aucun paquet runtime, aucune connexion véhicule, aucun service tiers. Ce serveur de développement est uniquement local (loopback IPv4) ; ne pas exposer sur un réseau ou en production. Une session partagée en mémoire, effacée à l'arrêt ; pas d'authentification multi-utilisateur.

## Utilisation
Les compteurs analogiques et numériques sont alimentés par les observations synthétiques ; les curseurs et cases permettent de modifier les états indépendamment. Cocher Indisponible produit null, jamais zéro ; lors du rétablissement la valeur du contrôle est utilisée. Le journal conserve les 200 dernières modifications au maximum, puis exige réinitialisation. Exporter le scénario JSON avant de réinitialiser. Importer [exemple porte + warnings](examples/door-hazard.json) ; le scénario remplace l'état après validation complète, les étapes sont appliquées sans délai. SIM-02 définira le format temporisé ; ceci est un format local minimal, pas le futur contrat partagé d'événements.

## HTTP local
- GET /api/v1/state : snapshots et journal d'observations Vehicle API v1 ; chaque snapshot est une nouvelle observation synthétique, les événements conservent leur date.
- POST /api/v1/change : changement synthétique signal/value ; POST /api/v1/reset : objet vide.
- GET et POST /api/v1/scenario : export/import local version 1 (origin SIMULATED, steps). Pas de script ni commande véhicule.
- JSON limité en taille et nombre d'étapes ; contrôle de Host/Origin, pas de CORS ; chemins statiques stricts. Pas de garantie de sécurité pour exposition distante.

## Tests
Installer `requirements-contracts.txt` dans un environnement isolé puis `python -m unittest discover -s tests -v`. Contrôle syntaxe JavaScript : `node --check simulator/static/app.js`. Les tests HTTP vérifient démarrage, observations conformes, roundtrip scénario, données indisponibles, rejet atomique et origines interdites. La revue visuelle navigateur reste distincte. Modèle mécanique, profil réel, 3D, bus, replay temporisé et authentification sont hors SIM-01.

## Choix technique
Python standard library HTTP et HTML/CSS/JS/SVG natifs : aucun framework ni moteur graphique à embarquer. Les alternatives Flask/FastAPI et un framework UI restent des pistes si les besoins de service ou réutilisation augmentent ; ne pas les rendre obligatoires pour ce banc local. Le transport du futur Launcher et le framework de production ne sont pas figés.


Le contrôle navigateur automatisé (Chrome/Chromium installé, Node.js 22+ sans dépendance npm) se lance avec `node tests/browser/simulator.mjs` ; définir `CHROME_BIN` pour un exécutable différent. Il vérifie le démarrage, les commandes de vitesse/régime, les aiguilles SVG et valeurs numériques, la perte de signal et la réinitialisation. La CI l'exécute dans un navigateur headless via DevTools. Cette vérification DOM ne remplace pas l'inspection visuelle de l'ergonomie sur écran embarqué.
