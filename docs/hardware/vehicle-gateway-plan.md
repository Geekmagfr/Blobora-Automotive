# Plan passerelle véhicule — priorité OBD-II et audit VAN/CAN

**Statut :** cadrage et critères, aucun matériel choisi ni acheté.  
**Décision de séquencement :** démarrer par les lectures OBD-II/EOBD standard avec un adaptateur commercial de qualité et facile à sourcer. La passerelle VAN/CAN reste une option différée, soumise à un audit matériel/firmware et à une validation sur banc.

## 1. Portée fonctionnelle

La première intégration vise des lectures en lecture seule des PIDs moteur standard disponibles via OBD-II/EOBD : régime, vitesse véhicule lorsque publiée, températures, charge moteur et paramètres similaires. La liste réelle sera établie sur la voiture et selon moteur, marché, calculateur et protocole.

OBD-II n'est pas un accès garanti à tous les calculateurs. Il ne remplace pas l'accès VAN aux fonctions de carrosserie : états de portes, coffre, feux et autres signaux confort ne sont pas promis par cette voie. Aucune commande d'actionneur, effacement de défaut, télécodage ou session de diagnostic constructeur ne fait partie du premier périmètre.

## 2. Parcours prioritaire : adaptateur OBD-II commercial

### Candidat à évaluer

L'OBDLink MX+ est un candidat de référence à évaluer, pas un choix d'achat : le fabricant documente Android, Bluetooth Classic v3, les protocoles OBD-II légiférés, ainsi qu'un lien sans fil chiffré. Sa fiche précise de confirmer la compatibilité du véhicule hors États-Unis. Deux vendeurs français affichent une offre le 11/12/2026 ; cela ne confirme ni leur statut de distributeur agréé, ni la disponibilité après passage en caisse, ni la compatibilité avec notre voiture. Recontrôler prix, stock, référence/révision et conditions avant toute commande.

