# ID-11 / ID-12 — Simulation dynamique et indicateur de changement de rapport

Orientation acceptée par Eric le 10 décembre 2026. SIM-09/SIM-10 sont livrées ; LCH-08 est implémentée et qualifiée par CI sur données et vecteurs synthétiques (PR #83, Android Emulator API 28/36), sans raccordement ni qualification véhicule. LCH-09 reste distincte et dépend d’une validation matérielle et d’essais hors trajet.

## Interface SIM-01

Deux instruments vitesse et régime, à aiguilles et chiffres simultanés (km/h et tr/min), lisibles sans animation obligatoire. Le mode manuel permet de saisir indépendamment les signaux pour tester les anomalies. Une donnée absente, invalide ou périmée ne devient pas zéro. L'interface identifie clairement la simulation.

## Profil mécanique et données de référence

Le Powertrain Profile décrit moteur, transmission, rapports, courbe de couple éventuelle et provenance des paramètres ; il ne remplace pas le Vehicle Profile électronique. Le moteur générique ne dépend pas de Peugeot. Le scénario de conduite est séparé.

La [fiche km77 de la 307 SW 2.0 HDi 110 FAP](https://www.km77.com/coches/peugeot/307/2002/sw/estandar/307-sw-20-hdi-110-fapesp-clim/datos), consultée le 10 décembre 2026, publie les développements suivants (km/h pour 1000 tr/min, monte 205/55 R16) : 1re 9,1 ; 2e 16,8 ; 3e 27,3 ; 4e 38,1 ; 5e 47,5. Référence documentaire secondaire, pas mesure de la voiture d'Eric. À 90 km/h en 5e cela donne environ 1895 tr/min. La [fiche Autotitre](https://www.autotitre.com/fiche-technique/Peugeot/307/2.0_HDI_110) indique couple maximal à 1750 tr/min et puissance maximale à 4000 tr/min ; la plage 1750–2500 tr/min évoquée par Eric est indicative, non un seuil universel.

Pour le **1.6 HDi** de la voiture d'Eric, la [fiche technique 1.6 HDi](../vehicles/peugeot-307-1-6-hdi-fiche-technique.md) (14/12/2026, d'après la RTA B707.5 et la documentation PSA) donne les développements documentaires de la boîte BE4R/5L : 1re 8,85 ; 2e 16,35 ; 3e 26,62 ; 4e 37,18 ; 5e 46,35 km/h à 1000 tr/min, ralenti ≈ 800, couple maxi 1750, puissance maxi 4000, coupure 4800 tr/min. Ces valeurs sont `documented`, pas mesurées ; leur ajout comme profil mécanique du simulateur reste à planifier.

Régime théorique = vitesse × 1000 / développement du rapport, lorsque l'embrayage est couplé et sans patinage. À l'arrêt, point mort, embrayage ouvert, passage de rapport ou calage, traiter le régime séparément. Ne pas extrapoler une courbe de couple, consommation ou limite mécanique précise à partir de deux points. Toute valeur estimée doit être étiquetée ; aucune donnée de simulation n'est une mesure réelle.

## Indicateur consultatif

- Préférer un rapport directement mesuré ou fourni seulement si sa disponibilité et sa sémantique sont démontrées. Le [projet PSAVanCanBridge](https://github.com/morcibacsi/PSAVanCanBridge) est candidat ; aucune preuve de publication du rapport manuel de cette 307 n'a été établie.
- Les PID OBD-II 0C (régime) et 0D (vitesse) sont des candidats ; leur disponibilité réelle et leur synchronisation sont à vérifier. Estimer le rapport par proximité des développements, marge de séparation et stabilité temporelle ; état inconnu si ambigu. Ne pas déduire le point mort uniquement d'une absence de correspondance.
- Le conseil est un moteur réutilisable hors Core, consommateur de données sémantiques ; le simulateur et le Launcher partagent sa logique. Préférer un rapport adjacent si le régime projeté est compatible avec le profil et la charge ; temporisation/hystérésis ; aucun conseil pendant les transitions, signaux périmés, embrayage ouvert, incertitude ou conditions non couvertes. Si la charge n'est pas disponible, comportement conservateur à spécifier.
- Les signaux de rapport, confiance, embrayage et conseil sont des propositions à examiner au moment de versionner le contrat, pas des API adoptées.
- Le widget est désactivable, consultatif et en lecture seule. Pas de commandes CAN/VAN/OBD, pas d'injonction de conduite ni de garantie d'économie ou de sécurité. Validation sur véhicule requise avant activation réelle.
- Calibration hors trajet par observations vitesse/régime stables, avec provenance, qualité, typage des données et approbation humaine ; pas de collecte supplémentaire automatique ni de données identifiantes publiées.

## Contrôles attendus

Fixtures synthétiques et scénarios reproductibles : passage 1–5, rétrogradage, faible/forte charge, point mort, embrayage ouvert, arrêt, mesures incohérentes, retard/perte de source et ambiguïté. Tester le régime projeté et la stabilité de l'affichage, les limites mécaniques explicitement paramétrées, l'absence de conseil dans les cas indéterminés et le comportement dégradé. Aucune validation matérielle lors de ce cadrage.

## Phasage

SIM-01 (instrumentation), SIM-09 (modèle dynamique), SIM-10 (scénarios/conseil), LCH-08 (extension consultative et estimation, livrée par PR #83), LCH-09 (calibration et validation véhicule). LCH-09 nécessite des données véhicule autorisées, une calibration hors trajet et une validation humaine ; la CI synthétique ne la satisfait pas.
