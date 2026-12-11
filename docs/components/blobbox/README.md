# Blobbox — cadrage fonctionnel

## Rôle
Créer un matériel complémentaire capable de connecter des périphériques (par exemple des caméras) et de fournir la puissance de calcul que l'autoradio ne peut pas offrir.

## Exemple d'usage envisagé
Analyser les images des caméras pour reconnaître et interpréter des panneaux routiers. Cet exemple est une intention produit, pas une fonction validée ou un système homologué d'aide à la conduite.

## Données véhicule et approvisionnement
L'accès OBD-II/EOBD standard en lecture seule est prioritaire avec un adaptateur commercial traçable. Les PIDs et la compatibilité exacte doivent être confirmés sur le véhicule. La passerelle VAN/CAN reste différée : disponibilité, révisions, firmware, émissions possibles sur le bus, sécurité du réseau et validation sur banc doivent être documentés avant intégration. L'étude peut comparer une carte commerciale à une conception propre, sans présumer du choix.

Voir le [plan passerelle véhicule](../../hardware/vehicle-gateway-plan.md) pour l’OBD-II/EOBD et l’audit VAN/CAN, ainsi que la [comparaison préliminaire des plateformes Blobbox](hardware-platform-review.md). La sélection du calculateur reste conditionnée à la définition de la charge caméra/IA, du budget électrique et du coût complet.

## Points de conception à traiter
Carte et processeur, accélération IA, alimentation et protections automobiles, entrées/sorties, caméras compatibles, boîtier et thermique, firmware, protocole d'échange, sécurité, mise à jour et mode de récupération.

## À compléter depuis le cahier des charges individuel
Exigences matérielles, environnement, contraintes de montage, périphériques, précision/latence, modes de panne, budget, fabrication, validation et critères d'acceptation.