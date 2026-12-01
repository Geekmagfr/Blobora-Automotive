# Cloud — cadrage fonctionnel

## Rôle
Recevoir et conserver dans le Cloud les données produites par le système embarqué, et distribuer à Blobora Automotive des éléments de mise à jour.

## Fonctions décrites à ce stade
- réception de données depuis le système embarqué ;
- stockage de ces données ;
- distribution d'éléments de mise à jour vers les composants Blobora.

## Points de conception à traiter
API et formats, identité et autorisation des appareils, minimisation et rétention des données, chiffrement, disponibilité, observabilité, hébergement, validation d'intégrité/signature des mises à jour, déploiement et rollback.

Le Cloud ne commande pas directement les fonctions du véhicule. Les données et mises à jour sont servies selon les contrats et droits d'accès documentés.

## À compléter depuis le cahier des charges individuel
Modèle de données, rôles, API, sauvegarde/suppression, politique de conservation, objectifs de disponibilité, exploitation, sécurité et critères d'acceptation.