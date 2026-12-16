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

**Suivi :** J2-01 à J2-05 sont fusionnés et documentent les échanges Cloud/Companion et Launcher/Cloud, notamment HTTPS/JSON de même origine, télécommande synthétique, appairage, package signé et upload GPX opt-in. J2-06 est **différé vers BBX-03/04** : aucun transport local vers une passerelle VAN/CAN n'est accepté tant que matériel, firmware, sécurité et approvisionnement ne sont pas audités. Le premier parcours véhicule à étudier privilégie l'OBD-II standard avec adaptateur commercial ; voir [plan passerelle véhicule](hardware/vehicle-gateway-plan.md).

**Gate ☑ (périmètre Cloud/Launcher) :** contrats de communication utilisés par les fonctions Cloud/Launcher et le simulateur synthétique définis, versionnés et testables. Le transport véhicule local est explicitement hors de ce périmètre et reste différé ; cette exception ne vaut pas validation matérielle.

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

## J9 — Synchronisation résiliente Launcher ↔ Blobora Auto Cloud

Jalon futur, spécification issue du document fourni par Eric le 16/12/2026 : [architecture, reprise et banc de test](LAUNCHER_CLOUD_SYNC.md). Prolonge J2 sans rouvrir son gate initial et coordonne Core, Launcher, Portal/Cloud et Companion. Ne crée aucun accès véhicule ni engagement de date.

- réutiliser les contrats d'identité, de configuration signée et d'upload GPX ;
- qualifier la persistance offline-first, les mutations idempotentes, les révisions, conflits et reprises push/pull ;
- privilégier HTTPS direct, étudier un relais natif smartphone facultatif, garder l'outbox durable si indisponible ;
- valider d'abord un réglage de présentation non sensible avec des données synthétiques, puis qualifier routes réseau et matériel ; étendre par domaine après approbation des droits et règles métier (dont Entretiens) ;
- préserver le simulateur synthétique, les preuves d'association réelles J7.1, le mode hors ligne et l'absence de réveil forcé du poste.

**Gate :** convergence bidirectionnelle autorisée après coupure/reprise, absence de doublons et de perte silencieuse, isolation et révocation testées, recette matérielle et limites de chaque transport documentées. Le relais natif et les données réelles ne sont pas présumés disponibles ; qualification distincte par lot.

**Suivi :** cadrage uniquement ; aucun identifiant de tâche de composant, aucune progression ni modification du sprint. Décomposition et lancement sur autorisation explicite.

Des roadmaps détaillées par composant peuvent être ajoutées lorsque les équipes ou cycles de livraison deviennent autonomes. Elles référencent les jalons communs.

Le plan d'achat et de raccordement de J7.1 est détaillé dans [J7.1 — Matériel et plan d'installation Peugeot 307](hardware/j7-1-peugeot-307-installation.md). La sortie CAN de la passerelle ne doit pas être raccordée au CAN du véhicule dans le prototype télémétrique.
