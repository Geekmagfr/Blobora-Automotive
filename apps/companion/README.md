# Blobora Automotive Companion

**Rôle :** application compagnon accessible depuis un navigateur sur smartphone, tablette et ordinateur. À terme, elle récupérera et présentera les paramètres de bord autorisés.

L'application consomme les API et schémas partagés. Son fonctionnement, les rôles hors ligne/en ligne et les données consultables doivent respecter le cahier des charges du composant et les politiques de confidentialité.

- Cadrage fonctionnel : [documentation Companion](../../docs/components/companion/README.md)
- Prototype CMP-01 / PWA CMP-02 : ouvrir [`web/index.html`](web/index.html) depuis un serveur local ou Portal. Le service worker conserve uniquement les fichiers statiques de la coquille ; l’état du rappel d’installation est le seul stockage local ajouté.
- Contrats : [répertoire partagé](../../contracts/README.md)

La coquille permet de parcourir l’accueil, le détail véhicule, les réglages, l’aide d’installation et l’état de page introuvable. Elle n’affiche aucune donnée véhicule inventée et ne constitue pas encore une intégration Cloud ou véhicule.
