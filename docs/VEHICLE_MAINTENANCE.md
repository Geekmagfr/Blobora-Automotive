# Entretiens véhicule — cahier des charges transversal

**Source :** cahier des charges « Module de Gestion & Synchronisation des Entretiens Véhicule » fourni par Eric le 12/12/2026, présenté comme validé.
**Statut dans Automotive :** exigences intégrées ; contrat, implémentations et recettes à réaliser. Les arbitrages explicitement listés en fin de document sont à valider avant de figer le contrat.
**Périmètre :** Launcher Android embarqué ↔ Blobora Auto Cloud (module privé de Blobora Portal), en Mode Portail et avec l'UI commune lorsqu'elle est utilisée. Ni le Companion autonome ni une extension d'accès matériel supplémentaire ne font partie de ce lot.

## 1. Objectifs et articulation avec l'existant

Planifier, suivre, acquitter et synchroniser les entretiens d'un véhicule, avec un historique et des alertes utilisables sans réseau sur le Launcher.

- **Offline-first :** calculs métier, stockage transactionnel, formulaires et alertes locaux, sans dépendance au Cloud pour les fonctions essentielles.
- **Parité fonctionnelle :** mêmes types d'entretien, champs, options de rappel, valeurs par défaut, contraintes de validation et règles métier sur le Launcher et le Mode Portail. Réutiliser la référence d'UI commune pour le rendu partagé ; conserver l'adaptation native accessible sur Android ancien et le WebView local sans JavaScript ni pont natif. Des vecteurs métier synthétiques communs vérifient la parité lorsque les implémentations techniques diffèrent.
- **Énergie :** aucun réveil forcé par une tâche réseau ni activité réseau en veille profonde.
- **Architecture :** module métier séparé du Core minimal. La [Vehicle API](VEHICLE_API.md) et le Data Hub CORE-03 fournissent le signal sémantique `vehicle.odometer` (déjà défini) ; aucun décodage matériel dans le module d'entretiens. Préserver VAN-first pour les états BSI du premier profil, OBD-II complémentaire, CAN-ready et adaptation à la disponibilité réelle, conformément aux [règles communes](../AI_WORKFLOW.md).
- **Cloud :** réutiliser le module `cloud` existant dans Portal et son identité, ses sessions et erreurs communes, sans second compte Cloud ni serveur concurrent. Le stockage réel et les autorisations par véhicule restent à implémenter. Le simulateur en ligne CLD-04 reste exclusivement synthétique ; les entretiens réels ne sont pas alimentés par ses valeurs.

Ce document est la référence métier unique du lot. Il complète la [checklist Launcher (WID-06)](components/launcher/FEATURE_CHECKLIST.md), le [cahier Cloud](components/cloud/README.md) et les exigences d'odomètre des trajets et pleins. Ne pas confondre un relevé d'odomètre de référence, la distance calculée d'un trajet GPX et la distance parcourue depuis une réinitialisation du compteur journalier. Les coûts d'entretien et autres statistiques restent des propositions du cahier Cloud, distinctes de ce lot.

## 2. Acquisition et cohérence du kilométrage

Pour chaque véhicule, conserver `currentOdometerKm`, sa source métier (`AUTO_BUS` ou `MANUAL`) et son horodatage UTC. Ces deux catégories métier ne remplacent pas les métadonnées Vehicle API (fournisseur, origine, unité, validité, qualité, fraîcheur et horodatages). Ne jamais traiter inconnu, invalide ou périmé comme un zéro ou comme une nouvelle mesure.

| Priorité | Source | Comportement |
|---|---|---|
| 1 | `AUTO_BUS` — totalisateur via OBD-II ou bus VAN/CAN | Réception d'une observation `vehicle.odometer` valide, fraîche, admissible et effectivement qualifiée pour le profil ; mise à jour silencieuse locale, puis synchronisation autorisée. La présence d'une liaison ne garantit pas que le totalisateur est exposé par le calculateur. |
| 2 | `MANUAL` — saisie utilisateur | Si la communication ou l'observation automatique n'est pas disponible, exposer immédiatement le champ de saisie sur le Launcher ; permettre également la saisie manuelle depuis le Mode Portail. Conserver la distinction avec une dernière observation automatique connue. |

