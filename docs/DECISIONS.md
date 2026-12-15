# Décisions architecturales

## ADR-0001 — Nom
Nom définitif : **Blobora Automotive**.

## ADR-0002 — Produit générique
Plateforme de rétrofit, pas launcher Peugeot.

## ADR-0003 — Core minimal
Limiter RAM, temps de démarrage et surface d'attaque.

## ADR-0004 — Diagnostic précoce
Détection réelle de l'environnement Android avant fonctionnalités lourdes.

## ADR-0005 — Simulateur first-class
Le simulateur est un composant officiel du produit.

## ADR-0006 — Lecture avant écriture
OBD/CAN write désactivés par défaut.

## ADR-0007 — 3D en extension
La 3D ne fait pas partie du Core.

## ADR-0008 — API sémantique
Les extensions consomment des états génériques.

## ADR-0009 — Architecture hybride
Kotlin/Android pour le socle et l'accès système ; technologies web pour les extensions adaptées, sous réserve de benchmark.

## ADR-0010 — Décisions différées
`minSdk`, framework UI définitif, moteur 3D et transports/formats d'échange restent à valider dans les jalons qui couvrent leur usage. Les transports réseau et formats filaires relèvent de J2, à partir des contrats sémantiques de J1.


## ADR-0011 — Échange Cloud–Companion v1

**Statut :** accepté par J2-01, 2026-12-11.

Servir le Companion PWA depuis la même origine Portal que le module Auto Cloud. Utiliser des requêtes HTTPS/JSON de type request/response sous `/cloud/api/v1/`, avec la session Portal existante. Les routes vérifient à chaque demande la permission `cloud.acceder` et le rôle sur le véhicule ; toute modification exige le contrôle CSRF du Portal. Les réponses privées sont `Cache-Control: private, no-store`; le service worker ne met en cache que l'enveloppe statique de l'application.

**Raison :** Portal fournit déjà une session commune aux modules, un modèle serveur de permissions et une protection CSRF ; son API authentifiée générique n'est pas encore disponible. Le même-origin évite d'ajouter CORS, un deuxième mécanisme d'identité ou des jetons OAuth dans le stockage du navigateur. Le format versionné et les statuts HTTP sont définis dans [Cloud–Companion API v1](../contracts/cloud-companion/v1/README.md).

