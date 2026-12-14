# Fiche technique — Peugeot 307 1.6 HDi 90/110 et boîte BE4R/5L (phases I et II)

**Provenance : `documented`.** Données transmises par Eric le 14/12/2026 (documents de travail « Caractéristiques Peugeot 307 Phase 1 », puis « Spécifications et comparatif phase 1 & 2 »), d'après la documentation d'atelier PSA et la Revue Technique Automobile ETAI RTA B707.5. Ce sont des **caractéristiques constructeur**, pas des mesures de la voiture d'Eric : elles servent de base de travail au futur pack véhicule ([ID-13](../ideas/vehicle-profile-packs.md)) et au simulateur ([ID-11/12](../ideas/dynamic-simulator-gear-advisor.md)).

Cette fiche complète le [profil Peugeot 307 SW 2004](peugeot-307-2004-aee2001.md), qui reste la référence pour l'identification de l'exemplaire, les réseaux et la validation. La règle de ce profil s'applique : **le code moteur, la boîte et la monte pneumatique de la voiture d'Eric restent à relever sur l'exemplaire** ; la désignation commerciale « 1.6 HDi 110 » ne suffit pas à les figer.

## 1. Moteurs

| Caractéristique | 1.6 HDi 90 ch (`DV6ATED4` / `9HX`) | 1.6 HDi 110 ch (`DV6TED4` / `9HY`-`9HZ`) |
|---|---|---|
| Cylindrée, architecture | 1 560 cm³, 4 cylindres en ligne, 16 soupapes | identique |
| Alésage × course | 75,0 × 88,6 mm | identique |
| Suralimentation | turbo à géométrie fixe + échangeur | turbo à géométrie variable (Garrett GT15) + échangeur |
| Puissance maximale | 90 ch (66 kW) à 4 000 tr/min | 109–110 ch (80–81 kW) à 4 000 tr/min |
| Couple maximal | 215 Nm à 1 750 tr/min | 240 Nm (260 Nm en *overboost*) à 1 750 tr/min |
| Ralenti | ≈ 800 tr/min | ≈ 800 tr/min |
| Régime maximal (coupure d'injection) | 4 800 tr/min | 4 800 tr/min |
| Boîte | manuelle 5 rapports BE4R/5L | manuelle 5 rapports BE4R/5L |
| Pneumatiques de série | 195/65 R15 (circonférence de roulement ≈ 1 935 mm) | 205/55 R16 (≈ 1 930 mm) |

## 2. Démultiplication BE4R/5L, pont 19 × 72

Les deux versions partagent l'étagement long `5L` et le pont 19/72 = 0,2639. L'écart de développement entre les montes 15" et 16" est inférieur à 0,3 %.

| Rapport | Pignons (menant × mené) | Rapport de boîte | Démultiplication totale | km/h à 1 000 tr/min |
|---|---|---|---|---|
| 1re | 11 × 38 | 0,2895 | 0,0764 | **8,85** |
| 2e | 23 × 43 | 0,5349 | 0,1412 | **16,35** |
| 3e | 27 × 31 | 0,8710 | 0,2298 | **26,62** |
| 4e | 45 × 37 | 1,2162 | 0,3209 | **37,18** |
| 5e | 47 × 31 | 1,5161 | 0,4001 | **46,35** |

Formule : km/h à 1 000 tr/min = démultiplication totale × circonférence de roulement (m) × 60. Les valeurs du tableau correspondent à la circonférence de 1 930 mm (monte 16") ; avec 1 935 mm on obtient 8,87 / 16,39 / 26,68 / 37,26 / 46,45.

### Marche arrière

Données transmises par Eric le 14/12/2026 (document « Spécifications de la marche arrière — Peugeot 307 1.6 HDi (boîte BE4R/5L) »), mêmes sources que le reste de la fiche (RTA B707.5, documentation d'atelier PSA), pour les deux boîtes `20DM75` (90 ch) et `20DM69` (110 ch).

| Paramètre | Valeur |
|---|---|
| Type | rapport **non synchronisé**, à denture droite, avec pignon intermédiaire inverseur |
| Pignons (menant × intermédiaire × mené) | **12 × 31 × 40** ; l'inverseur change le sens de rotation, pas le rapport |
| Rapport de boîte (12 / 40) | 0,3000 |
| Démultiplication totale (× pont 0,2639) | 0,0792 |
| km/h à 1 000 tr/min | **9,17** (montes 15" et 16") |

La marche arrière tire très légèrement plus long que la 1re (8,85 km/h à 1 000 tr/min). Le calcul à partir des pignons (12/40 × 19/72 × 1,930 m × 60 = 9,17) retrouve la valeur annoncée.

| Régime | 800 *(ralenti)* | 1 000 | 1 500 | 1 750 *(couple maxi)* | 2 500 | 4 000 *(puissance maxi)* | 4 800 *(coupure)* |
|---|---|---|---|---|---|---|---|
| Vitesse en marche arrière | 7,3 km/h | 9,2 | 13,8 | 16,0 | 22,9 | 36,7 | **44,0** *(théorique)* |

Repères d'utilisation : 7,3 km/h correspond à une manœuvre au ralenti sans accélérer ; 13,8 km/h est déjà une manœuvre rapide.

## 3. Régimes repères et vitesses par rapport

Seuils du bloc DV6 : 1 000 tr/min (reprise, sous la plage efficace du turbo), 1 750 (couple maximal), 2 500 (croisière autoroutière), 4 000 (puissance maximale), 4 800 (coupure d'injection).

| Rapport | 1 000 | 1 750 *(couple maxi)* | 2 500 *(croisière)* | 4 000 *(puissance maxi)* | 4 800 *(coupure)* |
|---|---|---|---|---|---|
| 1re | 8,9 km/h | 15,5 | 22,1 | 35,4 | **42,5** |
| 2e | 16,4 | 28,6 | 40,9 | 65,4 | **78,5** |
| 3e | 26,6 | 46,6 | 66,6 | 106,5 | **127,8** |
| 4e | 37,2 | 65,1 | 93,0 | 148,7 | **178,5** |
| 5e | 46,4 | 81,1 | 115,9 | 185,4 (1) | *(222,5 théorique)* |

(1) En 5e, la vitesse maximale homologuée est limitée par la traînée aérodynamique : ≈ 179 km/h (90 ch) et ≈ 188 km/h (110 ch).

Repères en 5e : 80 km/h ≈ 1 725 tr/min · 90 km/h ≈ 1 940 · 110 km/h ≈ 2 375 · 130 km/h ≈ 2 805.

**Variante MCP6** (phase II seulement, fin de carrière, 110 ch FAP, boîte manuelle pilotée 6 rapports) : 6e ≈ 48,5 km/h à 1 000 tr/min (≈ 2 680 tr/min à 130 km/h). Non concernée par la voiture d'Eric (2004, boîte manuelle déclarée) ; seule la 6e est donnée, la variante n'est pas exploitable telle quelle.

### Combiné d'instruments

Relevé par lecture d'une image du combiné 307 fournie par Eric le 14/12/2026 (texture du modèle 3D, non versionnée ici ; provenance `documented`, lecture visuelle) :

| Cadran | Graduation |
|---|---|
| Compteur de vitesse | 0 à **220 km/h** ; chiffres tous les 20 km/h (10, 30 … 210), graduations de 5 km/h, deux graduations après 210 |
| Compte-tours | 0 à **6 000 tr/min** (« tr/min × 100 », chiffres 0 à 60) ; zone rouge d'environ 5 400 à 6 000 tr/min, début lu à une graduation près |
| Température d'eau | chiffres 70 et 90 °C, zone rouge en fin d'échelle |
| Carburant | 0, ½, 1 ; zone rouge sur la réserve |

La zone rouge du cadran est au-delà de la coupure d'injection (4 800 tr/min) : le moteur ne l'atteint pas en fonctionnement normal. L'image doit correspondre au combiné réellement monté sur la voiture d'Eric (version Diesel) ; à confirmer d'un coup d'œil sur le véhicule.

## 4. Phase I et phase II

D'après le second document d'Eric, le 1.6 HDi ne présente **aucune différence mécanique interne ni d'étagement de boîte** entre la phase I (2004 – 06/2005 pour ce moteur) et la phase II (07/2005 – 2008) : puissance, couple et régimes par rapport sont identiques. Le restylage de juin/juillet 2005 touche la dépollution, l'architecture électronique et l'offre de motorisations.

| Élément | 307 phase I (2004 – 06/2005) | 307 phase II (07/2005 – 2008) |
|---|---|---|
| Moteur | `DV6TED4` (110 ch) ; `DV6ATED4` (90 ch) en fin de série | `DV6ATED4` (90 ch) ; `DV6TED4` (110 ch) |
| Puissance, couple, régimes | identiques (90 ch / 215 Nm ; 110 ch / 240–260 Nm) | identiques |
| Boîte manuelle 5 rapports | BE4R/5L, pont 19 × 72, étagement identique | BE4R/5L, pont 19 × 72, étagement identique |
| Boîte pilotée | non disponible | MCP6 (6 rapports, fin de carrière, 110 ch FAP) |
| Dépollution | Euro 3 / Euro 4 selon la source ; 110 ch `9HY` sans FAP ou `9HZ` avec FAP | Euro 4 ; 110 ch `9HZ` FAP généralisé ; 90 ch `9HX` sans FAP ou `9HV` (`DV6TED4BU`) avec FAP |
| EGR et admission | vanne EGR électrique simple | vanne EGR électrique avec recopie de position, double doseur d'air (régénération FAP) |
| Calculateur moteur | Bosch EDC16C34, rampe commune 1 600 bar | Bosch EDC16C34, faisceau et brochage spécifiques |
| Multiplexage | **VAN / CAN** | **Full CAN** (BSI, ABS/ESP Bosch 8.0) |
| Revue technique | RTA 411 / RTA 678.1 selon la source (bloc DV6 détaillé dans la B707.5) | RTA B707.5 |

Conséquences pour Blobora :
- **Pack et simulateur** : un seul profil de transmission 1.6 HDi BVM5 couvre les deux phases. La variante MCP6 serait un profil distinct (six rapports, seule la 6e est connue).
- **Réseaux** : la phase sépare deux profils électroniques incompatibles (faisceaux, brochages, stratégies BSI). Un pack « 307 1.6 HDi » doit donc distinguer la phase pour la section `networks` et l'apprentissage des commandes, pas pour `powertrain`. Cela conforte l'hypothèse VAN/CAN du [profil de la voiture d'Eric](peugeot-307-2004-aee2001.md), à confirmer sur l'exemplaire (autoradio RD3 ou RD4, BSI).
- **Identification** : sur une 307 de mi-2004, la présence d'un FAP (`9HY` ou `9HZ`) se relève sur l'exemplaire ; elle ne change pas l'étagement.

## 5. Points à vérifier

Relevés lors de l'intégration ; à trancher avant de figer un pack ou un profil du simulateur.

1. **Phase I / phase II.** Le comparatif (§4) affirme que boîte, pont et étagement sont identiques sur les deux phases, ce qui rend ces données applicables à la voiture d'Eric (phase I, 19/07/2004). Sa source principale reste la RTA B707.5, consacrée à la phase II ; les RTA 411 et 678.1 citées pour la phase I n'ont pas été consultées. Confirmation souhaitable par l'étiquette de boîte, le Service Box (VIN) ou un relevé vitesse/régime (LCH-09).
2. **Note de vitesse maximale.** 188 km/h en 5e correspondent à ≈ 4 056 tr/min, donc légèrement au-delà de 4 000 et non « juste avant » ; 179 km/h donnent ≈ 3 862 tr/min. Cohérent à l'arrondi près, formulation à corriger dans la source.
3. **Circonférences de roulement.** 1 935 et 1 930 mm sont des circonférences de roulement (pneu chargé) ; les circonférences géométriques sont ≈ 1 993 et ≈ 1 985 mm. Utiliser la valeur de roulement pour le calcul vitesse/régime, et la remplacer par une calibration mesurée (LCH-09).
4. **Monte réelle.** La monte de série dépend de la finition (15" en 90 ch, 16" en 110 ch selon la fiche) ; relever la monte effectivement installée.
5. **Coupure à 4 800 tr/min.** Valeur constructeur de régulation ; le profil synthétique actuel du simulateur coupe l'accélération à 4 500 tr/min et gradue le compte-tours à 6 000.
6. **Code moteur.** `DV6TED4` / `9HY`-`9HZ` reste l'hypothèse documentaire du 110 ch ; à confirmer sur la plaque ou par diagnostic, conformément au profil véhicule.
7. **Points secondaires du comparatif.** « Euro 3 » en phase I est à vérifier (le DV6 est en principe homologué Euro 4 dès son lancement en 2004) ; la disponibilité réelle de la MCP6 sur la 307 et la correspondance `9HV` / `DV6TED4BU` ne sont pas recoupées ; aucune incidence sur la voiture d'Eric.
8. **Marche arrière.** Les pignons 12 × 31 × 40 viennent, comme l'étagement avant, de la RTA B707.5 (phase II) ; ils s'appliquent à la phase I sous la même réserve que le point 1. Les 44 km/h à la coupure sont théoriques : dans la pratique, une manœuvre en recul reste bien en dessous.

## 6. Usage dans Blobora Automotive

### Pack véhicule (CORE-10, ID-13)

Les sections du [contrat de pack v1](../../contracts/vehicle-profile-pack/v1/README.md) reçoivent ces données avec la provenance `documented` :

| Section du pack | Contenu issu de cette fiche |
|---|---|
| `technical` (`vehicle.json`) | identité moteur (hypothèse), cylindrée, puissance, couple, monte pneumatique, sources |
| `powertrain` (`powertrain.json`) | pignons et pont, développements par rapport, ralenti, régime de couple maxi, régime de puissance maxi, coupure, circonférence de roulement |

Les schémas métier de ces sections ne sont pas encore définis : aucune structure JSON n'est adoptée par cette fiche. Une calibration mesurée sur la voiture (`measured`) devra primer sur ces valeurs, sans les écraser.

### Simulateur et conseil de rapport (SIM-09, SIM-10, LCH-08, LCH-09)

- Le simulateur utilise aujourd'hui le profil `307-20-hdi-reference` (développements du **2.0 HDi** relevés sur km77 : 9,1 / 16,8 / 27,3 / 38,1 / 47,5). Cette fiche fournit enfin les développements documentés du **1.6 HDi** : 8,85 / 16,35 / 26,62 / 37,18 / 46,35, soit 2 à 3 % plus courts.
- Paramètres candidats pour un futur profil mécanique « 307 1.6 HDi 110 (documentaire) » : ralenti 800, couple maxi 1 750, puissance maxi 4 000, coupure 4 800 tr/min. Le modèle reste synthétique pour l'accélération, le freinage et la traînée : la fiche ne fournit ni courbe de couple ni masse.
- Les régimes repères (1 750 et 2 500 tr/min) sont des bornes candidates pour la politique de conseil de changement de rapport, à arbitrer dans la tâche concernée.
- L'ajout de ce profil au code du simulateur est une tâche à planifier (préfixe SIM), non réalisée par cette documentation.
- **Marche arrière** : le simulateur Auto Cloud de Portal (CLD-24, Cloud 0.9.0) applique déjà ces valeurs à partir du `powertrain.json` de son pack 307 (décisions d'Eric du 14/12/2026).
  - Sous 7,3 km/h : régime au ralenti, embrayage patiné.
  - Au-delà : régime = vitesse × 1 000 / 9,17.
  - Plafond : vitesse limitée à 44 km/h par la coupure d'injection, sans plafond propre.
  - Rapport non synchronisé : en mode lié, R ne s'engage qu'à l'arrêt, et on ne le quitte vers un rapport avant qu'à l'arrêt.
  - Ces états sont transmis au Mode Autoradio par les champs facultatifs `gear`, `gearMode` et `driveStatus` du [canal de télécommande du simulateur v1](../../contracts/simulator-control/v1/README.md). Un simulateur Automotive qui reprendra ce profil devra appliquer les mêmes règles.

## 7. Références

- Revue Technique Automobile ETAI **RTA B707.5** — *Peugeot 307 phase II Diesel (depuis 07/2005), 1.6 16V HDi 90/110 ch et 2.0 16V HDi 136 ch* — ISBN 978-2-7268-7075-4 : [catalogue RTA Peugeot 307](https://fr-rta.haynes.com/collections/rta-peugeot-307), [fiche B707.5](https://www.ma-revue-technique.com/fr/307/1394-307-ii-die-05-revue-technique-peugeot-9782726870754.html).
- Documentation constructeur : [Stellantis Service Box Peugeot](https://public.servicebox.peugeot.com/) (schémas, couples de serrage et références par VIN ; accès restreint).
- Documentation d'atelier PSA (carnets de poche constructeur), citée par la source sans référence précise.
- RTA 411 et RTA 678.1, citées pour la phase I par le second document, sans titre ni ISBN.

Sources citées par les documents d'Eric (dont la fiche marche arrière, qui reprend la RTA B707.5 et les carnets PSA) ; non consultées lors de l'intégration.
