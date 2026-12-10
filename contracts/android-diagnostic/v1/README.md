# Rapport Android v1 (proposition CORE-06)

Le schéma décrit un instantané de capacités, indépendant de la télémétrie véhicule. Producteur : collecteur Android non-UI ; consommateurs futurs : Launcher, simulateur et Capability Manager. Pas de transport imposé. Les exemples sont exclusivement synthétiques.

- declaredRelease : version annoncée explicitement fournie par l'utilisateur (null sinon).
- releaseConsistency : égalité textuelle avec Build.VERSION.RELEASE ; une différence ne prouve pas une falsification ; SDK_INT reste une valeur annoncée par le système, pas un test de chaque API.
- Chaque capacité : valeur typée ou null, unité, méthode, statut et confiance qualitative. reported = déclaration du système ; api-observed = réponse d'une API de capacité, pas preuve matérielle indépendante ; unknown = absence ou échec. Pas de score de fiabilité inventé.
- RAM accessible au système, volume de stockage de l'application, métriques de ressources de l'application (pas nécessairement taille physique de l'écran), version WebView courante, niveau GL ES déclaré par le système (pas benchmark GPU).
- Aucun VIN, numéro de série, identifiant matériel unique, compte, localisation, adresse réseau ; ne pas publier de rapport réel sans revue.
- Version 1 stricte ; ajout/modification de champs nécessite révision coordonnée du contrat et des consommateurs.

Tests : python -m unittest discover -s tests -v. La validation JSON ne constitue pas un test du collecteur sur Android.
