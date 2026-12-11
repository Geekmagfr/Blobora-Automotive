# Roadmap commune — jalons et Pull Requests

Cette roadmap décrit les résultats qui font avancer la plateforme entière. Les cahiers des charges et issues de chaque brique détaillent les travaux locaux ; les tâches transverses référencent leur jalon commun sans dupliquer leur statut.

Les jalons sont ordonnés par dépendance, sans engagement de date. Une PR = une évolution testable.

## J0 — Cadrage et décisions

- intégrer les cahiers des charges des quatre composants ;
- confirmer rôles, frontières de sécurité et cibles matérielles ;
- auditer dépendances, licences et contraintes matérielles ;
- inventorier les inconnues et établir les critères de validation.

**Gate :** périmètres, dépendances et décisions différées documentés.

## J1 — Contrats et parcours simulé

- définir les schémas sémantiques des observations véhicule, événements et télémétrie ;
- définir identités, permissions, versions et erreurs ;
- documenter les flux Launcher/Blobbox/Cloud/Companion ;
- produire simulateur ou fixtures rejouables ;
- démontrer un parcours de données sans véhicule réel.

**Suivi :** J1 est terminé : J1-01 fournit l'échange simulé en mémoire du simulateur vers le Data Hub selon le contrat d'événement v1 ; J1-02 définit le vocabulaire d'erreurs versionné. Identité, permissions et flux logiques Launcher/Blobbox/Cloud/Companion sont documentés dans les politiques Cloud/Core et l'architecture. PR Automotive #50 et #52 fusionnées ; CI PR et post-fusion vertes.

**Gate ☑ :** un producteur simulé et le Data Hub échangent des observations conformes aux contrats sémantiques. La validation est en mémoire ; aucun transport réseau ni échange matériel n'est revendiqué.

## J2 — Communications, formats et transfert

- comparer transports entre autoradio, Blobbox, Portal/Cloud et Companion ;
- évaluer API HTTPS, transfert de fichiers et solutions adaptées au réseau intermittent ;
- décider les formats filaires et transports de télémétrie, à partir des schémas sémantiques de J1 ;
- définir authentification, autorisation, chiffrement, intégrité, reprise, idempotence, limites de taille et versionnement ;
- produire contrats, exemples synthétiques et tests d'interopérabilité.