- Une saisie manuelle inférieure au dernier relevé automatique fiable déclenche un avertissement non bloquant avec confirmation explicite.
- À réception d'une nouvelle observation automatique admissible après rétablissement du lien, la source métier redevient `AUTO_BUS`. Les observations invalides, périmées ou simulées dans le contexte d'un véhicule réel ne déclenchent pas cette bascule. La qualification de la précision et de la disponibilité relève de J7 ; « certifié » ne signifie pas homologué par Blobora.
- Conserver la valeur inconnue si aucun relevé n'existe ; l'échéance calendaire reste évaluée indépendamment. Réutiliser la même référence pour les futurs consommateurs autorisés (trajets, pleins, entretiens) plutôt que créer des kilométrages maîtres indépendants ; les relevés historiques restent attachés à leur opération et à leur provenance.

## 3. Modèle de données métier (pré-contrat)

Les noms ci-dessous décrivent les champs demandés, pas un schéma JSON ni un endpoint déjà publié. Chaque entretien appartient à un seul véhicule ; l'identité et l'appartenance sont contrôlées même hors connexion locale et au moment de chaque réconciliation.

| Champ | Exigence |
|---|---|
| `id` | UUID v4 stable généré à la création, côté Launcher ou web. |
| `type` | Vidange, courroie de distribution, embrayage, plaquettes de frein, contrôle technique ou personnalisé ; identifiants stables à définir indépendamment des traductions. |
| `label` | Libellé libre complémentaire (p. ex. « Plaquettes avant »). |
| `dueDate` | Date cible ISO 8601, optionnelle. |
| `dueKm` | Kilométrage cible, optionnel. Au moins l'un de ces deux critères d'échéance est obligatoire. |
| `reminderOffsetDays` | Seuil anticipé en jours avant `dueDate`, optionnel et individuel (2, 15, 30...). |
| `reminderOffsetKm` | Seuil anticipé en kilomètres avant `dueKm`, optionnel et individuel (100, 500, 1000...). |
| `recurrence` | Intervalle optionnel en mois et/ou kilomètres pour l'échéance suivante. |
| `notes` | Notes libres optionnelles (référence de pièce, garage, huile...). |
| `status` | `ACTIVE`, `COMPLETED` ou `ARCHIVED`. |
| `completionInfo` | Renseigné si `COMPLETED` : `completedAt` (date réelle de réalisation) et `completedKm` (kilométrage réel de réalisation). |
| `syncMetadata` | `createdAt` et `updatedAt` (UTC), `origin` (`LAUNCHER` ou `PORTAL`), `syncState` (`SYNCED`, `PENDING_PUSH`, `CONFLICT` ou `DUPLICATE_CANDIDATE`), `version` (compteur incrémental). |

Les deux formulaires exposent exactement les mêmes champs et activations d'échéance (date et/ou km), seuils calendaires présentables en jours/mois, seuils en km, récurrence et notes. Les options, valeurs par défaut, limites numériques et règles de normalisation doivent être fixées une seule fois dans le contrat partagé. Aucun champ sans échéance associée ne déclenche une alerte.

## 4. Rappels, réalisation et renouvellement

### Rappels

Sur un entretien `ACTIVE`, évaluer les critères disponibles selon une règle **OU** (premier terme atteint) ; afficher prioritairement l'état le plus urgent :

- **Échu / Dépassé** : date actuelle supérieure ou égale à `dueDate` OU `currentOdometerKm` supérieur ou égal à `dueKm`.
- **À prévoir** : date actuelle supérieure ou égale à `dueDate - reminderOffsetDays` OU `currentOdometerKm` supérieur ou égal à `dueKm - reminderOffsetKm`, lorsqu'il existe un seuil associé et que l'entretien n'est pas déjà échu.
- Les dates, distances ou seuils absents ne constituent pas des critères atteints. Les états d'échéance sont calculés, distincts du statut métier et de l'état de synchronisation. Un entretien clôturé ou archivé ne génère pas de rappel actif.

Utiliser le widget WID-06 de l'accueil (carte « À renseigner » du prototype) pour afficher en priorité les rappels, avec distinction visuelle/lisible entre « À prévoir » et « Dépassé ». Permettre le report temporaire d'une notification (snooze) sans déplacer les échéances réelles ni modifier le statut métier.

