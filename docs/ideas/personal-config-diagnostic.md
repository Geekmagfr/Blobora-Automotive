# ID-15 / ID-16 — Configuration privée et diagnostic durable

Accepté par Eric le 10/12/2026. Format candidat v1 transportable hors ligne, par exemple à la racine d'une clé USB. Import explicite via sélecteur système lorsque le volume est exposé ; aucune lecture automatique supposée, aucun accès global au stockage.

```json
{"schemaVersion":1,"contact":{"email":"test@example.com"}}
```

Le fichier est facultatif. Extensions futures : VIN, immatriculation, surnom, kilométrage initial, première mise en circulation, langue et unités. Séparer ces informations du pack redistribuable, stockage privé local, import avec aperçu, fusion contrôlée et effacement. Aucun secret ni mot de passe ; aucune publication de VIN/email/immatriculation. Les sauvegardes privées avec ces champs sont explicites ; exporter vers communauté exclut les données privées et les métadonnées identifiantes. Préserver les surcharges privées lors d'un import public. Piste de standard transversal Blobora à spécifier avant promotion ; Automotive n'impose pas de format à d'autres projets.

CORE-09 : l'APK de qualification lit uniquement l'e-mail (v1, taille 16 Kio maximum, adresse simple ASCII), n'inclut ni ce champ ni VIN dans le rapport, affiche le destinataire et permet de l'effacer. L'adresse est conservée seulement pendant la session (état de recréation de l'activité compris). Rapport consultable et export JSON, capture de l'écran applicatif visible en PNG, partage système et e-mail avec pièce jointe via URI de lecture temporaire. Confirmation du destinataire puis choix d'une messagerie compatible ; l'utilisateur envoie lui-même. Pas de SMTP, serveur ni permission Internet, aucun compte. Si messagerie absente ou incapable de joindre JSON, export local et partage restent utilisables. Le sélecteur peut ne pas exposer certaines clés USB. Une capture peut inclure le destinataire visible : revoir avant partage.

Cible permanente : diagnostic accessible depuis Paramètres du Launcher (LCH-01), collecte initiale au lancement (CORE-06), décisions conservatrices CORE-05, démarrage léger et activation progressive LCH-02. Désactiver les animations lourdes/3D si capacités faibles ou inconnues ; choix utilisateur dans les limites sûres, requalification et mesure sur matériel. Companion : consultation éventuellement partagée, sans duplication de logique. Pas de minSdk définitif présumé. L'APK de terrain n'est pas le Launcher final.