**Non retenu pour ce parcours :** OIDC direct depuis le client vers une API séparée (à réévaluer si l'hébergement autonome devient requis), WebSocket/SSE sans exigence de poussée temps réel, transfert de fichiers pour des lectures et actions ordinaires. Les échanges simulateur multi-appareils, Blobbox/Launcher, files hors ligne et garanties de reprise ne sont pas décidés par cet ADR.

**Sécurité et limites :** aucune donnée véhicule n'est modifiable par ce contrat. Les erreurs privées masquent l'existence des ressources. Les écritures ne sont pas relancées automatiquement après une réponse réseau ambiguë ; la politique d'idempotence/reprise relève d'un travail J2 distinct.

Références : exigences sécurité et API du Portal, RFC 10017 §1 (architecture same-origin sans OAuth client séparé), RFC 9110 §9.2.2 (prudence sur les reprises non-idempotentes).


## ADR-0012 — Télécommande du simulateur en ligne v1

**Statut :** accepté par J2-02, 2026-12-11.

Utiliser des routes HTTPS/JSON de même origine avec une session Portal pour la démonstration deux appareils. Le Companion envoie des commandes d'état synthétique ; le Mode Autoradio lit un snapshot versionné par requêtes courtes toutes les secondes lorsqu'il est visible. Les mutations ont un UUID de commande, une révision attendue, un contrôle de session/CSRF et une déduplication pendant la durée de vie de la session.

**Raison :** le Portal est déployé en PHP/MySQL sur hébergement mutualisé et le besoin actuel est une démonstration à petite échelle, avec une latence maximale visée d'un intervalle de lecture. WebSocket et SSE nécessitent un flux persistant ; aucun support serveur/passerelle pour ces connexions n'est cadré. SSE ne transporte pas les commandes client. Le polling se sert des routes Portal existantes et reste testable sans service permanent supplémentaire.

**Bornes v1 :** session inactive 15 minutes, durée maximale 4 heures ; commandes limitées à 4 KiB, 10/s par session (l'interface coalesce à 5/s) ; lecture à 1 s quand visible ; aucune mise en cache des états privés ; les commandes portent uniquement `setSpeed`, `setRpm` et `reset`. `commandId` rejoué renvoie le résultat initial ; révision périmée renvoie `CONFLICT` et le client recharge l'état avant une nouvelle commande. Ces valeurs sont des paramètres du protocole de démonstration, à mesurer dans l'implémentation.

**Sécurité et limites :** le `sessionId` n'est pas un secret d'accès ; propriétaire Portal et permission `cloud.acceder` vérifiés à chaque requête. Aucune commande n'atteint Vehicle API ni un véhicule. Le contrat ne prouve pas l'implémentation du stockage, de la limitation de débit ou de l'authentification.

Voir [contrat v1](../contracts/simulator-control/v1/README.md), [RFC 6455](https://datatracker.ietf.org/doc/html/rfc6455) et [SSE (MDN)](https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events).


## ADR-0013 — Appairage Launcher–Cloud

**Statut :** accepté par J2-03, 2026-12-11 ; nécessite une évolution Portal avant implémentation.

Le Launcher Android est un client OAuth public et ne reçoit aucun secret client. Utiliser le flux d'autorisation d'appareil RFC 8628 : le Launcher affiche un code de courte durée ; un utilisateur connecté approuve depuis le Portal sur un navigateur/Companion, choisit un véhicule autorisé et accorde seulement `vehicle.read`. L'octroi est limité à un compte, un appareil et un véhicule. Le Launcher reçoit un jeton d'accès de 10 minutes et un jeton de renouvellement rotatif stocké dans Android Keystore ; révocation possible depuis Portal et suppression des renouvellements en cas de réutilisation.

**Raison :** l'OIDC Portal actuel impose un secret client à l'échange du code, ne fournit pas de jeton de renouvellement et n'expose pas d'API Cloud authentifiée. Un secret embarqué dans l'APK ne serait pas confidentiel. Le flux device-code permet à l'utilisateur d'approuver sur un autre appareil. RFC 8252 reste la référence si un parcours de connexion natif avec navigateur externe est utilisé plus tard ; aucune connexion dans un WebView intégré.

**Limites :** la sélection d'un véhicule dans Portal n'est pas preuve que le Launcher est physiquement installé dans ce véhicule. Aucun accès aux données d'un véhicule réel avant que le processus d'association J7.1 et le matériel soient validés. Aucun droit d'écriture véhicule.

Voir [contrat Device Authorization v1](../contracts/device-pairing/v1/README.md), [RFC 8628](https://www.rfc-editor.org/rfc/rfc8628.html), [RFC 8252](https://www.rfc-editor.org/rfc/rfc8252.html) et [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html).


## ADR-0014 — Transfert des packages de configuration Launcher v1

**Statut :** accepté pour le contrat J2-04, 2026-12-11 ; implémentation Portal/Android différée.

Le package est un document JSON unique transporté en JWS Compact Serialization avec RS256. L'enveloppe compacte signe les octets UTF-8 exacts du payload ; le consommateur vérifie le JWS avec une clé publique épinglée dans une version de confiance du Launcher avant de parser ou d'appliquer les réglages. Le package v1 ne transporte que l'ordre des raccourcis actuellement reconnus (`diagnostic`, `launcher-settings`, `android-settings`). Sa taille maximale est de 64 KiB.

Le même fichier `.bconfig` est transférable par HTTPS authentifié ou par import local hors ligne. Le canal en ligne exige un droit `launcher.config.read` distinct du droit `vehicle.read`, et contrôle le compte, l'appareil, l'association déclarée du véhicule et le rôle Cloud à chaque requête. Le parcours hors ligne exige une confirmation de l'utilisateur et valide la signature, le schéma et le catalogue fermé avant une écriture atomique. Une révision identique déjà appliquée est idempotente ; une révision antérieure est refusée sauf confirmation explicite d'un retour arrière local.

**Raison :** un document borné sans archive ne requiert ni extraction ni gestion de chemins. La signature JWS protège l'origine et l'intégrité, alors que le transport HTTPS protège le transfert en ligne. L'absence d'expiration autorise l'import hors ligne ; les révisions et la confirmation évitent une réapplication silencieuse d'une configuration ancienne. Le contenu ne contient ni secret, VIN, télémétrie, URL, script ou commande véhicule.

**Limites :** le dépôt ne fournit pas de clé privée, endpoint Portal, distribution de clés, vérificateur Kotlin ou écran Android d'import. Le contenu actuel ne prouve pas l'association physique avec un véhicule ; il ne déverrouille aucun accès véhicule. Le contrat n'est donc pas une preuve d'implémentation ou de transfert réel.

Voir [Vehicle Configuration Package v1](../contracts/vehicle-configuration/v1/README.md), [RFC 7515](https://www.rfc-editor.org/rfc/rfc7515.html) et [RFC 7518](https://www.rfc-editor.org/rfc/rfc7518.html).


## ADR-0015 — Upload Launcher → Cloud des traces GPX v1

**Statut :** accepté pour le contrat J2-05, 2026-12-11 ; endpoint Portal et client Launcher différés.

Après la fin d'un trajet, le Launcher peut envoyer un fichier GPX 1.1 sélectionné explicitement par l'utilisateur via HTTPS vers Auto Cloud. Le corps est le fichier XML brut, avec un identifiant UUID de transfert réutilisé à l'identique lors des retries et un `Content-Digest` SHA-256 selon RFC 9530. Un upload distinct nécessite le scope OAuth `trip.gpx.upload`, approuvé dans Portal pour un seul appareil et un seul véhicule ; ce scope n'est pas accordé par `vehicle.read` et n'autorise aucune lecture de données ou commande véhicule.

Le serveur vérifie token, révocation, rôle actuel `cloud.trajet.importer`, taille, digest et sous-ensemble GPX accepté à chaque demande. Il lie le véhicule au grant, jamais à un identifiant fourni par le client. Les envois sont opt-in ; une file hors ligne bornée ne conserve que des copies app-privées et rejoue les octets exacts avec le même UUID. Le registre d'idempotence conserve les résultats 90 jours, le client cesse les retries automatiques après 30 jours. L'original local est conservé.

**Raison :** le fichier GPX est le format du trajet déjà prévu dans le cahier Cloud ; HTTP Content-Digest protège les octets transférés, et l'identifiant stable rend les retries après panne réseau idempotents. Le GPX contient des coordonnées sensibles ; l'envoi ne se fait pas sans consentement et aucune coordonnée ne figure dans les logs/erreurs. Le contrat refuse l'archive et le XML externe pour borner l'analyse.

**Limites :** la spécification est synthétique. Le Portal n'expose actuellement ni API resource authentifiée, ni grant device, ni import GPX Launcher. Aucun upload n'a été testé avec un compte, un appareil ou un trajet réel. Les observations continues et la télémétrie live restent hors de ce contrat.

Voir [Launcher–Cloud GPX Upload v1](../contracts/trip-gpx-upload/v1/README.md), [RFC 9530](https://www.rfc-editor.org/rfc/rfc9530.html), [GPX 1.1](https://www.topografix.com/GPX/1/1/) et [J2-03 device pairing](../contracts/device-pairing/v1/README.md).


## ADR-0016 — Priorité OBD-II et passerelle véhicule différée

**Statut :** accepté le 2026-12-11.

Commencer l'acquisition véhicule par des PIDs moteur OBD-II/EOBD standard, en lecture seule, via un adaptateur commercial de qualité et facile à sourcer. L'OBDLink MX+ est un candidat à évaluer ; compatibilité moteur/protocole/PIDs, intégration Android, veille et prix doivent être confirmés avant sélection ou achat. OBD-II ne couvre pas les états VAN de carrosserie.

Reporter le transport PSAVanCanBridge à BBX-01/03/04 jusqu'à audit d'une révision et d'un firmware précis, résolution des risques d'émission, sécurisation du réseau local, validation sur banc et clarification de l'approvisionnement. Étudier une conception matérielle propre comme option, sans engagement de fabrication.

Le blocage matériel VAN/CAN ne bloque pas les contrats ou le simulateur synthétique Cloud/Launcher. Voir le [plan passerelle véhicule](hardware/vehicle-gateway-plan.md).

**Raison :** un adaptateur OBD-II commercial traçable réduit le travail matériel initial et fournit une première voie de lecture standardisée, tandis que la passerelle VAN étudiée présente des incertitudes de sécurité, révision, disponibilité et validation. Les données de confort nécessitent toujours un chemin distinct. Aucun véhicule réel n'est accédé par CLD-04.

## ADR-0017 — Mesure audio locale du vu-mètre stéréo

**Statut :** accepté par Eric le 2026-12-13 (LCH-17).

Le `Visualizer` Android sur le mixage global ne fournit qu’un niveau mono. La séparation gauche/droite exige `AudioPlaybackCapture` (Android 10+), donc la permission `RECORD_AUDIO`, un accord MediaProjection à chaque démarrage et un service au premier plan de type `mediaProjection`. Décision : stéréo réelle sur Android 10+ après accord, repli `Visualizer` mono affiché « MONO » ailleurs, aucun niveau simulé. Les échantillons PCM ne quittent pas la mémoire : seuls RMS et crête sont publiés au widget dans le processus du Launcher.

**Raison :** ne jamais montrer une séparation G/D inventée, rester utilisable sur les autoradios anciens et limiter la donnée traitée au strict niveau. Les permissions ajoutées ne concernent pas le véhicule ; la lecture seule est inchangée.

## ADR-0018 — La maquette de référence du Launcher est dans Portal

**Statut :** accepté par Eric le 2026-12-14. Remplace la règle de référence unique de LCH-13. Décision miroir : [ADR 0058 de Portal](https://github.com/Geekmagfr/Blobora-Portal/blob/main/docs/adr/0058-maquette-de-reference-dans-portal.md).

La maquette de référence de l’écran du Launcher est la copie Portal du Mode Autoradio d’Auto Cloud (`public/assets/cloud/launcher-prototype/index.html`, avec ses scripts et feuilles de style). Toute évolution visuelle de l’écran se fait d’abord dans Portal, dans une tâche CLD ; une adaptation Android qui en découle est une tâche LCH. La synchronisation va de Portal vers Automotive, jamais l’inverse : Automotive reporte les évolutions communes dans sa maquette locale `apps/launcher/prototype/` et dans l’adaptation Android (`apps/launcher/ui/index.html`, vues natives), sans recopier un de ses fichiers sur la copie Portal. Une évolution web d’Auto Cloud n’est jamais écrasée par une évolution du Launcher Android. Les exigences fonctionnelles (checklist, roadmap du Launcher, cahier des charges Auto Cloud) restent dans Automotive.

**Raison :** les évolutions récentes de l’écran (widget Voiture, import du pack, vue de conduite, horloge, import local des clips) ont été faites dans Portal, devenu la version la plus complète ; la règle écrite et la pratique se contredisaient, au risque d’écraser une évolution web. Transition : LCH-21, fusionnée ici le 14/12/2026 avant la décision, est reportée une dernière fois vers Portal par fusion à trois voies.

## ADR-0019 — Lire les données déjà décodées par l’autoradio

**Statut :** proposé le 2026-12-15 (LCH-25 à LCH-27), à la demande d’Eric ; accepté si Eric fusionne la PR de LCH-25. Complète l’ADR-0016, sans la remplacer.

Sur beaucoup d’autoradios Android, le boîtier CAN vendu avec le poste décode le bus et l’autoradio republie le résultat : propriétés système, service FYT (`com.syu.ms`), classe TopWay (`android.tw.john.TWUtil`), diffusions Android, journal, application véhicule. Décision : le Launcher lit ces valeurs **en lecture seule** comme source `HEAD_UNIT_MCU`. Il ne décode aucun bus, n’envoie aucune commande au poste, au boîtier ou au véhicule, et ne dépend d’aucun modèle précis. Ce qui n’est pas reconnu d’office s’apprend dans la voiture (LCH-26, LCH-27).

Règles : une valeur absente ou périmée reste inconnue ; chaque valeur affiche sa source ; l’ordre de priorité est fixe (apprentissage, services structurés, propriétés, journal, diffusions, écran de l’application véhicule) ; les diffusions ne sont recherchées que dans les applications véhicule préinstallées et tout sujet personnel (téléphone, messages, contacts, position…) est exclu. Les signaux hors Vehicle API v1 (température extérieure, batterie, litres, moyennes) restent internes au Launcher : le contrat n’est pas élargi.

**Raison :** cette voie donne portes et ordinateur de bord sans matériel supplémentaire, y compris les états que l’OBD-II ne couvre pas. Elle ne vaut que si un boîtier CAN compatible est branché : une voiture VAN comme la 307 n’est pas couverte et garde le chemin BBX. Les interfaces sont des observations sur quelques postes, non documentées par leurs fabricants ; elles peuvent changer.

## ADR-0020 — Thèmes d’interface et widgets universels

**Statut :** décision produit acceptée par Eric le 15/12/2026 ; portage et SDK à qualifier. Complète ADR-0018 et LCH-10, ne les remplace pas.

Un registre de thèmes détermine structure, zones et présentation, sans dupliquer widgets, services ou données. Origin est le défaut/repli ; Horizon est le premier rendu alternatif original. Le choix du thème est indépendant de la palette et des profils matériels. La référence reste Auto Cloud (Portal), puis report local et Android script-free. Les thèmes communautaires seront déclaratifs, validés et désactivables ; aucun code tiers arbitraire. Voir [contrat Theme Engine](components/launcher/THEME_ENGINE.md).

**Raison :** rendre l'interface entièrement personnalisable et extensible sans reproduire les implémentations ni les états métier ; permettre une expérience légère et des rendus modernes selon capacités.