### Marquer comme effectué

Sur le Launcher comme sur Portal :

1. Préremplir la date de réalisation avec la date du jour et le kilométrage avec `currentOdometerKm` s'il est connu ; ces valeurs restent modifiables.
2. Renseigner `completionInfo` ; passer la fiche à `COMPLETED` et la conserver dans l'historique (sans confondre présence dans l'historique et statut `ARCHIVED`).
3. Si une récurrence est configurée (ou proposée explicitement et acceptée), créer une nouvelle fiche `ACTIVE` avec un nouvel UUID, échéance calculée à partir des valeurs réelles de réalisation : date de réalisation + intervalle en mois et/ou km de réalisation + intervalle en km. Conserver les mêmes seuils de rappel. Ne pas repartir de l'ancienne échéance.
4. Persister clôture et renouvellement de manière transactionnelle ; les retries de synchronisation ne doivent pas produire une seconde échéance suivante.

L'accès complet au formulaire sur le Launcher est une exigence du lot. Aucune interaction n'est requise pendant la conduite ; les éventuelles restrictions ergonomiques en roulage feront l'objet d'un arbitrage et d'une PR distincte.

## 5. Synchronisation bidirectionnelle

### Cycle de vie, réseau et énergie

Utiliser une file locale persistante, bornée et résistante aux coupures d'alimentation, avec reprise idempotente ; un échec réseau ne supprime ni une saisie ni une opération en attente. Les seules fenêtres d'exécution automatique réseau sont celles où le Launcher est déjà actif :

1. démarrage ou sortie de veille par l'usage/contact véhicule ;
2. création, modification ou clôture : persister immédiatement et tenter l'envoi si réseau disponible ;
3. passage vers un réseau Internet validé, avec test d'atteignabilité de l'API Auto Cloud (la seule présence Wi-Fi/4G ne suffit pas) ;
4. reprise automatique sur micro-coupure avec backoff exponentiel, limitée à la fenêtre active.

Aucun `WakeLock` ni alarme/tâche de synchronisation réveillant l'autoradio en veille profonde. Suspendre les tentatives à la mise en veille et reprendre à l'activité suivante. Les modifications côté Portal sont conservées dans Auto Cloud et propagées au Launcher à sa prochaine fenêtre de connectivité active ; aucun push ne doit réveiller le matériel.

Réutiliser les principes des contrats [appairage J2-03](../contracts/device-pairing/v1/README.md), [upload GPX J2-05](../contracts/trip-gpx-upload/v1/README.md) (consentement séparé, reprise, idempotence et file persistante) et [erreurs partagées](../contracts/errors/v1/README.md), pas leurs opérations spécialisées. Le nouveau contrat d'entretiens versionné doit préciser le protocole bidirectionnel, les limites, les révisions de base, ACK, identifiants d'opération, rejeux, reprises, marqueurs de retrait et migrations ; ni GPX ni package de configuration J2-04 ne sont le format d'échange des entretiens.

### Doublons et conflits

| Cas | Détection | Comportement exigé |
|---|---|---|
| `DUPLICATE_CANDIDATE` | Fiches `ACTIVE` distinctes (UUID différents), de même type et même véhicule, créées de part et d'autre depuis la dernière réconciliation. | Conserver les deux, signaler les deux sur les interfaces, présenter côte à côte ; laisser choisir celle à conserver ou confirmer deux opérations distinctes. Ne retirer l'entrée rejetée qu'après arbitrage explicite, sans résurrection lors d'un rejeu. |
| `CONFLICT` | Même UUID, versions divergentes modifiées indépendamment depuis la même dernière version synchronisée. | Préserver les deux versions locale et distante et permettre de choisir la version à conserver depuis l'une ou l'autre interface. Propager l'arbitrage, sans « dernier écrivain gagne » silencieux. |

Les reprises et résolutions elles-mêmes sont idempotentes. Une confirmation de deux opérations distinctes doit rester effective lors des synchronisations futures. Le contrat doit aussi couvrir les courses de clôture/renouvellement, archivage et édition concurrente ; les horodatages client seuls ne suffisent pas à décider d'un conflit.

