# Info autoradio — APK de qualification terrain

Écran Android hors ligne, sans connexion véhicule, permission réseau ni compte. À son ouverture, il lit automatiquement les informations du système et les compare au niveau API pour afficher la version Android détectée. Les vérifications de fonctions Android sont lancées automatiquement. Un écart affiché invite à vérifier la version annoncée ; il ne prouve pas une falsification. L'API VibrationEffect construit seulement un objet, sans vibration. Une API absente ou une exception est signalée, jamais transformée en preuve de version exacte.

Exporter JSON via le sélecteur système (aucune permission stockage) ou copier le JSON si le sélecteur est indisponible. Le fichier contient le contrat diagnostic v1 dans diagnostic, les sondes et incohérences dans l'enveloppe probeVersion 1. Aucune lecture de VIN, IMEI, numéro de série, identifiant unique ou localisation. Le modèle et les caractéristiques matérielles peuvent néanmoins identifier une configuration : revoir avant partage.

L'APK impose techniquement un minSdk de 19 pour le sélecteur de documents ; cela n'est **pas** le minSdk définitif du Launcher ni une garantie de fonctionnement sur toutes les versions >=19. Qualification initiale sur Android 9. Installation manuelle future uniquement ; aucune installation à distance. APK signé avec une clé de test éphémère, usage de qualification uniquement ; une autre build peut imposer la désinstallation de l'ancienne version. Aucun déploiement.

GitHub Actions construit et joint l'APK et SHA-256 à l'artefact blobora-diagnostic-test. Vérifier la somme avant installation. L'export lui-même nécessite validation interactive sur autoradio.

## 0.2-test — Configuration et partage

Placer un fichier info-perso.json (voir l'exemple) sur la clé USB ou stockage accessible, choisir Importer info-perso.json, sélectionner le fichier. Le diagnostic utilise uniquement contact.email, visible et effaçable, jamais ajouté au rapport exporté. Exporter JSON reste accessible. Partager JSON ouvre le choix d'application. Envoyer par mail confirme le destinataire et propose les clients capables de joindre JSON : aucun envoi automatique ni permission réseau. En absence de client compatible, exporter ou partager autrement. Le certificat de qualification change entre CI ; si Android refuse la mise à jour, désinstaller l'ancienne version (après exporter ses rapports), puis installer la nouvelle. Pas de garantie USB ou mail sur l'autoradio avant test interactif.

## 0.3-test — Compatibilité moderne

minSdk technique inchangé (19), targetSdk et compileSdk 36. Gestion des marges système Android 15+, visibilité limitée aux clients de partage et messagerie. CI sur API 28 et 36 ; les deux jobs compilent et signent indépendamment, seul l'APK qualifié API 36 est publié. Installation, partage, USB et fluidité restent à vérifier sur matériel ; Play Protect peut toujours signaler un APK de test sideloadé.


## LCH-28 — Apparence du diagnostic

Le diagnostic natif reprend la palette de l’accueil, les surfaces arrondies et les boutons. Depuis le Launcher, la préférence de thème résolue est transmise à l’activité ; l’APK autonome démarre en sombre. La version Android est lue automatiquement à l’ouverture ; les détails techniques et les options sont repliés par défaut. Les sondes, le rapport JSON, les exports et la configuration privée restent accessibles dans ce volet. Les captures sombre/claire restent jointes à la qualification Android ; aucun essai autoradio n’est revendiqué.
