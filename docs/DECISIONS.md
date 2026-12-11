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
