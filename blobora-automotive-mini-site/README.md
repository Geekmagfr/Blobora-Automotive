# Blobora Automotive — mini site

Mini-site statique de présentation de la plateforme et de ses quatre briques : Launcher, Companion, Blobora Auto Cloud et Blobbox.

## Mise à jour à chaque jalon

À chaque jalon validé, mettre à jour la page et ajouter au journal son numéro, la version, la date et les évolutions livrées. Capturer ensuite l'image et l'enregistrer sous assets/captures/jalons/Jx-vX.Y.Z.png. Ne pas créer de capture ou d'entrée de livraison pour un jalon non validé. Les consignes complètes figurent dans CLAUDE.md à la racine du dépôt.

## Structure

- index.html
- assets/style.css
- assets/app.js
- assets/blobora-logo.png
- assets/captures/jalons/ (captures ajoutées au fil des jalons)

## Utilisation

Aucune dépendance serveur n'est nécessaire. Depuis ce dossier, lancer :

    python3 -m http.server 8080

Puis ouvrir http://localhost:8080.
