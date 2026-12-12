# Blobora Automotive Companion

**Rôle :** application compagnon accessible depuis un navigateur sur smartphone, tablette et ordinateur. À terme, elle récupérera et présentera les paramètres de bord autorisés.

L'application consomme les API et schémas partagés. Son fonctionnement, les rôles hors ligne/en ligne et les données consultables doivent respecter le cahier des charges du composant et les politiques de confidentialité.

- Cadrage fonctionnel : [documentation Companion](../../docs/components/companion/README.md)
- Prototype CMP-01 : ouvrir [`web/index.html`](web/index.html) dans un navigateur. Il s’agit d’une coquille locale statique, sans compte, réseau, stockage, PWA ni connexion véhicule.
- Contrats : [répertoire partagé](../../contracts/README.md)

La coquille permet de parcourir l’accueil, le détail véhicule, les réglages et l’état de page introuvable. Elle n’affiche aucune donnée véhicule inventée et ne constitue pas encore une application de production ni une PWA.
