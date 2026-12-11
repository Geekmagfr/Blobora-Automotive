# Vehicle API v1 — Observations et événements

CORE-01 / J1-01 : contrats sémantiques proposés à la revue. [Schéma d'observation](observation.schema.json), [schéma d'événement](event.schema.json), [exemples synthétiques d'observations](examples/synthetic-observations.json) et [d'événements](examples/synthetic-events.json). JSON Schema Draft 2020-12 ; enveloppes de données, pas de transport ni de commande. Les fournisseurs produisent les observations et les événements ; Data Hub, simulateur et interfaces les consomment. Aucune disponibilité matérielle n'est affirmée.

## Champs
- schemaVersion : entier 1, signal : vocabulaire fermé initial.
- value : nombre ou booléen selon le signal ; null pour indisponible/invalide, éventuellement null pour périmé. Les ouvrants/feux et états booléens ont unit null ; vitesse km/h, régime rpm, température degC, distance km, carburant %, consommation L/100km. Les valeurs 0 et false sont valides lorsqu'elles sont explicitement observées.
- valid : vrai pour measured/calculated/simulated, faux pour stale/invalid/unavailable ; la fraîcheur doit encore être recalculée par le consommateur.
- quality, provider, origin : listes explicites ; fournisseur SIMULATOR implique origine SIMULATED et aucune mesure réelle. Une valeur calculée à partir d'une source simulée conserve SIMULATED. Chaque fixture est synthétique.
- vehicleProfile : identifiant non personnel du profil générique, pas un VIN.
- receivedAt : obligatoire, UTC Z ; observedAt facultatif ou null si inconnu. ISO 8601 sous-ensemble RFC 3339, seconde entière ou fraction de 1 à 6 chiffres, pas de seconde intercalaire ; vérifier la date civile avec un parseur. Le format JSON Schema seul n'est pas nécessairement assertif.
- ttlMs : entier positif, borné à 2147483647, durée de validité.
- Les champs inconnus sont refusés ; aucune trame ou commande brute.

## Télémétrie sémantique
Une mesure télémétrique est une observation Vehicle API v1. Une suite de ces observations constitue une série sémantique ; chaque échantillon porte son propre signal, sa provenance, son origine et ses horodatages. J1 ne définit ni enveloppe de flux, ni ordre de livraison, ni format de transport. Les lots, le cadrage temporel sur le réseau et la reprise relèvent de J2.

## Fraîcheur et horloges
À l'instant de consommation, calculer l'âge depuis observedAt si disponible, sinon receivedAt ; à âge >= ttlMs, traiter comme périmé. Ne jamais présenter comme courant si valid est faux, si l'observation est postérieure à la réception ou la réception dans le futur ; les horloges doivent être comparables, sinon état inconnu. Le test fournit une illustration déterministe, pas le Data Hub de production. Une ancienne valeur peut être conservée pour diagnostic sans la présenter comme actuelle.

## Événements
Un événement v1 a un `eventSchemaVersion` et un `eventType`. Le type initial `vehicle.observation.updated` encapsule une observation v1 complète sous `observation` ; la provenance, l'origine et les horodatages restent donc ceux de l'observation source. Les types sémantiques dérivés (par exemple `LOW_FUEL`) ne sont pas encore produits : leurs seuils et règles de déclenchement devront être spécifiés avant usage. Les événements ne définissent ni identifiant de transport, ni ordre global, ni reprise, ni idempotence ; ces garanties relèvent de J2.

## Compatibilité
Identifiants et unités stables. Toute modification du type, unité, sens, champ obligatoire, valeur acceptée ou vocabulaire fermé qui rend un document valide incompatible exige une nouvelle version majeure et coordination des producteurs/consommateurs. Les lecteurs refusent les versions inconnues ; aucun ajout implicite à ces schémas stricts. Les transports, rapports de boîte proposés et arbitrage multi-source restent des travaux distincts.

## Validation
Depuis la racine : installer les dépendances de test dans un environnement isolé avec `python -m pip install -r requirements-contracts.txt`, puis `python -m unittest discover -s tests -p test_vehicle_api.py -v`. Aucun accès réseau véhicule requis. La dépendance Python est limitée à la CI et aux tests ; aucun SDK ni runtime Android ajouté.