- [Fiche OBDLink MX+](https://www.obdlink.com/products/obdlink-mxp/)
- [Comparaison officielle des adaptateurs et protocoles](https://support.obdlink.com/support/solutions/articles/43000713351-which-obdlink-adapter-is-right-for-me-)
- [Offre OBDLink France](https://obdlink-france.fr/obdlink-mx-bluetooth-interface-de-diagnostic-compatible-ios-android-et-garantie-3-ans-c2x24744268)

### Vérifications avant sélection ferme

1. Confirmer l'homologation OBD-II/EOBD du modèle exact (Peugeot 307 SW phase 1, année, moteur et marché) et le protocole effectivement utilisé.
2. Sur un véhicule/banc identifié, relever les PIDs standard répondus, leurs unités, valeurs, cadence et périodes d'absence. Ne pas inférer les PIDs disponibles depuis la seule compatibilité de l'adaptateur.
3. Vérifier le Bluetooth réellement exposé par l'autoradio Android (MX+ est Bluetooth Classic, pas BLE), le pairing, les reconnexions, le comportement après veille et la coexistence avec les autres appareils. Prévoir USB OTG seulement si l'adaptateur filaire est retenu et si l'autoradio le supporte.
4. Confirmer l'interface d'intégration autorisée : protocole documenté, API/SDK éventuel, droits d'usage et compatibilité avec notre application. La compatibilité avec l'application OBDLink ou des applications tierces ne prouve pas l'existence d'un SDK réutilisable.
5. Mesurer la consommation au repos et vérifier le réveil, l'endormissement, l'extinction du véhicule et la politique de débranchement. Ne pas laisser un adaptateur branché sans cette vérification.
6. Fixer une liste blanche de requêtes de lecture et des limites de fréquence/timeout. Blobora n'expose pas d'écriture ni d'effacement de défaut.
7. Répéter sur les conditions pertinentes, consigner référence/révision/firmware, véhicule, protocole, résultats, limites et date.

### Risques résiduels OBD-II

- L'adaptateur est branché sur une prise physiquement accessible ; le pairing et l'application doivent être contrôlés, et les secrets/configurations ne doivent pas apparaître dans les logs.
- Une API Blobora en lecture seule ne garantit pas que le firmware de l'adaptateur soit incapable d'émettre des requêtes. Limiter et auditer les requêtes réellement envoyées.
- La compatibilité standard ne garantit ni PIDs constructeur étendus, ni données VAN, ni même tous les PIDs standard sur toutes les motorisations.
- Le comportement d'alimentation peut décharger la batterie si l'adaptateur ne dort pas correctement.


### Comparaison initiale d’approvisionnement OBD-II (11 décembre 2026)

| Option | Éléments documentés | Inconnues / réserves | Position |
|---|---|---|---|
| **OBDLink MX+ — Bluetooth Classic** | Le fabricant documente Android, tous les protocoles OBD-II légiférés, liaison Bluetooth v3 avec chiffrement 128 bits et appairage par bouton. Il publie 62 mA en fonctionnement et 2 mA en mode basse consommation, plage 8–18 V, mises à jour firmware et garantie 3 ans. Un manuel développeur officiel décrit les commandes AT/STN. | La fiche constructeur recommande de vérifier la compatibilité hors États-Unis : confirmer précisément la Peugeot 307 (année, moteur, marché), l’accès OBD-II/EOBD, les PIDs, le pairing avec l’autoradio et la licence/conditions d’usage des commandes. Le manuel de commandes n’est pas à lui seul un SDK Android ni une garantie d’API réutilisable. Les courants sont des spécifications constructeur à mesurer dans notre intégration. Les deux prix et stocks ci-dessous sont des affichages de vendeurs au 11/12/2026, sans commande testée. | **Candidat de référence à évaluer**, non retenu définitivement. Deux canaux affichés ; confirmer vendeur, révision, stock réel, livraison, garantie et retour au moment de l’achat. |
| **OBDLink EX — USB** | Option filaire de la même gamme ; peut éviter le pairing radio et fournit une référence de comparaison côté protocole. | Compatibilité avec l’autoradio Android, USB OTG, alimentation/veille et disponibilité locale à établir ; ne pas supposer que le support PC équivaut au support Android. | Alternative si Bluetooth Classic échoue et si l’hôte accepte l’USB OTG. |
| **Interface OBD-II conçue par Blobora** | Permettrait d’adapter précisément interface hôte, diagnostics, veille et cycle d’approvisionnement ; firmware minimal contrôlable par le projet. | Il faut spécifier et qualifier transceiver(s), protection automobile, alimentation/veille, connecteur, interface USB ou radio, firmware, tests électriques/EMC, mises à jour, fabrication, support et coûts NRE. Pas de BOM ni devis validés à ce stade. | Étude conditionnelle, seulement si le commercial échoue sur un besoin mesuré ou sur la continuité d’approvisionnement, et après chiffrage/validation séparés. |

**Approvisionnement prudent — relevé du 11/12/2026 :** les pages vendeurs consultées affichent : (1) [OBDLink France](https://obdlink-france.fr/obdlink-mx-bluetooth-interface-de-diagnostic-compatible-ios-android-et-garantie-3-ans-c2x24744268), 145 € TTC, « En stock : Expédié sous 24h », garantie constructeur annoncée 3 ans ; (2) [eFlexFuel France](https://eflexfuel.com/fr/obdlink-mx-obd-reader), 189 €, livraison gratuite et délai annoncé de 2–5 jours ouvrés, avec garantie 5 ans après enregistrement. Ces pages ne prouvent pas l’inventaire réel, l’éligibilité de Blobora aux garanties, le coût au panier, ni un statut de distributeur agréé. Elles fournissent deux pistes d’approvisionnement datées, pas une validation d’achat. Vérifier disponibilité, référence/révision, firmware livré, prix final TTC + frais, délai, retours/garantie et origine au moment de l’achat. Prévoir un adaptateur commercial de référence pour le banc ; aucun achat n’est engagé.

**Conception propre — seuil de déclenchement :** ouvrir l’étude électrique seulement si (a) aucun produit commercial traçable n’est disponible durablement, (b) l’interface hôte/firmware ne peut pas être intégrée selon ses conditions, ou (c) les mesures de veille, de reconnexion, de sécurité ou de données ne satisfont pas les critères OBD-II. La conception n’est pas présumée moins chère ni plus sûre. Comparer coût récurrent, NRE, validation/conformité, réparabilité, maintenance firmware et risque fournisseur.

**Sources constructeur et fournisseurs consultées le 11/12/2026 :** [comparatif officiel protocoles, interfaces, OS et tensions](https://support.obdlink.com/support/solutions/articles/43000713351-which-obdlink-adapter-is-right-for-me-) · [fiche MX+ (caractéristiques et garantie)](https://www.obdlink.com/products/obdlink-mxp/) · [ressources développeur OBDLink et référence AT/STN](https://www.obdlink.com/developers/) · [page d’assistance MX+ et firmware](https://www.obdlink.com/support/mxp/) · [offre OBDLink France](https://obdlink-france.fr/obdlink-mx-bluetooth-interface-de-diagnostic-compatible-ios-android-et-garantie-3-ans-c2x24744268) · [offre eFlexFuel France](https://eflexfuel.com/fr/obdlink-mx-obd-reader). Les prix, stocks, livraison et garantie vendeur sont des déclarations observées sur leurs pages, sans achat ni vérification au panier.

### Comparaison économique indicative

Pour le prototype de lecture OBD-II, le coût matériel affiché est de **145 à 189 € TTC** hors frais éventuels, câble OTG pour la voie filaire, outillage et temps d’intégration. Le Bluetooth MX+ évite un câble OTG mais impose l’appairage et des essais de reconnexion ; l’EX USB constitue une voie filaire, sous réserve d’OTG et de compatibilité de l’autoradio. Cette fourchette représente deux offres de vente observées, pas un coût total validé.

La conception interne ne peut pas être chiffrée sérieusement sans architecture, BOM, devis, prototypes, essais électriques/EMC et temps de firmware. Son coût complet inclut NRE et qualification, puis fabrication, retours, mises à jour et support. Le critère de bascule demeure un échec mesuré du produit commercial ou une indisponibilité durable documentée ; à défaut, le coût et le risque d’une conception maison ne sont pas justifiés par les seules données présentes.

## 3. Option différée : passerelle locale VAN/CAN

PSAVanCanBridge reste un candidat d'étude pour les signaux de carrosserie absents de l'OBD-II, sans transport accepté à ce stade. Sa documentation v3 décrit un point d'accès dont le mot de passe est publié, une configuration HTTP sans TLS et une configuration par défaut de compilation v1.6 avec écriture ULP sur VAN. Cela justifie l'audit, sans conclure que tout exemplaire ou toute configuration émet effectivement dans toutes les installations.

- [README amont v3 — configuration et compilation](https://github.com/morcibacsi/PSAVanCanBridge/blob/v3/readme.md)
- [Dépôt amont et révisions](https://github.com/morcibacsi/PSAVanCanBridge)
- [Issue amont sur les versions matérielles/logicielles récentes](https://github.com/morcibacsi/PSAVanCanBridge/issues/65) — signalement utilisateur, pas preuve de cause ni validation de compatibilité.

### Risques à traiter avant tout prototype véhicule

- **Émission sur le bus :** audit du code et du binaire exacts, des tâches firmware, du mode VAN/ULP, du télécodage et des commandes auxiliaires ; prouver que le profil retenu reste en écoute seule. Un endpoint GET ne prouve pas le silence du firmware.
- **Configuration et réseau :** supprimer les secrets par défaut, imposer un secret unique, désactiver le point d'accès de configuration après provisionnement, authentifier les clients, chiffrer le transport (TLS ou lien local équivalent authentifié), limiter les routes aux lectures nécessaires et protéger contre rejeu, scan et changement de configuration.
- **Révision et provenance :** identifier PCB, BOM, microcontrôleur, transceiver, straps, câblage, sources et hash firmware ; les révisions ne sont pas interchangeables et le câblage signal/masse peut varier.
- **Électricité automobile :** caractériser alimentation, veille, inversion de polarité, transitoires, ESD, température, protection/fusible, masse et consommation ; ne pas présumer qu'une carte de loisir ou USB est automotive-qualified.
- **Intégrité du bus :** contrôler l'impédance et la charge du transceiver, isolation si requise, qualité électrique, masse, câblage, connecteurs, absence de perturbation et repli lors d'une panne.
- **Sûreté et installation :** faisceau réversible, connectique adaptée, aucune coupure de faisceau d'origine, montage sécurisé et retrait rapide ; banc isolé et instrumentation avant raccordement au véhicule.
- **Logiciel/API :** parser défensif, tailles et cadences bornées, TTL explicite, erreurs distinctes, aucune donnée périmée présentée comme actuelle, pas de proxy vers des fonctions d'écriture.
- **Validation :** revue indépendante, capture passive de référence, comparaison avant/après, tests de panne/déconnexion, validation sur banc d'abord. Toute validation véhicule ultérieure est une étape séparée avec procédure de sécurité documentée.

## 4. Approvisionnement et continuité

Le statut « disponible » d'une carte liée par le projet amont n'est pas une garantie de stock. Avant de baser le produit dessus, consigner : vendeur et pays, disponibilité confirmée, révision exacte, BOM/alternatives, prix TTC et livraison, frais/douane, délai, quantité minimale, garantie/retour, conformité annoncée, politique de firmware, licence, support et historique de changements. Évaluer au moins une source de remplacement et le risque d'arrêt de fabrication.

Pour l'OBD-II, la priorité est un adaptateur commercial traçable, distribué par un canal fiable, dont le protocole et le firmware peuvent être identifiés. Ne pas acheter de clone ELM327 sans provenance ni comportement vérifiable. Aucun achat n'est autorisé ou effectué par ce document.

## 5. Possibilité de concevoir notre propre matériel

Une carte propre est une option à étudier dans BBX-01/03 si l'approvisionnement, la sécurité, l'intégration Android ou la pérennité d'une passerelle existante ne satisfont pas les critères. Ce n'est pas une décision de conception ni une promesse de fabrication.

Deux niveaux doivent être comparés séparément :

1. **Interface OBD-II dédiée :** matériel de diagnostic en lecture seule avec transceiver adapté aux protocoles effectivement ciblés, protection d'alimentation automobile, veille mesurée, interface USB ou Bluetooth documentée et firmware minimal.
2. **Passerelle VAN/CAN propre :** transceivers compatibles avec les bus et générations retenus, adaptation électrique et isolation justifiées, capture d'abord passive, processeur, stockage/logs et canal réseau sécurisé ; toute émission de bus demeure désactivée et techniquement empêchée si possible.

Pour l'un ou l'autre : spécifier les composants et leur cycle de vie, schéma/PCB/BOM, mécanismes de protection, enveloppe thermique, boîtier/connecteurs, stratégie d'approvisionnement double source, mises à jour signées et récupération, revue de conception, tests électriques/EMC et validation véhicule. Chiffrer NRE, prototypes, outillage, conformité, maintenance firmware et support avant de comparer au coût d'un adaptateur commercial. Une carte conçue en interne n'est pas automatiquement plus sûre ni mieux approvisionnée.

## 6. Portes de décision

- **Étape A — OBD-II lecture seule :** confirmer véhicule/protocole/PIDs, adapter l'interface Android, mesurer veille et reconnexion, puis décider sur preuves si l'adaptateur commercial convient.
- **Étape B — VAN/CAN :** n'ouvrir le développement qu'avec révision matérielle et firmware identifiés, provenance d'achat établie, audit d'émission achevé, transport authentifié/chiffré et banc prêt.
- **Étape C — propre matériel :** comparer une conception interne lorsque les besoins non couverts sont démontrés ; faire approuver séparément le coût, le plan de validation et le périmètre de fabrication.

Le chemin OBD-II et le chantier VAN/CAN restent indépendants : les signaux de confort demandent toujours une solution dédiée, mais ne bloquent pas le développement Cloud/Launcher sur données synthétiques.
