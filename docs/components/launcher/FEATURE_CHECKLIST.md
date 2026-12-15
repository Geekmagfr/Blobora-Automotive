# Checklist fonctionnelle — Blobora Launcher

**État de référence :** 12/12/2026

**Périmètre :** exigences exprimées dans le cahier des charges, la maquette Launcher fournie et les demandes de personnalisation de l’IHM.  
**Dernière mise à jour :** LCH-13 en revue dans la PR #89 ; LCH-16 (ID-17) en cours sur la branche courante. Les états distinguent les fonctions explorées en navigateur de celles intégrées et qualifiées en émulateur.

Ce document est l’inventaire vivant des fonctions attendues. Il sépare l’implémentation, la qualification logicielle et la validation matérielle. Une case « implémenté » ne signifie pas que la fonction est validée sur autoradio. Les demandes ci-dessous sont celles connues à cette date ; les choix marqués « à préciser » devront être décidés avec le propriétaire du projet avant leur réalisation.

Les sources de cet inventaire sont la maquette fournie le 11/12/2026, la liste de personnalisation formulée dans la conversation et les interactions du launcher de référence examinées à la demande du propriétaire. La référence sert à comprendre les attentes d’ergonomie ; son code et ses assets ne sont pas repris ici.


## Source d’interface commune

