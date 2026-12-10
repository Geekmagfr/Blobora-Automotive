# CORE-02 — DataProvider : référence hors véhicule

Interface de référence Python pour éprouver le cycle de vie et le contrat v1. Aucun runtime Python ou jsonschema n'est embarqué dans Android ; réutilisation de la dépendance de qualification existante. Pas d'adaptateur réel, de connexion réseau ou de commande.

- connect : acquisition des ressources, découverte des capacités sémantiques (liste possiblement vide, pas une preuve de mesure).
- poll : lecture d'un lot de 0 à 64 observations ; validation intégrale du schéma, dates civiles, chronologie, provenance, profil et signal annoncé, copie indépendante. Aucun lot partiel remis en cas d'erreur.
- disconnect : libération idempotente ; état FAILED après erreur, nettoyage tenté immédiatement puis déconnexion explicite avant reconnexion.
- Codes d'erreur stables, pas de message transport brut. Appels synchrones sous propriétaire unique ; pas de concurrence ni timeout imposé à un transport (à qualifier dans chaque adaptateur). Pas de réessai implicite.
- L'état courant et la fraîcheur/TTL restent du ressort de CORE-03 ; le fournisseur ne transforme pas une valeur inconnue en zéro.

Tests : `python -m unittest discover -s tests -p test_dataprovider.py -v`. La CI exécute déjà la découverte complète. Un portage natif et la qualification des adaptateurs sont distincts.
