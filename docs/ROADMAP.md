# Roadmap commune — jalons et Pull Requests

Cette roadmap décrit les résultats qui font avancer la plateforme entière. Les cahiers des charges et issues de chaque brique détaillent les travaux locaux ; les tâches transverses référencent leur jalon commun sans dupliquer leur statut.

Les jalons sont ordonnés par dépendance, sans engagement de date. Une PR = une évolution testable.

## J0 — Cadrage et décisions

- intégrer les cahiers des charges des quatre composants ;
- confirmer les rôles, frontières de sécurité et cibles matérielles ;
- auditer les dépendances, licences et contraintes matérielles ;
- inventorier les inconnues et établir les critères de validation.

**Gate :** périmètres, dépendances et décisions différées sont documentés.

## J1 — Contrats et parcours simulé

- définir les schémas de données véhicule et télémétrie ;
- définir les identités, permissions, versions et erreurs ;
- documenter les flux Launcher/Blobbox/Cloud/Companion ;
- produire un simulateur ou des fixtures rejouables ;
- démontrer un parcours de données sans véhicule réel.

**Gate :** producteurs et consommateurs échangent des données simulées conformes aux contrats.

## J2 — Communications, formats et transfert

- comparer les transports possibles entre autoradio, Blobbox, Portal/Cloud et Companion ;
- évaluer API HTTPS, transfert de fichiers tel que SFTP et solutions adaptées au réseau intermittent ;
- décider des formats, dont GPX pour les traces et les schémas de télémétrie ;
- définir authentification, autorisation, chiffrement, intégrité, reprise, idempotence, limites de taille et versionnement ;
- produire des contrats, exemples synthétiques et tests d'interopérabilité.

**Gate :** choix motivés et échanges simulés, sécurisés et testables. Aucun protocole n'est considéré comme choisi avant ce jalon.

## J3 — Socle embarqué et Launcher

- diagnostic réel de l'environnement Android ;
- Core minimal, événements, capacités et permissions ;
- Vehicle API et adaptateurs simulables ;
- première interface Launcher et widgets ;
- navigation et fonctionnement dégradé/hors ligne ;
- isoler les fonctions métier des API Android pour faciliter un éventuel portage.

**Gate :** parcours de base validé sur un autoradio Android représentatif.

## J4 — Companion

- application Android et diagnostic de compatibilité ;
- affichage des paramètres autorisés ;
- connexion et synchronisation selon contrats ;
- gestion des états hors ligne, erreurs et confidentialité.

**Gate :** Companion utilisable avec backend simulé et données de test.

## J5 — Blobora Auto Cloud dans Portal

- définir l'accès privé et les rôles ;
- intégrer l'application à Blobora Portal ;
- réaliser les deux présentations : Portail et Mode Autoradio ;
- intégrer réception, stockage, consultation et saisie des données ;
- importer les GPX et créer l'historique des trajets ;
- développer visualisation des traces, pleins et statistiques par étapes ;
- sécuriser les mises à jour distribuées par le Cloud.

**Gate :** échanges conformes aux contrats et contrôles d'accès vérifiés.

## J6 — Blobbox et périphériques

- architecture matérielle et alimentation ;
- interfaces périphériques, dont caméras ;
- chaîne d'acquisition et transport des résultats ;
- benchmark des traitements embarqués ;
- mise à jour et récupération du matériel.

**Gate :** prototype documenté, résultats reproductibles, limites et modes de panne connus.

## J7 — Portabilité et intégration véhicule

- confirmer la plateforme matérielle de la Blobbox ;
- étudier un système dédié sur ordinateur de type Raspberry Pi sous Android AOSP ou GNU/Linux ;
- séparer les couches portables des API propres au Launcher Android ;
- intégrer le profil du premier véhicule et les adaptateurs disponibles ;
- valider en lecture seule, performance, stabilité et consommation ;
- documenter les inconnues et compatibilités.

**Interdiction : CAN write.**

## J8 — Extensions, mises à jour et industrialisation

- catalogue et extension manager si retenus ;
- signature, vérification, déploiement progressif et rollback ;
- compatibilité et politique de version des contrats ;
- audit de sécurité et de licences ;
- documentation de contribution et de publication.

Des roadmaps détaillées par composant peuvent être ajoutées lorsque les équipes ou cycles de livraison deviennent autonomes. Elles doivent référencer les jalons communs.
