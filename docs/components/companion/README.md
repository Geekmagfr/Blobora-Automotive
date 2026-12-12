# Companion — cadrage fonctionnel

## Rôle
Application associée accessible depuis smartphone, tablette et ordinateur, qui récupère et présente des paramètres de bord. Le Companion doit être entièrement responsive et rester utilisable sur les différentes tailles d'écran.

## Progressive Web App (PWA)
Le Companion est une Progressive Web App installable depuis le navigateur et ajoutable à l'écran d'accueil comme une application sur smartphone Android et iOS.

- À la première utilisation, proposer un pop-up invitant l'utilisateur à installer l'application, avec les choix « Installer » / « Accepter » et « Rappeler plus tard ». Ne pas répéter l'invitation à chaque ouverture après un refus ; permettre de la retrouver dans le menu.
- Ajouter au menu une option permettant à tout moment d'installer ou d'activer le mode PWA, selon les possibilités du navigateur et de la plateforme.
- Adapter les instructions et le parcours d'installation aux différences entre Android et iOS.
- L'installation PWA ne doit pas être obligatoire : le Companion reste utilisable dans le navigateur.

## Hébergement et échanges J2-01
Le Companion PWA est servi sous la même origine Portal que le module Auto Cloud. Il utilise l'API HTTPS/JSON versionnée du Cloud avec la session Portal existante ; il ne possède ni compte d'identité ni stockage de jeton OAuth distinct. Les réponses API privées ne sont pas conservées hors ligne par le service worker. Voir [Cloud–Companion API v1](../../../contracts/cloud-companion/v1/README.md) et [ADR-0011](../../DECISIONS.md).

## Fonctions décrites à ce stade
- récupération de paramètres de bord ;
- affichage des paramètres récupérés ;
- affichage possible de l'UI commune du Launcher, comme défini dans le cahier des charges Cloud.

## Socle web CMP-01
Le prototype statique [`apps/companion/web/`](../../../apps/companion/web/) pose une navigation responsive pour l'accueil, le véhicule et les réglages, ainsi que des états de données indisponibles et de page inconnue. Il ne fait aucun appel réseau, ne stocke aucune donnée et n'affiche aucune valeur véhicule simulée. Ce socle se consulte directement dans un navigateur ; il ne constitue ni une PWA ni une intégration Cloud.

## Dépendances et frontières
Le Companion consomme des API et schémas partagés. Les données consultables, leur source (autoradio, Blobbox ou Cloud), la synchronisation, les permissions et le comportement hors ligne restent à préciser.

## À compléter depuis le cahier des charges individuel
Parcours et écrans détaillés, paramètres exposés, appairage/identité, synchronisation, confidentialité, compatibilité Android/iOS, erreurs, fonctionnement hors ligne et critères d'acceptation restent à définir par les jalons suivants.