**Suivi :** J2-01 (contrat Cloud–Companion HTTPS/JSON de même origine avec session Portal) est terminé (PR #54/#55). J2-02 spécifie le canal de télécommande du simulateur entre deux appareils par HTTPS/JSON polling (PR #57). J2-03 (appairage Launcher–Cloud par OAuth Device Authorization, PR #59) est terminé ; évolution Portal et validation véhicule J7.1 restent requises avant tout accès réel. J2-04 (package de configuration Launcher signé, PR #61) est terminé avec CI PR/post-fusion vertes. J2-05 (upload opt-in des GPX Launcher → Cloud, PR #63) est terminé avec CI PR/post-fusion vertes. J2-06, échanges Launcher/Core ↔ passerelle locale, est bloqué : le candidat PSAVanCanBridge documente HTTP sans TLS et des fonctions bus actives possibles ; le matériel/firmware doit être audité sur banc avant d'en faire un transport accepté.

**Gate :** choix motivés et échanges simulés, sécurisés et testables.

## J3 — Socle embarqué et Launcher

- diagnostic réel de l'environnement Android ;
- Core minimal, événements, capacités et permissions ;
- Vehicle API et DataProviders simulables ;
- première interface Launcher et widgets ;
- navigation et fonctionnement dégradé/hors ligne ;
- isoler les fonctions métier des API Android.

**Gate :** parcours de base validé sur un autoradio Android représentatif.

## J4 — Companion

- application Android et diagnostic de compatibilité ;
- affichage des paramètres autorisés ;
- connexion et synchronisation selon contrats ;
- gestion des états hors ligne, erreurs et confidentialité.

**Gate :** Companion utilisable avec backend simulé et données de test.

## J5 — Blobora Auto Cloud dans Portal

- définir accès privé et rôles ;
- intégrer l'application à Blobora Portal ;
- réaliser les présentations Portail et Mode Autoradio ;
- intégrer réception, stockage, consultation et saisie ;
- importer les GPX et créer l'historique des trajets ;
- développer visualisation des traces, pleins et statistiques par étapes ;
- sécuriser les mises à jour distribuées par le Cloud.

- ☑ **CLD-02** Intégration à Blobora Portal et première maquette — *Dépend de : CLD-01 ☑*. Détails et progression : `docs/components/cloud/ROADMAP.md`.

**Gate :** échanges conformes aux contrats et contrôles d'accès vérifiés.

## J6 — Blobbox et périphériques

- architecture matérielle et alimentation ;
- interfaces périphériques, dont caméras ;
- chaîne d'acquisition et transport des résultats ;
- benchmark des traitements embarqués ;
- mise à jour et récupération du matériel.

**Gate :** prototype documenté, résultats reproductibles, limites et modes de panne connus.

## J7 — Intégration véhicule et portabilité

J7 regroupe l'intégration du premier véhicule et la préparation des profils futurs. Il ne signifie pas que les fonctions sont déjà implémentées.

### J7.1 — Profil Peugeot 307 et VAN / PSAVanCanBridge

- confirmer l'identification du véhicule, du BSI, des calculateurs et du faisceau ;
- auditer compatibilité, firmware, matériel, sécurité et licences PSAVanCanBridge ;
- valider la passerelle sur banc puis sur véhicule ;
- intégrer un DataProvider HTTP/JSON indépendant du Core ;
- mapper les signaux BSI/carrosserie validés ;
- mesurer fréquence, latence, pertes et consommation ;
- documenter les contraintes d'installation et de mise en veille.

**Gate :** données VAN validées, provenance et fraîcheur conservées, aucune émission de commande par Blobora.

### J7.2 — OBD-II complémentaire

- identifier le protocole et les PID réellement supportés par le véhicule ;
- tester un adaptateur USB et Bluetooth compatible avec l'autoradio ;
- implémenter un fournisseur OBD-II séparé ;
- comparer régime, vitesse et températures avec une source de référence ;
- documenter les limites et la qualité des PID.

**Gate :** matrice des PID mesurés, reconnexion fiable et données moteur exposées via Vehicle API.

### J7.3 — CAN et profils futurs

- définir l'interface abstraite CAN ;
- étudier adaptateurs et transceivers compatibles ;
- distinguer CAN classique et CAN FD ;
- ajouter un profil véhicule distinct pour chaque architecture validée ;
- fournir des fixtures et tests de décodage sans véhicule.

**Gate :** un second profil véhicule utilise CAN sans modification du Core ni régression du profil Peugeot.

### J7.4 — Portabilité Blobbox

- confirmer plateforme matérielle ;
- étudier un système dédié Android AOSP ou GNU/Linux ;
- séparer les couches portables des API propres au Launcher Android.

**Gate :** démonstrateur et limites de portage documentés.

**Interdiction générale :** pas d'écriture CAN/VAN/OBD depuis le prototype Blobora.

## J8 — Extensions, mises à jour et industrialisation

- catalogue et Extension Manager si retenus ;
- signature, vérification, déploiement progressif et rollback ;
- compatibilité et politique de version des contrats ;
- audit de sécurité et de licences ;
- documentation de contribution et de publication.

Des roadmaps détaillées par composant peuvent être ajoutées lorsque les équipes ou cycles de livraison deviennent autonomes. Elles référencent les jalons communs.

Le plan d'achat et de raccordement de J7.1 est détaillé dans [J7.1 — Matériel et plan d'installation Peugeot 307](hardware/j7-1-peugeot-307-installation.md). La sortie CAN de la passerelle ne doit pas être raccordée au CAN du véhicule dans le prototype télémétrique.