### Alerte de non-synchronisation prolongée

- Le seuil `syncAlertThreshold` (heures ou jours d'utilisation sans synchronisation) est réglable sur le Launcher et synchronisé avec Portal.
- Comparer `lastLauncherBootAt` (dernier démarrage actif) et `lastSuccessfulSyncAt` (dernière synchronisation complète réussie). Ne déclencher l'alerte qu'au-delà du seuil depuis ce démarrage si aucune synchronisation complète n'a réussi depuis lors. Une synchronisation partielle ou une simple connexion réseau ne valent pas succès.
- Aucun décompte pendant le stationnement en veille prolongée. L'objectif est de présenter des deux côtés « Synchronisation Blobora Auto Cloud en attente depuis [durée] » sans faux positif.
- **Point à arbitrer (A1) :** lorsque l'autoradio est totalement hors ligne, Portal ne peut observer ni son réveil ni l'avancement du délai. La restitution simultanée demandée n'est pas garantie dans ce cas. Proposition : mesurer le temps actif sans compter la veille ; Portal indique que l'état est inconnu/non confirmé à défaut d'information récente, puis affiche l'alerte lorsque l'état est communicable. Aucun réveil forcé ni déduction d'activité à partir de la dernière synchronisation. Règle précise à valider avec Eric avant contrat.

## 6. Intégrité, autorisations et confidentialité

- Persistance locale immédiate et transactionnelle (fiche, historique, opérations en attente), y compris en cas de coupure brutale de l'alimentation. Stockage app-privé, sans données privées dans un pack véhicule communautaire.
- Conserver les horodatages techniques en UTC ; distinguer les dates d'entretien saisies par l'utilisateur et les observations horodatées. UTC évite l'ambiguïté de fuseau mais ne corrige pas une horloge décalée avant GPS/NTP : ne pas inventer une heure fiable ni utiliser l'horloge client comme seule preuve d'ordre ou de version.
- Appliquer le [modèle d'accès Cloud](components/cloud/ACCESS_CONTROL.md). Portal reste l'autorité d'identité ; chaque lecture et mutation est autorisée pour un véhicule explicitement associé, sans faire confiance à un UUID fourni par le client. Prévoir des permissions métier d'entretien et des scopes d'appareil distincts, minimum nécessaire, consentis et révocables ; ni `cloud.acceder`, ni le scope `vehicle.read`, ni `trip.gpx.upload` n'autorisent implicitement ces mutations. N'accorder aucun accès réel avant les contrôles requis par J2-03 et l'association qualifiée J7.
- La modification des fiches/du kilométrage de référence applicatif est une écriture de données métier, jamais une commande au véhicule ni une modification de son totalisateur. `vehicle.write`, `obd.write` et `can.write` restent désactivés.
- Protéger les données par véhicule, en transit et au repos, avec rétention, export/suppression et audit conformes à CLD-12 sans contenu privé dans les logs. Refuser les requêtes anonymes, non autorisées ou révoquées ; aucune donnée personnelle dans les exemples synthétiques. La rétention hors ligne en cas de changement de véhicule/compte doit être spécifiée sans exposer les données à un autre principal.

## 7. Recette à réaliser (aucune validation acquise)

Les scénarios suivants constituent des critères de sortie futurs, à décliner en fixtures synthétiques et tests de compatibilité des producteurs/consommateurs, règles métier Kotlin/Portal, intégration API et qualifications opportunes : émulateur API 28/36, navigateur et matériel réel séparément.

| ID | Scénario | Résultat attendu |
|---|---|---|
| ENT-AC-01 | Créer une fiche hors ligne Launcher et une autre sur Portal ; reconnecter le Launcher. | Échange bidirectionnel, mêmes UUID/champs/versions sur les deux côtés ; pas de perte ni recréation après retries. |
| ENT-AC-02 | Créer séparément deux vidanges `ACTIVE` du même véhicule. | Alerte et comparaison des deux ; choix explicite de l'une ou confirmation des deux, propagation et absence de résurrection. |
| ENT-AC-03 | Couper OBD/bus puis revenir à une observation admissible. | Champ manuel accessible immédiatement ; avertissement et confirmation si valeur inférieure au dernier relevé auto fiable. Retour automatique de la source ; signal inconnu, invalide, périmé ou simulé non assimilé à une mesure réelle. |
| ENT-AC-04 | Autoradio éteint 15 jours, seuil 24 h ; redémarrer sans réseau. | Pas d'alerte intempestive due au stationnement ; alerte locale seulement au-delà du seuil d'activité sans succès ; restitution Portal selon A1 validé ; aucun réveil réseau intempestif. |
| ENT-AC-05 | Clôturer une fiche récurrente depuis chaque interface. | Date/km préremplis et corrigibles ; fiche conservée dans l'historique ; nouvelle fiche basée sur la réalisation et seuils conservés ; une seule échéance suivante après rejeu. |
| ENT-AC-06 | Modifier le même UUID indépendamment dans les deux clients. | Les deux versions conservées et affichées, arbitrage explicite propagé et stable après retries. |
| ENT-AC-07 | Tester échéance date seule, km seul, double échéance, égalité au seuil, km inconnu, fiche effectuée et snooze. | Même validation et même résultat sur Android/Portal ; priorité à l'échéance atteinte ; snooze sans modification de l'échéance. |
| ENT-AC-08 | Couper brutalement l'alimentation lors d'une saisie, clôture ou synchro ; redémarrer hors ligne puis reconnecter. | Persistance atomique, historique intact, aucune entrée perdue/doublée ; backoff sans réveiller l'appareil. |
| ENT-AC-09 | Tester anonyme, lecteur, éditeur, autre véhicule, révocation, grant sans scope et données synthétiques. | Refus et isolation par véhicule selon le contrat ; aucune fuite ni écriture véhicule, aucune confusion synthétique/réelle. |
| ENT-AC-10 | Horloge décalée, changement de fuseau, dates de fin de mois et reconnexions répétées. | Pas de perte ni d'écrasement silencieux ; dates et versions cohérentes selon les règles du contrat, alerte et seuils déterministes. |

Une CI ou un simulateur ne constitue pas une preuve de mise en veille matérielle, de l'existence d'un totalisateur réel ou d'une validation routière. Ne reporter les preuves dans [ACCEPTANCE_TESTS.md](../ACCEPTANCE_TESTS.md) qu'une fois la recette réellement exécutée et la PR fusionnée.

## 8. Arbitrages ouverts et découpage

Avant le contrat machine-readable, fixer avec Eric :

- **A1 — délai d'alerte et visibilité Portal :** règle exacte de redémarrage, veille, temps actif et état observable à distance (section 5) ; condition de recette ENT-AC-04.
- **A2 — dates et champs :** convention de date calendaire/fuseau de référence, conversion éventuelle des seuils présentés en mois vers les jours, fin de mois pour la récurrence, valeurs par défaut/limites, clôture avec odomètre inconnu, comportement en cas de correction ou remplacement du totalisateur.
- **A3 — réconciliation :** arbitrage de relevés manuels concurrents et de plusieurs appareils, rôles autorisés à arbitrer/retirer, durée de rétention des retraits, sémantique du type personnalisé pour la détection des doublons, stratégie de reprise et borne de file.
- **A4 — cycle de vie :** politique de confidentialité hors connexion et lors d'une révocation/changement de véhicule, permissions et scopes métier distincts de l'accès matériel.

Ces détails ne sont pas de nouvelles fonctionnalités décidées : les cas non tranchés ne doivent pas être implémentés par supposition. Rechercher et auditer les solutions open source de persistance et de synchronisation avant choix technique ; aucune dépendance n'est introduite ici.

Le contrat transversal est planifié par CLD-13 ; CLD-14 concerne l'intégration Portal et LCH-14/LCH-15 l'implémentation embarquée. Voir les roadmaps [Cloud](components/cloud/ROADMAP.md) et [Launcher](components/launcher/ROADMAP.md). Le contrat et les tests synthétiques ne rouvrent pas le gate J2 déjà satisfait pour son périmètre initial ; il s'agit d'un nouveau flux métier, avec un gate spécifique avant accès aux données réelles. Les tâches restent planifiées, sans modification du sprint en cours.
