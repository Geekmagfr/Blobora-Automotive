# J9 — Synchronisation résiliente Launcher ↔ Blobora Auto Cloud

**État :** cadrage documentaire proposé, futur jalon transversal ; aucune réalisation ni qualification revendiquée.  
**Source :** document transmis par Eric le 16/12/2026, « Architecture et Banc de Test Sync Autoradio.md », adapté aux contrats, aux composants et aux règles Blobora.  
**Périmètre :** autoradio Android natif, Core embarqué, Auto Cloud (module privé de Blobora Portal), et relais smartphone éventuel. Compatible avec les plateformes plus puissantes (Blobbox, Android récent) sans imposer leurs capacités aux postes anciens.

## Objectif et rattachement

Un utilisateur retrouve ses données Blobora sur Auto Cloud et sur son autoradio, même si ce dernier passe régulièrement hors connexion ou est éteint brutalement. Les modifications autorisées convergent après reprise, sans blocage de l'interface, réinitialisation de la configuration ni duplication des écritures.

Ce jalon prolonge J2 sans rouvrir son gate initial. Il prépare notamment CLD-05/06/07 (configuration), CLD-08 à CLD-12 (trajets, énergie, confidentialité), CMP-05 (hors ligne Companion) et le chantier Entretiens (en revue dans [PR Automotive #90](https://github.com/Geekmagfr/Blobora-Automotive/pull/90)). Dans Portal, coordonner avec [CLD-17 — Transfert authentifié et données Cloud](https://github.com/Geekmagfr/Blobora-Portal/blob/main/modules/cloud/ROADMAP.md). Les identifiants de réalisation seront attribués dans les roadmaps de leurs propriétaires après arbitrage, indépendamment de ce cadrage. Aucun ajout au sprint courant.

### Références qui priment

| Existant | Articulation |
|---|---|
| [J2-03 — Appairage OAuth d'appareil](../contracts/device-pairing/v1/README.md) et [accès Cloud](components/cloud/ACCESS_CONTROL.md) | Identité Portal, grant limité à un appareil et un véhicule, consentement et révocation. Étendre explicitement les scopes par domaine ; pas de nouvelle identité parallèle. |
| [J2-04 — Configuration signée](../contracts/vehicle-configuration/v1/README.md) | Conserver le package signé .bconfig, sa révision, sa vérification et l'import USB. Sync coordonne les changements et acquittements ; elle ne contourne pas cette validation. |
| [J2-05 — GPX](../contracts/trip-gpx-upload/v1/README.md) | Conserver le contrat d'upload, l'opt-in, les limites, le digest et l'identifiant d'upload, distinct de la file JSON générique. |
| [J2-01 — Cloud–Companion](../contracts/cloud-companion/v1/README.md) | La PWA utilise la session Portal et une API same-origin ; aucun cache privé ni retry de mutation ajouté sans nouveau contrat. |
| [J2-02 — Simulateur](../contracts/simulator-control/v1/README.md), [Vehicle API](VEHICLE_API.md) | Les sessions synthétiques restent séparées des données réelles ; conserver provenance, qualité, fraîcheur et unité. |
| [Architecture](ARCHITECTURE.md), [sécurité](SECURITY.md), [compatibilité Android](ANDROID_COMPATIBILITY.md) | Core léger, aucune émission CAN/VAN/OBD ni accès matériel depuis le Cloud ; UI native/WebView selon la frontière de sécurité existante. |

L'API d'appairage et les routes de données réelles requièrent des travaux Portal. L'association applicative d'un appareil à un véhicule n'est pas une preuve d'installation réelle : ingestion de données réelles conditionnée à la preuve véhicule J7.1 et à une autorisation métier dédiée. Le premier démonstrateur utilise uniquement données synthétiques et réglages de présentation non sensibles.

## 1. Invariants et domaines de données

1. **Offline-first.** Toute action locale autorisée et validée est enregistrée durablement, avec son intention de synchronisation dans la même transaction, sans attendre une requête. Le Launcher reste autonome sans compte Cloud ou en mode sync désactivé.
2. **Synchronisation applicative, non matérielle.** Jamais de commande véhicule, de réplication des trames brutes, de script distant, de changement d'OTA ou de réglage système sensible par ce moteur. Aucun secret, jeton, fichier info-perso.json, inventaire intégral d'applications, capture de texte/accessibilité, audio ou donnée de diagnostic brute par défaut.
3. **Transport indépendant du métier.** Le même identifiant d'opération et la même intention sont conservés quand la route change. Aucun deuxième moteur de réplication par widget ou module.
4. **Ne pas réveiller ni maintenir le poste éveillé pour synchroniser.** Travailler dans la fenêtre disponible après démarrage/réveil et lorsque l'OS le permet. Ne jamais bloquer l'arrêt ni l'affichage du Launcher. Reporter plutôt que risquer la batterie.
5. **Autorisation explicite par domaine et véhicule/appareil.** Le refus, l'offline ou une révocation ne détruisent jamais silencieusement le patrimoine local. Interdire toute fuite entre comptes, véhicules, appareils ou environnements (tests/homologation/production).
6. **Observabilité.** Chaque côté voit le dernier cycle réussi, l'état réel et les anomalies ; absence de réponse ne vaut ni succès ni échec définitif côté serveur.

| Domaine | Sens envisagé | Politique initiale |
|---|---|---|
| Raccourcis, réglages d'interface, thèmes et disposition | ↔ | Commencer par un réglage compatible avec J2-04 (ordre des raccourcis). Les autres familles n'entrent qu'après versionnement de leurs schémas ; conserver la valeur locale si incompatible et signaler. Ne pas transférer la liste de toutes les apps installées. |
| Entretien, rappels, clôtures, saisies de plein/recharge | ↔ | Adaptateurs métier futurs ; droits et conflits propres à chaque domaine (pas de suppression automatique d'un historique). Rattacher au cahier Entretiens lorsqu'il sera fusionné. |
| Trajets terminés/GPX | → Cloud pour le fichier, autres métadonnées à spécifier | Contrat GPX v1, opt-in, pas de suivi de localisation continu ; ne pas dupliquer le fichier dans l'outbox JSON. |
| Odomètre, télémétrie agrégée, profil/configuration véhicule ou apprentissages validés | → Cloud ou ↔ selon futur contrat | Après qualification des sources, permissions et preuve véhicule ; pas de mouvement/commande véhicule ni de synchronisation brute haute fréquence. Une observation réelle n'est jamais remplacée par une simulation ou une saisie. |
| Diagnostic, médias, packs, mises à jour | Hors socle initial | Réutiliser les procédures et contrats distincts, partage volontaire. Étude séparée si besoin. |

L'autoradio peut modifier localement les données dont il est propriétaire. Pour les données partagées, le serveur arbitre les révisions selon la politique métier approuvée ; il n'est pas un arbitre de la vérité physique du véhicule. Séparer préférences par appareil (matériel/UI disponible), préférences communes et données métier par véhicule. Une modification depuis le Cloud est appliquée localement seulement si valide et autorisée ; si une confirmation locale est requise, distinguer « reçu » et « appliqué ».

## 2. Connectivité, repli et compatibilité Android

### 2.1 Modes candidats

Tous les accès IP directs utilisent les API HTTPS/JSON versionnées du module Auto Cloud. Le « VPS » du document source est l'hôte Portal choisi par l'utilisateur, pas un deuxième backend.

| Priorité | Canal | Rôles / intérêt | Qualification requise |
|---|---|---|---|
| 1 | Wi-Fi normal ou modem de l'autoradio | IP directe sans smartphone ; débit généralement favorable. | Route utilisable vers l'origine Portal de confiance, TLS, réseau captif, DNS. |
| 1 | Hotspot Wi-Fi du smartphone | Smartphone AP, autoradio client ; même API directe. | Activation manuelle ou routine OS autorisée ; ne pas dépendre d'une activation silencieuse. |
| 1 | Bluetooth PAN/NAP | Smartphone NAP, autoradio PANU ; IP directe sans hotspot Wi-Fi. | Support réel du firmware, permission, partage autorisé et route effective ; sinon indisponible. |
| 1 | Partage USB | USB Ethernet/RNDIS selon les deux appareils ; même API directe. | Rôle USB, câble et activation du partage ; coexistence avec adaptateurs/Android Auto. |
| 2 | Relais applicatif smartphone | RFCOMM ou TCP sur un lien local sans Internet à l'autoradio ; le téléphone fournit le chemin vers Portal. | Agent natif dédié à étudier, appairage local sécurisé, permissions, cycle de vie, authentification end-to-end ; pas une capacité de la PWA actuelle. |
| 3 | Hors ligne | Aucune route ; données et intentions persistées. | Reprise différée, indépendante de l'apparition d'un réseau Internet direct. |

Les quatre routes de priorité 1 sont équivalentes fonctionnellement : préférer une route déjà validée, non facturée au volume si l’utilisateur le demande, et stable, puis appliquer un classement déterministe et une temporisation anti-oscillation. Ne pas interrompre une opération en cours pour une route présumée meilleure. La capacité est observée par CORE-05/06, non déduite du nom du firmware.

### 2.2 Chaîne de repli

~~~text
Écriture locale atomique / démarrage / retour réseau / action manuelle
                           |
                  Route IP directe testée ?
                   oui |             | non / panne transport
         HTTPS vers Auto Cloud       v
                   |       Relais Companion qualifié joignable ?
                   |                  oui |              | non
                   |                HTTPS vers Cloud     v
                   +---------------------+      Outbox READY / reprise
                              |
                     PUSH -> PULL -> état
~~~

- Déclencheurs : démarrage après affichage de l'accueil, changement de connectivité, retour au premier plan, bouton « Synchroniser » (si permis), nouvelle opération regroupée. Une seule exécution concurrente par contexte de synchronisation. Pas de polling permanent ; chunking et temps de cycle bornés.
- Vérifier la route avec une requête légère vers l'origine Portal configurée et authentifiée par TLS ; endpoint de disponibilité à définir, sans données privées. La présence d'un Wi-Fi ou d'un lien BT ne démontre pas l'accès au Cloud. Proposer 3 à 8 s par tentative de découverte, délai global borné et réglable après mesures. Aucun abandon sur une simple absence de signal réseau : garder l'intention durable.
- Distinguer panne transport d'une réponse applicative : pas de contournement de refus 401/403/404, conflit, certificat TLS invalide ou version non supportée par un changement de route. Un timeout de réponse peut signifier « commit serveur réussi » ; réessayer la même opération.
- Ordonnancement Android : comparer ordonnanceur existant/WorkManager avec variante SQLite légère et planification native compatible avec le SDK réellement détecté. Seul le worker IP direct peut être conditionné à la présence d'un réseau Internet ; le relais local doit pouvoir déclencher une tentative même sans route Internet propre. Backoff exponentiel avec jitter et Retry-After ; pas de relance infinie rapide.
- Qualifier API 28/36 (matrice actuelle), versions et firmwares réellement rencontrés, dont Android 9–11 et smartphone moderne (Android 15–17 en cible), sans changer le minSdk ni le targetSdk dans ce jalon documentaire. Vérifier permissions Bluetooth proches/USB/réseau, restrictions de démarrage en arrière-plan, veille profonde/force-stop, partage manuel et coexistence avec les autres usages. Un service de premier plan, si justifié, doit respecter son type, sa notification et les règles de la version Android ; aucun service permanent imposé. La reprise n'est garantie que lorsque l'OS redonne une fenêtre d'exécution.

### 2.3 Relais Companion : proposition, pas une API déjà disponible

Le Companion PWA reste l'interface de consultation et d'appairage via Portal, sans socket RFCOMM natif. Étudier une brique compagnon native Android facultative (ou une autre solution validée) seulement après le lien IP direct. Le smartphone transporte des échanges mais ne devient pas l'autorité des données ni des identités.

Préférer un tunnel borné préservant TLS entre Launcher et l'origine Portal. Si RFCOMM/RPC impose que le smartphone termine lui-même HTTPS, l'alternative devra protéger de bout en bout intégrité, confidentialité et authenticité applicatives par un contrat et une revue de sécurité distincts. Pas d'envoi d'un bearer/refresh token réutilisable en clair au relais ; aucune désactivation de la validation des certificats, aucun proxy ouvert. Restreindre origine, opérations, tailles, délais, appairages et débit ; empêcher rejeu et usurpation. Le téléphone ne doit ni modifier un résultat serveur ni produire un faux acquittement.

Contrat logique candidat (non format filaire) : requête = identifiant de corrélation, version, type d'échange autorisé (push/pull), enveloppe protégée et bornée ; réponse = même corrélation, état transport et réponse authentifiable du Cloud. L'acquittement métier est celui du serveur, pas celui de la socket locale. Aucun HTTP générique avec URL/méthode/headers libres et aucun stockage persistant côté téléphone des jetons ou payloads privés. Requêtes et réponses des deux chemins suivent les mêmes règles d'idempotence. Si aucun protocole de relais acceptable ne passe le gate sécurité, rester offline sans dégrader les garanties.

## 3. Persistance et contrat de synchronisation bidirectionnelle

### 3.1 Modèle de référence (SQLite / Room à arbitrer)

Les tables métiers existantes restent la source de l'état local ; une table générique de métadonnées et une outbox peuvent les compléter, pas les remplacer en dupliquant toute la base. Les noms/champs suivants illustrent la future conception, pas une migration déjà décidée.

| Objet logique | Champs minimum | Invariant |
|---|---|---|
| Métadonnées de synchronisation d'une entité | scope local (compte, véhicule, appareil/domaine), entity_type, entity_id UUID, version locale, dernière server_revision reconnue, updated_at, deleted/tombstone, sync_status SYNCED/PENDING/CONFLICT | L'identité et la révision Cloud ne sont pas des autorisations. L'heure de l'autoradio est indicative. |
| Outbox | op_id UUID v4, scope, entity_id/type, UPSERT ou DELETE, base_revision ou précondition de création, version locale, payload_json borné/snapshot ou delta, created_at, séquence locale monotone, retry_count, next_attempt, last_error_code, état READY/IN_FLIGHT/FAILED/CONFLICT | Le worker capture une opération immutable au premier envoi ; les retries gardent le même op_id et le même contenu canonique/digest. |
| Checkpoint pull | scope, curseur opaque serveur, version du contrat et marqueur de snapshot | Avancer le curseur uniquement dans la transaction qui applique ou conserve durablement tous les changements de la page. |
| Conflit durable | identifiant, entité, intention locale, révision/état distant autorisé, motif, décision de résolution | Ne jamais perdre l'intention locale ni faire passer une donnée conflictuelle pour synchronisée. |

L'écriture métier et l'enregistrement de l'intention sont atomiques. L'outbox est privée et bornée (nombre/taille/âge/disque à décider par domaine). En cas de seuil atteint, conserver les données locales et un marqueur durable « à resynchroniser » pour les états reconstructibles ; pour les événements non reconstructibles, signaler la saturation et empêcher toute perte silencieuse avant de confirmer l'enregistrement. Pas de promesse de durabilité si le stockage est en panne. Prévoir migration de schéma, contrôles d'intégrité et récupération après transaction interrompue ; pas de purge silencieuse. Une nouvelle mutation pendant un envoi est enregistrée séparément ; ne pas réécrire une opération déjà envoyée.

### 3.2 Cycle PUSH puis PULL

Routes candidates sous la convention Portal : POST /cloud/api/v1/device/sync/push et GET /cloud/api/v1/device/sync/pull (curseur opaque, taille/page). Elles ne sont ni ouvertes ni spécifiées normativement. Définir les schémas, erreurs et fixtures sous contracts/ avant toute implémentation ; conserver les routes, formats et limites dédiés GPX et .bconfig.

1. Reprendre après démarrage ou arrêt brutal : récupérer les entrées IN_FLIGHT dont le worker a perdu le bail et les remettre à READY, sans recréer d'identifiant. Exclure les workers concurrents.
2. PUSH : former un lot borné (hypothèse initiale : 20–50 mutations), ordonné par séquence locale et dépendances par entité ; envoyer les opérations et leurs préconditions. Le serveur déduit le contexte autorisé du grant, valide le scope, le type, les champs et limites, puis contrôle la concurrence. Transaction Cloud : mutation, révision, journal des changements et résultat idempotent sont commités ensemble.
3. L'idempotence est scoped (appareil/domaine/compte/véhicule autorisés). Même op_id et même contenu : rendre le résultat d'origine, sans rejouer. Même identifiant avec contenu différent : conflit. Conserver assez longtemps les preuves d'idempotence et tombstones par rapport à la fenêtre offline maximale ; au-delà, resynchronisation/revue et non rejeu aveugle. Le GPX conserve sa propre rétention contractuelle.
4. Traiter les résultats **par opération**, même en cas de réponse partielle : accepté ou doublon identique → acquittement durable et retrait du seul op_id reconnu, mise à jour de la révision. Si une mutation plus récente reste en attente, l'entité reste PENDING ; rebaser les intentions dépendantes non encore envoyées selon le contrat. Conflit/refus/invalidité → conserver en état bloqué avec motif et action utilisateur ; réponses absentes/malformées → aucun acquittement. Une réponse HTTP 200 ne suffit pas à vider le lot.
5. PULL : demander les changements depuis le dernier curseur opaque (hypothèse : 100 entrées maximum, pagination et taille bornées). Appliquer chaque état autorisé, y compris suppression/tombstone, dans une transaction avec le checkpoint. En cas d'opération locale concurrente, enregistrer le conflit durablement (ou fusion métier explicitement prévue). Un changement distant ne doit pas engendrer un écho PUSH. Continuer les pages jusqu'à convergence ou budget de cycle atteint.
6. Première connexion, restauration ou expiration de curseur : snapshot cohérent paginé et versionné, puis rattrapage des changements postérieurs à ce snapshot. Préserver la file locale, réconcilier révisions et tombstones, ne jamais remplacer silencieusement une base contenant des modifications non acquittées. Une désinstallation ou un changement d'appareil exige un nouvel appairage et un parcours de restauration contrôlé.

### 3.3 Politique de conflits proposée (à valider par domaine)

- Pas de Last-Write-Wins sur horloge client : le poste peut démarrer sans heure correcte. Révision serveur et base_revision pour comparer les états.
- Pour une propriété de présentation non sensible, fusion par champ ou priorité explicitement choisie si compatible. Même champ modifié de deux côtés : conflit si la règle n'est pas approuvée. Le package signé continue à gouverner l'application de la configuration.
- Pour entretiens, historiques/événements et données de mesure : préserver les deux intentions ; les corrections et suppressions sont permissionnées et versionnées. Une suppression n'est pas ressuscitée automatiquement par un client ancien.
- UI de résolution au stationnement : voir l'origine des changements, choisir une valeur, conserver les deux lorsque le domaine l'autorise, ou abandonner explicitement l'intention. Résolution = nouvelle intention avec nouvelle précondition/UUID, non détournement d'un identifiant existant.
- Le serveur et le Launcher doivent converger pour chaque état autorisé sans écraser les modifications non traitées. Sur erreur temporaire, conservation READY, backoff et retry même identifiant. Sur 401, renouvellement uniquement selon le grant ; 403/404, révocation, 409, invalidité/versions incompatibles : arrêter le retry automatique pour ce contexte/opération et afficher le motif localisé. Pour 429/503 respecter Retry-After, et classifier les 5xx transitoires sans boucle agressive. Réutiliser [Shared error envelope v1](../contracts/errors/v1/README.md).

### 3.4 Sécurité, confidentialité et cycle de vie

- Pour Android natif : respecter le flux Device Authorization de J2-03 ; le Launcher n'embarque pas de secret client et n'utilise pas le cookie de session navigateur. Stockage app-private et protection des secrets via Keystore selon capacités qualifiées ; accès tokens en mémoire, refresh token protégé/rotation selon le contrat. Définir scopes distincts, droits lecture/écriture des seules données applicatives concernées, sans étendre vehicle.read ni les droits de commande.
- Contrôler à chaque échange l'identité, le grant, l'association, le rôle et la révocation actuels. Clés de partition, URL et ID du client ne prouvent aucun accès. Session Portal/CSRF pour les mutations web. Les réponses privées ne sont pas cachées par la PWA.
- Au changement de compte, véhicule, environnement ou au retrait d'un appareil : suspendre les anciennes files et curseurs et purger les caches privés selon politique, sans retransmettre les intentions sous une autre identité. Exiger une décision explicite pour conserver, restaurer, exporter ou supprimer les données locales. Toute requête ultérieure est refusée après révocation serveur.
- Limiter catégories envoyées, taille, fréquence, chiffrement et rétention ; proposer des réglages d'opt-in/suspension, réseau mesuré, export et suppression. Journaux sans payloads, VIN, coordonnées, identifiants de compte, secrets ni tokens ; corrélation op_id pseudonymisée si nécessaire, code stable et transport. Aucun endpoint de diagnostic public contenant des données privées.
- L'UI WebView script-free embarquée ne réalise pas les appels réseau directement et ne reçoit ni token ni nouveau bridge arbitraire. Le service natif alimente des états métier agrégés. Pour Blobbox, réutiliser le contrat portable avec un adaptateur local qualifié, pas une dépendance Android forcée.

## 4. Exploitation et banc de test

### 4.1 Architecture minimale et instrumentation

~~~text
A : Launcher natif (émulateur puis autoradio)
    + base locale/outbox + service natif
    | IP directe : Wi-Fi/modem/hotspot/PAN/USB
    | ou lien local RFCOMM/TCP (option qualifiée)
    |                      B : smartphone
    |                      partage IP / futur relais natif
    +----------------------+  HTTPS vers origine de confiance
                           v
C : Auto Cloud dans Portal de test (jamais production)
    identité/roles de test, simulateur, API candidate
    base serveur + journal des mutations/révisions/ACK
                           |
D : navigateur de test avec session Portal et droits distincts
~~~

Utiliser le [simulateur officiel](SIMULATOR.md), des comptes/véhicules synthétiques, des données anonymes et des horloges contrôlables. Ajouter fixture d'état de référence, serveur local et injection de pannes (timeout après commit, DNS, changement de réseau, coupure processus, curseur expiré, capacité disque). Aucune télémétrie réelle ni véhicule connecté nécessaire au premier parcours.

Paramètres visibles sur Launcher et Cloud selon droits : sync désactivée / hors ligne / en attente / en cours / à jour / conflit / action nécessaire ; dernière synchronisation réussie, nombre/ancienneté des mutations en attente, conflits, route utilisée (directe, relais, aucune), motif de l'échec et commande manuelle. « À jour » uniquement si aucun reste à traiter dans le domaine et snapshot/pull confirmé ; distinguer dernier upload, pull et application locale. Journaliser durée, nombre de tentatives, latence, volumes et erreurs stables ; borner conservation, inclure état de veille/reprise sans données privées. Mesurer démarrage, RAM, CPU, taille du stockage, trafic, énergie et latence UI sur poste faible et équipement moderne ; objectifs chiffrés à fixer après baseline.

### 4.2 Recette obligatoire à terme

Les critères ci-dessous sont **à exécuter**, non des résultats. A = automatisable (tests d'intégration/émulateur) ; M = validation manuelle matérielle, sans conduite.

| ID | Scénario / injection | Attendu | Niveau |
|---|---|---|---|
| T1 | Hors ligne : 5 mutations de créations/modifications/suppressions, arrêt forcé/coupure contrôlée après commit, redémarrage | UI non bloquée par réseau ; état métier et intentions cohérents, aucune mutation confirmée perdue. | A + M |
| T2 | Wi-Fi ou modem autoradio, Companion inactif | PUSH/PULL directs convergent, état à jour et journal route directe. | A + M |
| T3 | Smartphone en hotspot, modifications des deux côtés | Convergence des données compatibles ; aucun bypass TLS. | M |
| T4 | Bluetooth PAN/NAP sans Wi-Fi | Route IP qualifiée si supportée ; sinon diagnostic explicite et repli, pas de crash. | M |
| T5 | Pas de route IP A, relais B appairé avec accès Cloud | Même op_id, réponse serveur authentifiable, convergence ; indisponibilité du relais → file intacte. Tester séparément RFCOMM et TCP si retenus. | A + M |
| T6 | Serveur commit puis réponse perdue ; retry après redémarrage/changement de route | Une seule mutation serveur, résultat original acquitté. Même op_id et autre contenu → refus. | A |
| T7 | Partage USB et perte/rebranchage du câble | Route directe si supportée, reprise et diagnostic clair sinon. | M |
| T8 | Perte Wi-Fi → relais → offline → retour IP, en cours de lot | Aucun doublon, aucune perte ni boucle de repli ; une seule exécution par contexte. | A + M |
| T9 | Lot mixte accepté/refusé/sans réponse ; nouvelle édition pendant PUSH | Seuls les IDs acceptés sont retirés ; nouvelle édition reste PENDING ; erreur visible sans perte. | A |
| T10 | Éditions concurrentes même champ ; suppression concurrente ; horloge fausse | Aucun écrasement par l'heure client, conflit durable/règle métier testée, pas de résurrection silencieuse. | A |
| T11 | PULL paginé, crash avant/après commit, curseur expiré, restauration | Application/checkpoint atomiques, resynchronisation préservant l'outbox. | A |
| T12 | Jeton expiré, rôle retiré, appareil révoqué, changement de véhicule/compte | Refus côté serveur sans fuite, renouvellement conforme ou suspension ; pas de réaffectation d'opérations. | A |
| T13 | Identifiant falsifié, payload trop gros, version inconnue, TLS invalide, relais non appairé/rejeu | Refus sûr, ni fuite ni opération appliquée ; ne pas basculer pour contourner la sécurité. | A + M |
| T14 | 429/503, stockage saturé, longue panne | Backoff et limites, données locales préservées, seuil et action explicites. | A |
| T15 | Veille profonde/arrêt contact, force-stop, redémarrage | Aucun réveil imposé, reprise à la fenêtre OS suivante ; autonomie et stabilité mesurées. | M |
| T16 | Package configuré signé/ancien/incompatible, import USB, ACK reçu mais application impossible | Respect de J2-04 ; réception ≠ application, pas de rollback silencieux. | A + M |
| T17 | GPX non consenti ou consenti, reprise/déduplication, simulateur en parallèle | J2-05 respecté ; aucun GPX sans opt-in et aucune pollution de données réelles par le simulateur. | A |
| T18 | Poste Android faible/API 28 et moderne/API 36 ou autre version qualifiée, avec usages BT concurrents | UI et démarrage sans attente réseau, mesures ressources comparables, fonctions essentielles en mode dégradé. | A + M |

Les tests matériels sont effectués sur banc ou véhicule stationné et documentent la configuration réelle (SDK observé, firmware anonymisé, routes et versions). Ne jamais déduire le succès PAN/USB/RFCOMM d'un test émulateur.

## 5. Séquencement du futur jalon et arbitrages

| Lot futur (pas une tâche démarrée) | Contenu / propriétaire | Gate |
|---|---|---|
| Socle de décision | Automotive + Portal : audit OSS et persistance existante, modèles métier, ownership, autorisations, contrat v1, limites, sécurité du relais et stratégie de tests. | Schémas et fixtures synthétiques versionnés ; revues humaine et de sécurité ; PR coordonnées. |
| Sync directe minimale | Core/Launcher (stockage et planificateur), Cloud/Portal (transaction, idempotence, journal des changements, grants et endpoints), tests simulateur. | Convergence d'un réglage non sensible dans les deux sens en local/test, coupure et retry couverts ; J2-04 conservé. |
| Qualification des routes IP | Launcher : Wi-Fi, accès modem, hotspot, PAN, USB et gestion des capacités/fallback. | Matrice réelle documentée ; voies non supportées déclarées et offline fonctionnel. |
| Relais optionnel | Companion natif à arbitrer, Launcher et Cloud : canal borné et sécurisé, intégration et fautes transport. | Revue de sécurité puis essais matériels ; si non retenu, dégradation explicite vers outbox, décision consignée. |
| Extensions par domaine et exploitation | Réutiliser les contrats GPX/configuration et ajouter entretien/saisies/données qualifiées avec règles propres et observabilité. | Permissions, tests de domaine, confidentialité, mesures et recette sur matériel ; qualification réelle distincte du socle synthétique. |

Avant tout code : examiner les briques déjà présentes (persistance native et contrats), choix SQLite API Android vs Room, ordonnanceur natif vs WorkManager et solutions libres existantes de synchronisation (par exemple moteurs de réplication documentaires ou relationnels). Ne pas choisir une bibliothèque qui impose une deuxième base serveur/identité, un SDK incompatible ou des services permanents sans justification. Appliquer [l'audit OSS](OSS_AUDIT.md) : dépôt/version, maintenance, licence et transitives, sécurité, taille de l'APK, compatibilité Android et coût d'exploitation ; consigner solutions retenues et écartées. Aucun composant ni licence n'est validé ou ajouté par ce document.

**Arbitrages restant à approuver :** catégories et sens exact des données ; scopes/rôles ; règles de résolutions, comportement de suppression et restauration ; durée offline et rétention idempotence/tombstones, quotas et délais mesurés ; choix Room/SQLite et planification selon versions ; pertinence/coût du relais natif et choix protocole ; autorisation de l'intégration Portal ; critères chiffrés de fluidité et énergie. La première synchronisation automatique est limitée aux domaines explicitement activés.

## 6. Directives agents IA / MCO

- Lire les contrats référencés, suivre [AI_WORKFLOW](../AI_WORKFLOW.md) et la [stratégie CI](CI-STRATEGY.md). Ne démarrer aucune implémentation avant autorisation et tâches inscrites au sprint. Un changement de contrat → schémas, exemples synthétiques, tests producteur/consommateur, décision et compatibilité documentés.
- Préserver l'invariant route IP directe → relais autorisé/qualifié → outbox/reprise. Ne jamais ajouter une dépendance réseau bloquante au démarrage ou au traitement UI. Pas de modification du gate J2 ni des protections J7.
- Diagnostic incident : (1) capacités et route actuelle, origine TLS et disponibilité Cloud ; (2) contexte/grant/rôle sans journaliser de secret ; (3) état outbox, retry, révisions et curseur ; (4) corrélation de l'acquittement avec le journal Cloud ; (5) classifier transport, validation, sécurité, conflit ou saturation ; (6) corriger via procédure versionnée et prouver avec tests reproductibles. Ne pas effacer l'outbox, contourner TLS ou réinitialiser une base pour masquer une panne.
- CI : tests de contrat, logique de révision/idempotence, invariants transactionnels, injection de pannes et tests d'intégration Portal ; matrice Android qualifiée séparément selon besoin. Tests de déploiement, matériel et batterie non déduits de la CI. Conserver les preuves d'acceptation réellement exécutées.
- Gate global : données de présentation autorisées convergentes après coupures sur un appareil représentatif ; sécurité et isolation prouvées, première reprise/restore conforme, absence de réveil imposé et mode dégradé documenté. Les autres domaines et le relais sont livrés/qualifiés par lot, jamais déclarés réalisés sur la base de cette spécification.
