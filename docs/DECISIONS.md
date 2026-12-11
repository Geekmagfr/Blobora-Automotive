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
