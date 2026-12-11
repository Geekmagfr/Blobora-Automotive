# Comparaison préliminaire des plateformes Blobbox

**Relevé des sources :** 11/12/2026. **Statut :** présélection documentaire, aucun matériel acheté, disponible localement vérifié, ou testé.  
**Frontière :** ce calculateur fournit le calcul et les interfaces de périphériques Blobbox. Il est distinct de l’adaptateur OBD-II commercial décrit dans le [plan passerelle véhicule](../../hardware/vehicle-gateway-plan.md). Ils peuvent être retenus séparément.

## Besoin encore à spécifier

Le rôle général est de connecter des périphériques (notamment des caméras) et d’ajouter du calcul que l’autoradio ne fournit pas. L’exemple de lecture de panneaux n’est ni validé ni homologué. Avant une sélection ferme, définir au minimum : nombre/type/résolution des caméras, débit et latence, modèle IA et précision visée, mémoire/stockage, sorties, temps de démarrage, budget électrique avec veille, refroidissement, dimensions, budget complet et durée de maintenance attendue.

Sans ces critères, TOPS et fréquence CPU ne prédisent ni la précision ni la latence du pipeline réel. La comparaison ci-dessous forme une liste courte réversible, sans classement définitif.

## Candidats commerciaux

| Plateforme | Capacités fabricant | Prix publié consulté | Disponibilité / cycle de vie | Usage envisagé et réserves |
|---|---|---|---|---|
| **Raspberry Pi Compute Module 5 (CM5)** | BCM2712, CPU Arm Cortex-A76 ×4 à 2,4 GHz ; RAM 2/4/8/16 Go, eMMC 0/16/32/64 Go ; interfaces selon carrier, dont PCIe et caméra MIPI. | Brief fabricant publié en septembre 2026 : variante sans radio, 4 Go / 32 Go eMMC à 135 USD ; 8 Go Lite (sans eMMC) à 165 USD. Kit de développement complet CM5 Wireless 4 Go / 64 Go, IO Board, boîtier, refroidisseur, antenne et alimentation : prix catalogue 195 USD. Prix fabricant en USD, hors TVA/import, livraison et conversion. | Le fabricant annonce une production CM5 jusqu’à au moins janvier 2036. Prix catalogue consulté ; stock et prix livré chez les distributeurs français non vérifiés au 11/12/2026. | **Candidat de prototypage généraliste** pour Linux, E/S et caméra, si la charge CPU/GPU suffit. Le module seul n’est pas un système complet : carrier, stockage si Lite, alimentation et thermique sont à chiffrer. Pas de NPU dédiée annoncée dans les caractéristiques consultées. |
| **NVIDIA Jetson Orin Nano Super Developer Kit** | 8 Go LPDDR5 ; jusqu’à 67 TOPS INT8 creux / 33 TOPS denses annoncés ; modes de puissance du module annoncés 7/15/25 W selon configuration. | Le FAQ officiel affiche 399 USD pour le kit ; l’article de lancement officiel annonçait 249 USD. Ces publications officielles divergent : prix effectif à confirmer chez un distributeur avant toute comparaison. Le prix de module affiché pour 1 000 pièces n’est pas un prix d’achat unitaire du système. | Devis et stock de distributeurs régionaux non vérifiés au 11/12/2026. NVIDIA précise que les Developer Kits sont destinés au développement et ne sont pas des produits de production. | **Candidat de prototypage vision/IA accéléré** lorsque le modèle et la cadence justifient le GPU/NPU de la plateforme. Sa puissance et son refroidissement augmentent les exigences d’alimentation/thermique. Le kit de développement ne doit pas être installé tel quel comme produit automobile. |
| **Carte Blobbox conçue par Blobora** | Architecture ouverte : module de calcul ou SoM, carrier spécifique, alimentation, E/S caméra/réseau/stockage et boîtier. Permettrait d’adapter le format et les interfaces au montage final. | Aucun prix fiable : pas d’architecture retenue, de BOM, de devis ni de volume. Coût NRE et qualification à inclure séparément du prix de fabrication. | Approvisionnement des composants, doubles sources, délais, minimums de commande, remplacements et fin de vie inconnus. À documenter par composants seulement après exigences et sélection de SoM. | **Option de production conditionnelle**, pas une base de prototype nécessaire à ce stade. Exige conception électronique, prototype, validation électrique/EMC, thermique, environnement, fabrication, mises à jour et support. Le coût et le risque ne sont pas présumés inférieurs à ceux d’une solution commerciale. |

## Recommandation provisoire et critères de décision

1. **Ne pas acheter ni figer une carte sur ce seul comparatif.** La charge caméra/IA, la puissance disponible en veille et la cible d’industrialisation ne sont pas spécifiées.
2. Pour une première preuve logicielle si du matériel devient accessible, comparer un **kit CM5 complet** comme base Linux/E/S et un **Jetson Orin Nano Super Developer Kit** pour une charge visuelle accélérée. Mesurer le même pipeline sur les deux : cadence, latence p95, précision sur jeu de données identifié, RAM/stockage, watts au démarrage/charge/veille, température et reprise après coupure.
3. Ne passer au carrier propre qu’après stabilisation du SoM, des caméras, des puissances et du budget, et comparaison chiffrée avec une carte commerciale. Toute alimentation automobile nécessite une étape de conception et de validation séparée ; les caractéristiques des kits secteur ne valent pas qualification automobile.
4. Garder l’adaptateur OBD-II comme équipement séparé : il apporte les observations véhicule standardisées ; il ne remplace ni le calculateur Blobbox ni une passerelle VAN/CAN.

## Approvisionnement à vérifier avant toute commande

- CM5 : obtenir un devis TTC livré auprès d’au moins deux distributeurs desservant la France, avec la variante exacte, stock, date de livraison, garantie/retour et disponibilité du kit IO complet. Le prix catalogue fabricant n’établit pas le stock du distributeur.
- Jetson : demander un devis TTC livré et vérifier si l’offre correspond au Developer Kit ou à un module/carrier de production ; relever référence, révision, disponibilité, durée de support et conditions de garantie. Résoudre l’écart 249 / 399 USD à la source commerciale.
- Pour chaque option : préciser accessoires, alimentation automobile, refroidissement, boîtier, caméras, stockage, droits logiciels, cycles de mise à jour et coût de maintenance.
- Aucun achat, test de performance ou essai en véhicule n’est revendiqué par cette comparaison.

## Sources primaires consultées le 11/12/2026

- [Documentation Raspberry Pi Compute Module](https://www.raspberrypi.com/documentation/computers/compute-module.html) — caractéristiques, options et recommandations de modules.
- [Brief fabricant CM5, publié en septembre 2026 (PDF)](https://pip-assets.raspberrypi.com/categories/944-raspberry-pi-compute-module-5/documents/RP-008181-DS-11-cm5-product-brief.pdf) — variantes, prix catalogue et durée de production.
- [Brief du kit de développement CM5 (PDF)](https://pip-assets.raspberrypi.com/categories/944-raspberry-pi-compute-module-5/documents/RP-008185-DS-6-dev-kit-product-brief.pdf) — contenu et prix du kit.
- [FAQ NVIDIA Jetson](https://developer.nvidia.com/embedded/faq) — capacités annoncées, guidance puissance et restriction des kits de développement.
- [Annonce NVIDIA du Jetson Orin Nano Super](https://developer.nvidia.com/blog/nvidia-jetson-orin-nano-developer-kit-gets-a-super-boost/) — capacités et prix de lancement ; l’écart avec le FAQ à 399 USD est conservé comme incertitude à vérifier.
