# Blobora Auto Cloud — cahier des charges fonctionnel

## 1. Rôle et intégration

Blobora Auto Cloud est la brique Cloud de la suite Blobora Automotive. Elle prend la forme d'une application déployée dans [Blobora Portal](https://github.com/Geekmagfr/Blobora-Portal), afin de réutiliser son cadre d'intégration et son identité visuelle pour la partie de configuration.

L'accès est privé : aucun mode public. Les autorisations et rôles doivent être définis avant d'exposer des données ou fonctions.

L'application a deux présentations :
- **Mode Portail** : page web dynamique, ergonomie et apparence cohérentes avec Blobora Portal.
- **Mode Autoradio** : interface plein écran destinée à être affichée sur l'écran embarqué, avec commandes tactiles adaptées à la voiture. Elle dispose d'un bouton de retour au portail et peut être parcourue au clavier, à la manette ou avec les commandes de navigation physiques prises en charge.

### UI commune Launcher / Mode Autoradio

Les fonctions d’accueil et de personnalisation partagées sont suivies dans la [checklist fonctionnelle Launcher](../launcher/FEATURE_CHECKLIST.md), référentiel des attendus et de leur état. Le présent cahier des charges reste la source des comportements propres à Cloud ; la roadmap de chaque brique suit séparément son état d’intégration. Le code de rendu partagé reste `apps/launcher/ui/`.

Le Mode Autoradio de Blobora Auto Cloud affiche **strictement la même interface que le Launcher Blobora Automotive**. Il ne s'agit pas d'une interface seulement inspirée du Launcher ni d'une seconde implémentation : l'UI est un composant commun, réutilisé par le Launcher et le Mode Autoradio de Cloud. Le Companion pourra également afficher cette même UI. Les différences de contexte (portail, navigateur, écran embarqué ou Companion) ne doivent pas créer de divergence visuelle ou fonctionnelle dans l'interface partagée.

Le Mode Autoradio Cloud est hébergé en ligne. Il n'est pas connecté directement à la voiture et ne lit pas ses bus CAN/VAN ni son OBD2. Les données affichées proviennent du simulateur en ligne, hébergé sur le même serveur. Elles doivent être identifiées comme simulées (SIMULATED) et ne jamais être présentées comme des mesures réelles du véhicule. Cette séparation permet de développer et tester sans voiture ni autoradio ; un utilisateur peut également découvrir et tester l'interface sans disposer de l'autoradio.

## 2. Principes

