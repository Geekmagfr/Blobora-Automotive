# Companion — cadrage fonctionnel

## Rôle
Application associée accessible depuis smartphone, tablette et ordinateur, qui récupère et présente des paramètres de bord. Le Companion doit être entièrement responsive et rester utilisable sur les différentes tailles d'écran.

## Progressive Web App (PWA)
Le Companion est une Progressive Web App installable depuis le navigateur et ajoutable à l'écran d'accueil comme une application sur smartphone Android et iOS.

- À la première utilisation, proposer « Installer » / « Rappeler plus tard ». Mémoriser le refus et ne pas répéter automatiquement l'invitation ; conserver un accès manuel dans Réglages. Le report automatique expire après sept jours.
- Ajouter dans Réglages une option permettant à tout moment d'installer ou d'afficher l'aide, selon les possibilités du navigateur et de la plateforme.
- Adapter les instructions et le parcours d'installation aux différences entre Android et iOS.
- L'installation PWA ne doit pas être obligatoire : le Companion reste utilisable dans le navigateur.
- Le service worker peut mettre en cache uniquement la coquille et ses ressources statiques ; il ne conserve aucune réponse d'API privée ni donnée véhicule.
- La production doit être servie sur une origine HTTPS. `localhost` reste autorisé pour le développement local.

Le comportement suit le mécanisme d'installation disponible dans le navigateur : invitation native quand `beforeinstallprompt` est fourni, sinon instructions du système (menu du navigateur sur Android ; Partager → « Sur l’écran d’accueil » dans Safari iOS). Voir les recommandations [MDN sur l’installation PWA](https://developer.mozilla.org/en-US/docs/Web/Progressive_web_apps/Guides/Making_PWAs_installable) et [Apple sur les web apps Safari](https://developer.apple.com/library/archive/documentation/AppleApplications/Reference/SafariWebContent/ConfiguringWebApplications/ConfiguringWebApplications.html).

## Hébergement et échanges J2-01
Le Companion PWA est servi sous la même origine Portal que le module Auto Cloud. Il utilise l'API HTTPS/JSON versionnée du Cloud avec la session Portal existante ; il ne possède ni compte d'identité ni stockage de jeton OAuth distinct. Les réponses API privées ne sont pas conservées hors ligne par le service worker. Voir [Cloud–Companion API v1](../../../contracts/cloud-companion/v1/README.md) et [ADR-0011](../../DECISIONS.md).

## Fonctions décrites à ce stade
- récupération de paramètres de bord ;
- affichage des paramètres récupérés ;
- affichage possible de l'UI commune du Launcher, dont les fonctions attendues et l’état sont suivis dans la [checklist fonctionnelle Launcher](../launcher/FEATURE_CHECKLIST.md), avec le contexte Cloud défini dans le [cahier des charges Auto Cloud](../cloud/README.md).

## Socle web CMP-01
Le prototype statique [`apps/companion/web/`](../../../apps/companion/web/) pose une navigation responsive pour l'accueil, le véhicule et les réglages, ainsi que des états de données indisponibles et de page inconnue. CMP-02 le rend installable comme PWA et disponible hors ligne après première visite en ne mettant en cache que ses ressources statiques. Il ne fait toujours aucun appel Cloud, ne stocke aucune donnée véhicule et n'affiche aucune valeur inventée. Il ne constitue pas encore une intégration authentifiée Portal ni une intégration véhicule.

## Dépendances et frontières
Le Companion consomme des API et schémas partagés. La checklist Launcher décrit les fonctions de l’UI commune ; elle ne définit pas la synchronisation des préférences entre Cloud, Launcher et Companion, qui reste à spécifier. Les données consultables, leur source (autoradio, Blobbox ou Cloud), les permissions et le comportement hors ligne restent à préciser.

## À compléter depuis le cahier des charges individuel
Parcours et écrans détaillés, paramètres exposés, appairage/identité, synchronisation, confidentialité, compatibilité Android/iOS, erreurs, fonctionnement hors ligne et critères d'acceptation restent à définir par les jalons suivants.
