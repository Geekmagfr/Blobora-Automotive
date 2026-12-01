# Roadmap commune — jalons et Pull Requests

Cette roadmap décrit les résultats qui font avancer la plateforme entière. Les tâches détaillées restent suivies dans les cahiers des charges et les issues du composant concerné ; chaque évolution transversale référence ici le jalon commun correspondant. Éviter de recopier la même tâche dans plusieurs plans.

Les jalons sont ordonnés par dépendance, pas par date. Le périmètre et les critères de sortie sont à préciser avec les cahiers des charges individuels. Une PR = une évolution testable.

## J0 — Cadrage et décisions

- inventorier les cahiers des charges des quatre composants ;
- confirmer les cibles Android du Launcher et du Companion ;
- auditer les dépendances, licences et contraintes matérielles ;
- cartographier les flux et les frontières de sécurité ;
- choisir les premières interfaces et le protocole de simulation ;
- préciser les critères de validation et de livraison.

**Gate :** périmètres, dépendances et décisions différées sont documentés ; aucune hypothèse de transport ou de matériel n'est présentée comme acquise.

## J1 — Contrats et vertical slice simulée

- définir les schémas de données véhicule et télémétrie ;
- définir les identités, permissions, versions et erreurs des API ;
- documenter les flux Launcher/Blackbox/Cloud/Companion ;
- produire un simulateur ou des fixtures rejouables ;
- démontrer un parcours de données de bout en bout sans véhicule réel.

**Gate :** producteurs et consommateurs échangent des données simulées conformes aux contrats.

## J2 — Socle embarqué et Launcher

- diagnostic réel de l'environnement Android ;
- Core minimal, événements, capacités et permissions ;
- Vehicle API et adaptateurs simulables ;
- première interface Launcher et widgets ;
- navigation et fonctionnement dégradé/hors ligne.

**Gate :** démarrage et parcours de base validés sur un environnement Android représentatif de la cible.

## J3 — Companion

- application Android et diagnostic de compatibilité ;
- affichage des paramètres autorisés ;
- connexion et synchronisation selon contrats ;
- gestion des états hors ligne, erreurs et confidentialité.

**Gate :** Companion utilisable avec backend simulé et données de test.

## J4 — Cloud

- ingestion authentifiée ;
- modèle de stockage, rétention et suppression ;
- API documentées et contrôle d'accès ;
- publication vérifiée des métadonnées de mise à jour ;
- observabilité et sauvegarde/restauration.

**Gate :** flux simulé sécurisé, traçable et testable de bout en bout.

## J5 — Blackbox et périphériques

- architecture matérielle et alimentation ;
- inventaire des interfaces périphériques, dont caméras ;
- chaîne d'acquisition et transport des résultats ;
- benchmark des traitements embarqués ;
- mise à jour et récupération du matériel.

**Gate :** prototype documenté, résultats reproductibles, limites et modes de panne connus.

## J6 — Intégration véhicule et validation

- profil du premier véhicule de référence ;
- adapter matériel et accès OBD/CAN disponibles ;
- tests lecture seule, performance, stabilité et consommation ;
- intégration des flux réels vers Launcher, Companion et Cloud ;
- documentation des inconnues et compatibilités.

**Interdiction : CAN write.**

## J7 — Extensions, mises à jour et industrialisation

- catalogue et extension manager si retenus ;
- signature, vérification, déploiement progressif et rollback ;
- compatibilité et politique de version des contrats ;
- audit de sécurité et de licences ;
- documentation de contribution et de publication.

Les roadmaps détaillées par composant peuvent être ajoutées quand les équipes ou les cycles de publication deviennent autonomes. Elles doivent alors pointer vers les jalons communs et ne pas recopier leur statut.