La maquette de référence est la copie Portal du Mode Autoradio, [`public/assets/cloud/launcher-prototype/index.html`](https://github.com/Geekmagfr/Blobora-Portal/blob/main/public/assets/cloud/launcher-prototype/index.html) (ADR-0018, 14/12/2026) ; la maquette locale [`apps/launcher/prototype/index.html`](../../../apps/launcher/prototype/index.html) en reprend les évolutions communes ; l’APK utilise `apps/launcher/ui/index.html`, une adaptation sans script de même composition, avec injection native des applications et préférences. La règle de provenance, d’archivage du thème vert et de synchronisation des copies est dans [UI_SOURCE_OF_TRUTH.md](UI_SOURCE_OF_TRUTH.md). Les exigences ci-dessous restent le référentiel commun : une fonction absente ou partielle doit rester signalée ainsi dans chaque composant.

## Légende

- **Branche** : ☑ présent dans le code de la branche courante ; ◐ partiel ou en attente de fusion ; ☐ absent ; ? décision produit requise.
- **Preuve** : CI, revue visuelle, émulateur ou matériel — indiquer le niveau réellement réalisé.
- Ne pas cocher une validation matérielle sans essai sur un autoradio représentatif.

## 1. Accueil et navigation

| ID | Fonction attendue | État branche | Preuve / critère de validation |
|---|---|---:|---|
| HOME-01 | Écran d’accueil adapté à un autoradio paysage, lisible à distance et utilisable au toucher | ◐ | La même composition est intégrée au WebView moderne via le HTML script-free et à Portal via la page source ; revue ergonomique sur écran tactile, tailles/densités Android et autoradio encore à faire. La CI LCH-13 qualifiera le rendu logiciel, pas le matériel. |
| HOME-02 | Disposition personnalisable de l’accueil (zones, ordre et contenu) | ☑ | Trois dispositions sont intégrées et conservées localement. CI PR #80/#81 sur API 28/36 ; le parcours CI a exercé « applications prioritaires » et quatre lignes, pas chaque permutation de disposition. Pas de validation matérielle. |
| HOME-03 | Volets ou panneaux dynamiques inspirés du launcher de référence | ◐ | Dans Android, Bibliothèque et Véhicule s’ouvrent par ancres CSS ; le bouton Personnaliser mène aux réglages natifs. Le prototype navigateur et Portal gardent les volets JavaScript. Le WebView reste script-free, hors ligne et sans pont natif ; le fallback natif API 28 reste maintenu. Le panneau Véhicule est présent dans l’interface, mais son interaction n’a pas été vérifiée séparément par la CI. |
| HOME-04 | Bibliothèque/lanceur d’applications | ☑ | La bibliothèque découvre les activités `MAIN`/`LAUNCHER` visibles ; la CI lance Blobora Diagnostic depuis la grille. Aucun inventaire global. CI Android API 28/36 (PR #80/#81). |
| HOME-05 | Nombre de lignes configurable dans la bibliothèque d’applications | ☑ | Réglage persistant de 2 à 5 lignes ; le parcours CI règle quatre lignes et vérifie leur rendu au retour à l’accueil sur API 28/36 (PR #80/#81). |
| HOME-06 | Raccourcis et ordre des destinations intégrées | ☑ | LCH-05 permet de réordonner les destinations intégrées ; CI Android API 28/36 documentée dans [ACCEPTANCE_TESTS.md](../../../ACCEPTANCE_TESTS.md). |
| HOME-07 | Barre latérale/zone permanente d’accès rapide comme sur la maquette | ◐ | Une barre latérale est visible dans le prototype LCH-11 ; contenu, état de sélection et intégration Android restent à valider. |
| HOME-08 | Heure, connectivité et informations d’état utiles sur l’accueil | ◐ | Heure et connectivité sont illustratives dans le prototype LCH-11 ; aucun état réel d’appareil n’y est branché. |
| HOME-09 | Démarrage avec logo constructeur automatiquement choisi selon le véhicule | ◐ | LCH-19 livrée : écran de démarrage natif avec le logo Blobora ou une image choisie dans les Paramètres. Le choix automatique selon le véhicule attend l’import des packs dans le Launcher Android. Logo en très grand ; SVG en original, WebP sans perte de 2048 px avec transparence dans le Launcher, même fichier pour les widgets. À fournir par le pack véhicule sélectionné ; vérifier logo présent, inconnu, absent et temps d’affichage. |
| HOME-10 | Choix manuel de la marque si la détection ne permet pas de choisir le pack | ☐ | Permettre le choix explicite, afficher la source du choix et conserver un comportement générique si inconnu. |
| HOME-11 | Priorité de la marque déclarée dans le pack voiture JSON lorsqu’elle est fournie | ☐ | Définir le champ et sa validation dans le schéma du pack ; le pack peut forcer la marque affichée sans prétendre à une détection matérielle. |
| HOME-12 | Accès directs « Personnaliser » et « Véhicule » de la maquette | ◐ | Les volets correspondants s’ouvrent dans le prototype LCH-11 ; les actions et leur intégration réelle restent à définir. |
| HOME-13 | Launcher écran d’accueil Android, affiché dès le démarrage de l’autoradio | ☑ | LCH-18 livrée : choix guidé dans les Paramètres, touches Accueil et Retour, reprise après arrêt du moteur web ; qualification en émulation API 28/36. Veille et réveil dans LCH-20. Aucun autoradio réel testé. |
| HOME-14 / LCH-24 | Accueil Android aligné sur la référence Launcher actuelle d’Auto Cloud | ☑ | Bureaux, six grilles, widgets locaux et sélecteur catégorisé livrés par les PR #103 et #106 ; accueil en immersif plein écran, sans rangée native hors cadre, qualifié en CI Android API 28/36. Clôturé le 15/12/2026 sur décision d’Eric ; l’intégration OEL/vu-mètre dans les cellules reste suivie par LCH-16 et LCH-17. Le WebView reste hors ligne, sans script ni pont ; aucun test autoradio. |

## 2. Dimensions, affichage et ergonomie

| ID | Fonction attendue | État branche | Preuve / critère de validation |
|---|---|---:|---|
| DISP-01 | Taille/échelle de l’interface réglable | ◐ | Curseur d’échelle exploratoire dans le prototype LCH-11 ; lisibilité par densité, persistance et intégration Android restent à valider. |
| DISP-02 | Masquage optionnel des barres système Android | ◐ | Le prototype LCH-11 simule l’affichage/masquage d’une barre ; le mode immersif Android et les restrictions firmware ne sont pas testés. |
| DISP-03 | Effet verre/transparence des panneaux | ◐ | Le prototype LCH-11 compare verre et fond opaque ; lisibilité et fluidité doivent être mesurées sur appareils représentatifs. |
| DISP-04 | Contraste, lisibilité et cibles tactiles adaptées à la conduite à l’arrêt | ◐ | CSS responsive et compatibilité d’accessibilité de base existent ; revue ergonomique sur écran réel et critères détaillés manquants. |
| DISP-05 | Navigation clavier/focus et retour prévisible | ◐ | Navigation/retour de base présente ; qualification complète du parcours clavier à réaliser. |
| DISP-06 | Maintien d’un mode léger pour les autoradios anciens | ◐ | Socle Android conserve un fallback API 28 et un profil léger ; mesures de mémoire, démarrage et fluidité sur appareils représentatifs à faire (LCH-07). |
| DISP-07 | Véhicule représenté au centre de l’accueil, à partir du pack choisi | ◐ | Maquette (LCH-23) : widget Voiture en vues WebP, orientation selon la vitesse, vue de conduite côte à côte et cadrage sans troncature ; test navigateur en CI, Android non intégré. Restent : visuel 3D éventuel, cadrage, disponibilité des modèles, attribution/licence des assets et repli pour les appareils peu puissants. |

## 3. Personnalisation visuelle

| ID | Fonction attendue | État branche | Preuve / critère de validation |
|---|---|---:|---|
| THEME-01 | Thème clair manuel | ☑ | Réglage/palette intégrés par PR #76 ; CI contract et Android API 28/36 réussies. Le prototype LCH-11 présente également la variante visuelle. |
| THEME-02 | Thème sombre manuel | ☑ | Réglage/palette intégrés par PR #76 ; CI contract et Android API 28/36 réussies. Le prototype LCH-11 présente également la variante visuelle. |
| THEME-03 | Mode automatique selon lever/coucher du soleil | ☑ | Calcul local hors ligne, transition planifiée et position approximative facultative intégrés par PR #76 ; CI contract et Android API 28/36 réussies. Tests extrêmes latitude/fuseau à compléter si requis. |
| THEME-04 | Mode automatique selon l’allumage des phares | ◐ | Réglage présent ; sans observation Vehicle API vehicle.lights.lowBeam, le comportement retombe sur le calcul solaire. Une source véhicule reste à connecter. |
| THEME-05 | Couleur d’accent personnalisable | ☐ | Choisir palette, contraste et persistance ; prévoir une valeur de repli accessible. |
| THEME-06 | Fonds d’écran au choix, avec fonds par défaut | ☐ | Fournir des fonds Blobora licenciés et un choix local ; vérifier recadrage paysage, contraste et fonctionnement hors ligne. |
| THEME-07 | Import d’un fond d’écran personnel | ☐ | Choisir un fichier avec le sélecteur système, aperçu/recadrage et possibilité de revenir au fond par défaut. |
| THEME-08 | Icônes personnelles/personnalisées | ☐ | Définir import, formats, masques, tailles et repli pour une icône absente ou invalide. |
| THEME-09 | Présentation inspirée des codes Android Auto ou Apple CarPlay | ? | Choisir des styles génériques compatibles avec les règles de marque et les contraintes de licence ; ne pas reprendre leurs logos ou assets sans autorisation. |

## 4. Widgets et fonctions d’infodivertissement

| ID | Fonction attendue | État branche | Preuve / critère de validation |
|---|---|---:|---|
| WID-01 | Widgets d’action rapide sur l’accueil | ◐ | Tuiles d’actions rapides présentes ; personnalisation de leur contenu, taille et disposition absente. |
| WID-02 | Widgets véhicule configurables | ☐ | Choix, placement et taille ; ne montrer que des observations connues avec provenance et fraîcheur. |
| WID-03 | Vitesse, régime, carburant, ouvrants et éclairage selon disponibilité | ◐ | Vitesse, carburant et ouvrants affichés comme indisponibles sans source ; régime et éclairage à ajouter. LCH-06 doit brancher les observations réelles ou simulées explicitement. |
| WID-04 | Widget horloge visible sur l’accueil | ◐ | Une horloge illustrative apparaît dans le prototype LCH-11 ; format, mise à jour réelle, configuration et intégration Android restent à préciser. |
| WID-05 | Widget audio/média (source, lecture, commandes) comme sur la maquette | ◐ | Le prototype LCH-11 en présente l’aspect seulement ; aucune lecture ni commande n’est simulée. Définir MediaSession et sources avant intégration. |
| WID-06 | Rappel d’entretien ou état de maintenance | ◐ | Carte illustrative « À renseigner » visible dans le prototype LCH-11 ; origine des intervalles et intégration restent à définir. |
| WID-07 | Commandes rapides personnalisables (par exemple radio, égaliseur, véhicule, luminosité) | ◐ | Icônes de commandes visibles dans le prototype LCH-11 sans action réelle ; catalogue, personnalisation et APIs autorisées restent à définir. |
| WID-08 | Conseil consultatif de changement de rapport | ☑ | Moteur Kotlin et simulateur Python validés par vecteurs synthétiques communs ; frais, validité, cohérence, provenance, temporisation, hystérésis et désactivation vérifiés. Widget facultatif désactivé par défaut, « indisponible » sans source qualifiée. CI PR #83 verte sur Android Emulator API 28/36 et contrat. Aucun accès véhicule, calibration ou test matériel. |
| WID-09 / ID-17 | Widget Pioneer OEL rectangulaire affichant seulement l’animation, avec les 83 clips embarqués | ◐ | Vue Android native et décodage `.lkd` hors ligne conservés ; l’ancien affichage en rangée séparée est retiré. Placement dans une cellule Cloud et revue du rendu restent à obtenir ; le statut de licence amont des clips est non déterminé. Aucun test autoradio. |
| WID-10 / LCH-17 | Vu-mètre stéréo à aiguilles (cadrans G/D rétro ambrés) | ◐ | Vue native et modèle qualifié sur JVM conservés ; aucun affichage hors-cadre. Placement dans une cellule Cloud, CI Android API 28/36 et essai sur appareil Android 10+ restent à obtenir. Aucun test autoradio. |
| WID-11 / LCH-21 | Sélecteur de widgets lisible : volet à 96 %, tuiles de même largeur sur plusieurs colonnes, catégories filtrantes | ☑ | Livré dans la maquette (PR #99) et dans la maquette de référence Portal (CLD-23, PR #183) ; revue navigateur en 800×480 et grand format. Aucun test tactile réel ni autoradio ; l’hébergement des widgets Android reste LCH-22. |
| WID-12 / LCH-22 | Widgets natifs Android dans un filtre dédié du sélecteur | ☐ | Planifié le 14/12/2026 dans LCH-22 (`AppWidgetHost`) ; non affichables dans la maquette web ni dans Portal. Aucune implémentation à ce jour. |

## 5. Véhicule et packs voiture

| ID | Fonction attendue | État branche | Preuve / critère de validation |
|---|---|---:|---|
| CAR-01 | Détection automatique du véhicule/de la marque quand une source fiable existe | ☐ | Spécifier les sources et niveaux de confiance ; conserver le choix manuel si la détection est absente ou ambiguë. |
| CAR-02 | Importer et sélectionner un pack voiture | ◐ | Maquette (LCH-23) : import local d’un pack de vues WebP depuis le volet Véhicule, conservé dans IndexedDB ; Android non intégré. Définir le parcours local et, ultérieurement, le parcours signé ; prévisualiser le véhicule et ses capacités avant activation. |
| CAR-03 | Aide pour importer un pack voiture | ☐ | Guide pas à pas, erreurs compréhensibles, validation avant application et retour arrière. |
| CAR-04 | Aide pour construire un pack voiture | ☐ | Documenter le schéma, les champs obligatoires, provenance des données, assets/licences, exemples et validation hors matériel. |
| CAR-05 | Pack inconnu/incomplet ou marque absente | ☐ | Interface générique, aucune marque inventée ; expliquer ce qui manque et permettre un choix manuel. |
| CAR-06 | Pack Peugeot 307 SW de 2004 comme premier exemple | ◐ | Un pack Car Launcher distinct a été préparé dans un travail antérieur ; import dans Blobora, schéma compatible et validation sur autoradio ne sont pas établis ici. |

## 6. Qualité, confidentialité et validation

| ID | Fonction attendue / contrainte | État branche | Preuve / critère de validation |
|---|---|---:|---|
| QUAL-01 | Accueil et fonctions essentielles utilisables hors ligne | ◐ | Bundle HTML/CSS local et calcul solaire hors ligne ; vérifier aussi les parcours bibliothèque, fonds, packs et médias lorsqu’ils seront construits. |
| QUAL-02 | Ne jamais inventer une donnée véhicule ou une capacité | ☑ | Les valeurs véhicule sans source sont marquées indisponibles ; conserver cette règle dans chaque widget. |
| QUAL-03 | Pas d’accès réseau gratuit/non documenté dans l’accueil | ☑ | L’UI embarquée actuelle bloque les chargements réseau ; toute future intégration Cloud doit être explicitement autorisée et documentée. |
| QUAL-04 | Qualification automatique Android et contrôles de contrat | ☑ | PR #80/#81 : `validate-contract` et Android API 28/36 vertes ; contrat post-fusion #81 vert (run 48901429493). Cette preuve couvre l’émulation, pas le matériel. |
| QUAL-05 | Revue visuelle navigateur aux tailles cibles | ☐ | Utiliser le navigateur pour les premières itérations, à plusieurs rapports d’aspect et échelles ; consigner captures et anomalies. |
| QUAL-06 | Validation sur autoradio représentatif et véhicule | ☐ | Aucun matériel actuellement disponible : l’essai réel reste à planifier ; ne pas le déduire d’une CI ou d’un navigateur. |
| QUAL-07 | Audit des logos, icônes, fonds et autres assets | ☐ | Vérifier les droits de chaque asset indépendamment du droit d’accès au code d’un launcher de référence. |

## 7. Questions produit à trancher

- Quelles dimensions/résolutions, orientation et nombre de lignes constituent les cibles de première version ?
- La « bibliothèque d’apps » doit-elle lancer toutes les applications Android installées, ou seulement un catalogue choisi/autorisé ?
- Quels volets dynamiques et quels gestes sont indispensables à l’accueil initial ?
- L’effet verre, le plein écran et la personnalisation des icônes/fonds sont-ils des options, ou des éléments de la première version ?
- Quels widgets audio/média et quelles commandes sont attendus ?
- Quel service ou signal local fournira l’allumage des phares, et quel comportement attendre si le signal devient périmé ?
- Le pack voiture doit-il être modifiable par l’utilisateur, signé, exportable et partageable ? Quelle priorité exacte entre détection, pack et choix manuel ?
- Pour les thèmes inspirés d’Android Auto/CarPlay, quels styles et couleurs sont souhaités sans reproduire leurs marques ?
- Quels logos constructeur peuvent être distribués légalement dans un pack ?

## Règle de mise à jour

À chaque jalon Launcher, mettre à jour l’état de chaque ligne touchée et indiquer le lien vers la PR, le commit et les preuves réellement obtenues. LCH-11 n’est qu’une maquette navigateur : ses éléments interactifs ne constituent pas une intégration ni une validation dans l’application Android. Ajouter toute nouvelle demande avant de l’implémenter. Une fonction validée automatiquement reste distincte d’une validation visuelle, sur autoradio ou véhicule. La checklist est complète pour les demandes explicites connues au 11/12/2026, mais ne remplace pas les décisions produit encore ouvertes ci-dessus.

## Données de l’autoradio

| Réf. | Attente | État | Suite |
|---|---|:---:|---|
| HU-01 / LCH-25 | Afficher ce que le boîtier CAN et l’autoradio ont déjà décodé, avec sa source | ◐ | En revue ; essai sur un autoradio réel à faire, famille par famille (FYT, TopWay, hcn, Reglink). |
| HU-02 / LCH-26 | Apprendre portes, coffre, capot, marche arrière et feux ; retrouver l’ordinateur de bord sans application | ◐ | En revue ; menus dans « Mon véhicule », essai dans une voiture à faire. |
| HU-03 / LCH-27 | Apprendre l’ordinateur de bord depuis l’application véhicule | ◐ | En revue ; Android 7 minimum ; essai avec une vraie application de boîtier CAN à faire. |


### Diagnostic Android

| Besoin | Fonction | État | Validation |
|---|---|---|---|
| LCH-28 | Diagnostic harmonisé au Launcher, clair/sombre, contrôles et saisie | ◐ | Qualification API 28/36 et captures prévues ; rapport et partage inchangés. |

## Thèmes d’interface complets (15/12/2026)

| Réf. | Attente | État | Suite |
|---|---|:---:|---|
| THM-01 | Origin historique, défaut et repli ; Horizon première alternative | ◐ | LCH-29 / CLD-31, validation Auto Cloud |
| THM-02 | Widgets, gestes, données et réglages indépendants du thème | ◐ | CLD-31, LCH-30/31 ; aucune intégration Android revendiquée |
| THM-03 | Rendus adaptés, profils de performance et autres thèmes | ☐ | LCH-32 |
| THM-04 | SDK et catalogue communautaire contrôlé | ☐ | LCH-33 |

Voir [Theme Engine](THEME_ENGINE.md).
