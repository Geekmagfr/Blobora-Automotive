# Blobora Diagnostic — APK de qualification terrain

Application autonome et expérimentale, sans connexion véhicule, permission réseau ni compte. Ouvrir les paramètres Android, relever la version affichée, revenir dans l'application, la saisir et lancer le diagnostic. Le rapport compare la saisie, RELEASE, SDK_INT et la famille Android associée au SDK, puis exécute des sondes publiques inoffensives indépendamment du SDK annoncé. L'API VibrationEffect construit seulement un objet, sans vibration. Une API absente ou une exception est signalée, jamais transformée en preuve de version exacte.

Exporter JSON via le sélecteur système (aucune permission stockage) ou copier le JSON si le sélecteur est indisponible. Le fichier contient le contrat diagnostic v1 dans diagnostic, les sondes et incohérences dans l'enveloppe probeVersion 1. Aucune lecture de VIN, IMEI, numéro de série, identifiant unique ou localisation. Le modèle et les caractéristiques matérielles peuvent néanmoins identifier une configuration : revoir avant partage.

L'APK impose techniquement un minSdk de 19 pour le sélecteur de documents ; cela n'est **pas** le minSdk définitif du Launcher ni une garantie de fonctionnement sur toutes les versions >=19. Qualification initiale sur Android 9. Installation manuelle future uniquement ; aucune installation à distance. APK signé avec une clé de test éphémère, usage de qualification uniquement ; une autre build peut imposer la désinstallation de l'ancienne version. Aucun déploiement.

GitHub Actions construit et joint l'APK et SHA-256 à l'artefact blobora-diagnostic-test. Vérifier la somme avant installation. L'export lui-même nécessite validation interactive sur autoradio.

## 0.2-test — Configuration et partage

Placer un fichier info-perso.json (voir l'exemple) sur la clé USB ou stockage accessible, choisir Importer info-perso.json, sélectionner le fichier. Le diagnostic utilise uniquement contact.email, visible et effaçable, jamais ajouté au rapport exporté. Exporter JSON reste accessible. Capturer écran enregistre la vue applicative actuellement visible en PNG via le sélecteur ; elle peut inclure l'adresse affichée. Partager JSON ouvre le choix d'application. Envoyer par mail confirme le destinataire et propose les clients capables de joindre JSON : aucun envoi automatique ni permission réseau. En absence de client compatible, exporter ou partager autrement. Le certificat de qualification change entre CI ; si Android refuse la mise à jour, désinstaller l'ancienne version (après exporter ses rapports), puis installer la nouvelle. Pas de garantie USB, mail ou capture sur l'autoradio avant test interactif.

## 0.3-test — Compatibilité moderne

minSdk technique inchangé (19), targetSdk et compileSdk 36. Gestion des marges système Android 15+, visibilité limitée aux clients de partage et messagerie. CI sur API 28 et 36 ; les deux jobs compilent et signent indépendamment, seul l'APK qualifié API 36 est publié. Installation, partage, USB et fluidité restent à vérifier sur matériel ; Play Protect peut toujours signaler un APK de test sideloadé.


## LCH-28 — Apparence du diagnostic

Le diagnostic natif reprend la palette de l’accueil, les surfaces arrondies, les boutons et le champ de saisie. Depuis le Launcher, la préférence de thème résolue est transmise à l’activité ; l’APK autonome démarre en sombre. Les commandes sont en deux colonnes lorsque l’écran le permet, sinon empilées et accessibles par défilement. Les sondes, le rapport JSON, les exports et la configuration privée restent inchangés. Les captures sombre/claire sont jointes à la qualification Android ; aucun essai autoradio n’est revendiqué.
