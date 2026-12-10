# Blobora Diagnostic — APK de qualification terrain

Application autonome et expérimentale, sans connexion véhicule, permission réseau ni compte. Ouvrir les paramètres Android, relever la version affichée, revenir dans l'application, la saisir et lancer le diagnostic. Le rapport compare la saisie, RELEASE, SDK_INT et la famille Android associée au SDK, puis exécute des sondes publiques inoffensives indépendamment du SDK annoncé. L'API VibrationEffect construit seulement un objet, sans vibration. Une API absente ou une exception est signalée, jamais transformée en preuve de version exacte.

Exporter JSON via le sélecteur système (aucune permission stockage) ou copier le JSON si le sélecteur est indisponible. Le fichier contient le contrat diagnostic v1 dans diagnostic, les sondes et incohérences dans l'enveloppe probeVersion 1. Aucune lecture de VIN, IMEI, numéro de série, identifiant unique ou localisation. Le modèle et les caractéristiques matérielles peuvent néanmoins identifier une configuration : revoir avant partage.

L'APK impose techniquement un minSdk de 19 pour le sélecteur de documents ; cela n'est **pas** le minSdk définitif du Launcher ni une garantie de fonctionnement sur toutes les versions >=19. Qualification initiale sur Android 9. Installation manuelle future uniquement ; aucune installation à distance. APK signé avec une clé de test éphémère, usage de qualification uniquement ; une autre build peut imposer la désinstallation de l'ancienne version. Aucun déploiement.

GitHub Actions construit et joint l'APK et SHA-256 à l'artefact blobora-diagnostic-test. Vérifier la somme avant installation. L'export lui-même nécessite validation interactive sur autoradio.
