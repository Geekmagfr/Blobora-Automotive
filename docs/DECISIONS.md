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