- Protéger les données privées par authentification, autorisation et séparation des utilisateurs/véhicules.
- Enregistrer la provenance des valeurs : télémétrie, calcul depuis GPX, saisie utilisateur ou valeur inconnue.
- Ne pas présenter une donnée non disponible comme une mesure réelle.
- Conserver les données utiles avec une politique de rétention, d'export et de suppression à définir.
- L'interface de consultation est en lecture seule par défaut ; l'utilisateur active explicitement le mode édition.
- Ne pas exposer une fonction de commande du véhicule.
- Le détail des protocoles et des formats ne doit pas être supposé : il est défini dans un jalon technique partagé.
- Distinguer les données réelles reçues du Launcher/autoradio des états synthétiques fournis par le simulateur.
- Appliquer le [modèle d'accès Cloud](ACCESS_CONTROL.md) avant d'exposer toute donnée ou action.

## 3. Jalons fonctionnels

Ces jalons reprennent le cahier des charges fourni. Les éléments marqués « proposition » sont des options à valider avant implémentation.

### Jalon Cloud 0 — Accès et autorisations

- Définir les rôles et les autorisations d'accès.
- Maintenir un accès privé, sans mode public.
- Définir qui peut consulter, modifier, importer, exporter et supprimer les données.

**Critère de sortie :** matrice des rôles et règles d'autorisation documentées.

### Jalon Cloud 1 — Identité et première maquette

- Intégrer la configuration à l'apparence et à l'ergonomie de Blobora Portal.
- Concevoir une icône représentant un autoradio moderne, avec quelques touches latérales et le logo Blobora Automotive à l'écran.
- Fournir plusieurs tailles d'icône, avec un niveau de détail adapté à chaque taille.
- Créer une page web dynamique et moderne.
- Prévoir le bouton « Mode Autoradio » : passage en plein écran, affichant la même UI commune que le Launcher, avec commande tactile et navigation au clavier/manette si disponible.
- Rendre cette UI commune réutilisable depuis le Companion.
- Ajouter un bouton de retour au portail qui quitte le plein écran.
- À ce jalon, afficher seulement « Hello World » dans la maquette fonctionnelle, hors éléments visuels nécessaires à la tester.

**Critère de sortie :** maquette intégrée au portail et parcours aller/retour entre les deux modes démontré ; l'identité de l'UI commune avec celle du Launcher est établie.

### Jalon Cloud 2 — Simulateur, configuration et fonctionnalités

#### Mode Autoradio et simulateur en ligne

Le Mode Autoradio Cloud et son simulateur en ligne sont hébergés sur le même serveur. Le simulateur produit les états et événements consommés directement par le Mode Autoradio ; celui-ci n'interroge pas la voiture et n'accède à aucun bus CAN/VAN ou OBD2. Cette voie doit rendre testables un maximum de fonctions sans matériel automobile. Les valeurs sont signalées comme simulées et restent distinctes des données réelles.

**Scénario en ligne :**
1. Sur le grand écran d'un ordinateur, l'utilisateur ouvre dans un navigateur le Mode Autoradio en plein écran.
2. Sur un smartphone ou une tablette, il ouvre dans un autre navigateur l'interface du simulateur en ligne.
3. Le téléphone ou la tablette sert de télécommande : les commandes, états et événements du simulateur sont transmis au Mode Autoradio affiché sur l'ordinateur, afin de tester l'interaction.

L'utilisateur peut ainsi tester l'interface et ses fonctions sans autoradio. Le canal choisi par J2-02 est documenté dans [Simulator control v1](../../../contracts/simulator-control/v1/README.md) : le Companion poste des commandes de simulation via HTTPS/JSON ; le Mode Autoradio lit le snapshot toutes les secondes pendant que la page est visible. Les commandes changent uniquement l'état synthétique, jamais un signal ou une fonction véhicule.

#### Configuration du Launcher depuis Cloud

Le Mode Autoradio Cloud permet de préparer une configuration du Launcher et de visualiser le résultat dans l'UI commune avant transfert. La configuration peut notamment inclure :

- l'activation ou la désactivation des widgets ;
- l'ordre des raccourcis vers les applications ;
- les icônes personnalisées choisies pour représenter ces applications ;
- le mode d'affichage, notamment la taille et la disposition ;
- le véhicule sélectionné pour l'affichage sur le Launcher.

Un bouton **« Envoyer à l'autoradio »** transmet à l'autoradio associé un package de configuration afin qu'il reparamètre son interface à l'identique. Le transfert doit être authentifié et son résultat (réussite ou erreur) indiqué à l'utilisateur. Le format, le versionnement et le protocole de transfert sont à définir dans le jalon technique partagé.

Le parcours hors ligne doit également être pris en charge : depuis l'autoradio, l'utilisateur peut copier/importer directement un package de configuration disponible localement, par exemple depuis une clé USB avec le gestionnaire de fichiers. Ce parcours est une fonction à implémenter, même si le transfert direct depuis Cloud évite ces manipulations lorsque l'autoradio est connecté.

Le contrat J2-04 définit le premier package signable [Vehicle Configuration Package v1](../../../contracts/vehicle-configuration/v1/README.md). Il transporte pour l'instant uniquement l'ordre des trois raccourcis effectivement reconnus par le Launcher actuel ; widgets, icônes personnalisées, disposition et véhicule sélectionné restent hors de ce format tant que leurs contrats et implémentations ne sont pas décidés. Le même package est conçu pour HTTPS authentifié et import local hors ligne, mais les endpoints, clés de signature et écran d'import restent à implémenter.

#### Simulateur hors ligne et autoradio

**Scénario hors ligne :** le simulateur fonctionne localement et communique directement avec l'autoradio. L'interaction et son résultat sont visibles sur l'écran de l'autoradio. Ce mode complète le scénario en ligne et permet de tester l'interface embarquée sans serveur Cloud.

Le transfert d'un trajet depuis Launcher vers Cloud suit le [contrat GPX Upload v1](../../../contracts/trip-gpx-upload/v1/README.md) : l'envoi est opt-in, lié à un grant distinct `trip.gpx.upload`, et la file hors ligne est bornée. Aucun import depuis Launcher n'est implémenté par ce cahier des charges.

#### Historique des trajets

Le Launcher enregistre un déplacement dans un fichier GPX. Cloud lit le fichier et crée une ligne par trajet dans un tableau avec les colonnes suivantes :

- heure de départ ;
- heure d'arrivée ;
- durée totale ;
- distance parcourue en kilomètres ;
- durée de fonctionnement du moteur ;
- volume de carburant consommé ;
- coût estimé du trajet ;
- nom libre du trajet (par exemple « vacances au ski ») ;
- kilométrage à l'odomètre au départ ;
- kilométrage à l'odomètre à l'arrivée.

Le tableau est en lecture seule par défaut. Un bouton « Modifier » active l'édition et affiche notamment l'action permettant de parcourir les fichiers et de joindre un fichier GPX.

**Provenance des champs :** un fichier GPX standard peut fournir une trace et des horodatages. Il ne garantit pas la durée moteur, le carburant consommé ou les relevés d'odomètre. Ces informations doivent venir de la télémétrie disponible, d'une saisie utilisateur ou rester explicitement inconnues. La distance calculée depuis la trace doit être distinguée d'une distance issue de l'odomètre.

#### Estimation du coût d'un trajet

**Proposition de calcul :**

1. Si le véhicule fournit une mesure fiable de l'énergie consommée pendant le trajet :  
   coût estimé = quantité consommée × prix unitaire correspondant.
2. Sinon, pour un véhicule thermique :  
   coût estimé (€) = distance (km) × consommation moyenne configurée (L/100 km) ÷ 100 × prix carburant (€/L).
3. Pour un véhicule électrique :  
   coût estimé (€) = distance (km) × consommation moyenne configurée (kWh/100 km) ÷ 100 × prix de l'électricité (€/kWh).
4. Pour un hybride rechargeable, calculer séparément les parts carburant et électricité lorsqu'elles sont mesurables ; sinon préciser l'hypothèse utilisée.

Les réglages permettent de saisir une consommation moyenne du véhicule si la consommation réelle n'est pas accessible. L'utilisateur doit pouvoir configurer le prix unitaire ou choisir une règle explicite, par exemple le dernier prix saisi pour le même type d'énergie. Chaque estimation conserve la méthode et les valeurs sources afin de pouvoir l'expliquer.

**Critère de sortie :** le tableau indique si les valeurs sont mesurées, calculées ou saisies, et n'affiche pas de précision supérieure aux données disponibles.

### Jalon technique Cloud — Communications et formats

Le futur [jalon J9 — synchronisation résiliente Launcher/Cloud](../../LAUNCHER_CLOUD_SYNC.md) complète le cadrage : stockage local durable, convergence bidirectionnelle, repli réseau et banc de test. Il réutilise J2 et prévoit une intégration coordonnée avec Portal (CLD-17), sans remettre en cause le transfert signé, le GPX opt-in ni les frontières d'accès. Aucun flux réel n'est livré par cette spécification.

Ce jalon est à réaliser avant les échanges réels et correspond au jalon « Communications et formats » de la roadmap commune.

- Définir les échanges autoradio/Launcher → Cloud et Cloud → clients.
- Comparer les protocoles pertinents (API HTTPS, transfert de fichiers tel que SFTP, ou autres), sans présumer du choix.
- Choisir et documenter les formats : GPX pour les traces si confirmé, schémas de télémétrie, métadonnées et erreurs.
- Définir les échanges entre simulateur en ligne et Mode Autoradio Cloud, y compris les commandes du client télécommande vers le simulateur et les états/événements renvoyés à l'UI.
- Définir le transfert du package de configuration Cloud → autoradio et son import local hors ligne, avec versionnement, validation, intégrité, erreurs et confirmation de résultat.
- Définir authentification, autorisation, chiffrement, intégrité, reprise sur erreur, idempotence, taille maximale, fréquence et fonctionnement réseau intermittent.
- Définir versionnement, compatibilité, rétention, export et suppression.
- Produire des exemples et fixtures synthétiques ; valider les échanges avec un simulateur.

**Critère de sortie :** contrats versionnés et testables, choix techniques motivés, et démonstration de transfert sécurisé sur réseau simulé.

### Jalon Cloud 3 — Visualisation des traces GPX

- Afficher la trace du trajet sélectionné dans une zone carrée de la page, à côté du tableau.
- Permettre l'affichage simultané de plusieurs trajets.
- **Proposition d'interaction :** cases à cocher par ligne, sélection par plage avec Maj, et ajout/retrait au groupe avec Ctrl/Cmd sur ordinateur ; sur écran tactile, toucher une ligne ajoute ou retire le trajet du groupe sélectionné.
- Donner une couleur distincte à chaque trace sélectionnée et afficher une légende avec nom et couleur.
- Ne pas afficher de fond cartographique à ce jalon.
- Permettre d'agrandir la carte en plein écran, en masquant le reste de l'interface, avec une commande de retour à la vue initiale.

**Critère de sortie :** sélection simple et multiple fonctionne dans les vues tableau et tracé, avec état accessible au clavier et au tactile.

### Jalon Cloud 4 — Historique des pleins et de l'énergie

Enregistrer chaque ravitaillement ou recharge, avec :

- date ;
- énergie et sous-type ;
- prix unitaire ;
- quantité ;
- coût total calculé ;
- véhicule associé et odomètre si disponibles ;
- commentaire ou pièce justificative, en option.

**Proposition de types d'énergie :** essence (SP95-E10, SP98 et autres références configurables), gazole, GPL, GNV, hydrogène et électricité. Pour un hybride, enregistrer les pleins de carburant et recharges électriques séparément. Utiliser des unités cohérentes : litre, kWh ou kilogramme suivant l'énergie.

Coût d'une opération = quantité × prix unitaire. Prévoir la correction d'une saisie erronée et afficher la provenance des conversions ou prix.

Filtres : période de date à date, véhicule et type d'énergie. Pour la plage choisie, calculer et afficher :
- coût cumulé ;
- prix unitaire moyen pondéré (coût total ÷ quantité totale par type d'énergie) ;
- quantité totale, séparée par unité et énergie ;
- estimation des émissions de CO₂.

**Proposition pour le CO₂ :** quantité d'énergie consommée ou achetée × facteur d'émission documenté et versionné, avec distinction entre émissions à l'échappement et émissions liées à l'énergie si les facteurs le permettent. Afficher la source et la date du facteur ; ne pas agréger des unités ou périmètres incomparables.

Créer des graphiques dynamiques qui se recalculent avec les filtres : coût dans le temps, prix unitaire, volumes par énergie et émissions estimées. Les graphiques doivent permettre d'inspecter les valeurs sous-jacentes.

### Jalon Cloud 5 — Données complémentaires et statistiques

Ajouter en option le nombre d'occupants par trajet, conducteur inclus, afin d'établir des statistiques de covoiturage. Cette donnée est saisie ou confirmée par l'utilisateur.

**Propositions à évaluer avec le propriétaire :**
- motif du trajet et catégories personnelles configurables ;
- péages, stationnement et autres frais du trajet ;
- coûts d'entretien, réparations, pneus et assurance ;
- rappels de maintenance selon date ou kilométrage ;
- recharge électrique : énergie, coût, durée et lieu saisis manuellement ;
- coût par kilomètre et coût par occupant-kilomètre ;
- répartition des trajets par période ou motif.

Ces données restent facultatives, privées et exportables/supprimables selon les règles de confidentialité définies au Jalon Cloud 0.

### Jalon Cloud 6 — Refonte graphique

Faire un point sur l'ergonomie et l'esthétique après validation des fonctions précédentes. Présenter des maquettes d'interface et des améliorations proposées au propriétaire du projet ; faire valider la direction avant de l'implémenter.

## 4. Sécurité et confidentialité

- Aucun accès public anonyme.
- Vérifier les droits pour chaque véhicule et chaque opération.
- Protéger les fichiers GPX et les données de trajet, potentiellement sensibles, en transit et au repos.
- Contrôler les fichiers importés, leur taille et leur contenu avant traitement.
- Journaliser les accès administratifs sans exposer de secrets ni de coordonnées détaillées.
- Définir rétention, export et suppression avec le propriétaire.
- Ne jamais intégrer de secrets de Blobora Portal ou de comptes de production dans le dépôt.

## 5. Liens

- [Vision de la plateforme](../../PLATFORM_OVERVIEW.md)
- [Architecture commune](../../ARCHITECTURE.md)
- [Roadmap commune](../../ROADMAP.md)
- [Contrats partagés](../../../contracts/README.md)
- [Projet Blobora Portal](https://github.com/Geekmagfr/Blobora-Portal)
