# Prototype navigateur — Launcher

Cette maquette locale sert à explorer l’ergonomie de l’accueil sans autoradio. Elle n’est pas incluse dans l’APK et n’accède ni aux applications installées, ni au véhicule, ni au réseau.

Depuis la racine du dépôt, lancer `python3 -m http.server 8766`, puis ouvrir `http://127.0.0.1:8766/apps/launcher/prototype/`. Le lecteur Pioneer charge les `.lkd` depuis le même serveur; un accès direct en `file://` ne permet pas de récupérer les clips. `viewport-800x480.html` affiche la maquette dans un cadre dont le viewport interne fait exactement 800×480 pixels CSS. Les tuiles d’applications sont fictives. Les volets « Personnaliser » et « Bibliothèque » permettent d’essayer trois dispositions, le nombre de lignes, l’échelle, l’effet verre, la barre système simulée et les variantes claire/sombre. Le volet véhicule montre une sélection d’exemple et un sélecteur de fichier local sans importer ni appliquer un pack.

Le dessin de break est une illustration générique provisoire ; ce n’est ni une représentation fidèle de la Peugeot 307 ni un asset prêt à distribuer. Les contrôles servent à comparer les parcours et devront être spécifiés avant toute intégration Android.


## Widget Pioneer OEL (aperçu web local)

Le prototype ajoute le widget Pioneer à la grille du tableau de bord. Il lit les 83 clips `.lkd` hors ligne, dans l’ordre alphabétique, et boucle sur cette animation sans passer seul à la suivante. Un clic/tap bref sur le widget charge le clip suivant ; un choix dans le sélecteur conserve le clip choisi. Le bouton de sélection ouvre une galerie filtrable par films, arrière-plans, images fixes, vu-mètres ou clips en couleur; une recherche par nom et une sélection directe jouent aussitôt le clip choisi. La galerie reste filtrée dans la catégorie sélectionnée ; les changements de clip restent manuels. La maquette web décode uniquement le clip affiché et libère ses images avant de charger le suivant. Le code est une adaptation autonome du format documenté par [Carozerra](https://github.com/youxufkhan/carozerra); les clips sont conservés dans `../oel-clips/`. Le statut de licence des animations reste indéterminé, comme indiqué dans le README des clips. La maquette web et le widget Android natif partagent ces gestes ; le WebView Android reste script-free et n’embarque pas ce lecteur JavaScript. Portal n’est pas modifié.
