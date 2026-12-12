# Cloud — modèle d'accès privé et d'autorisations

**État :** modèle fonctionnel CLD-01. L'implémentation technique (middleware, stockage des membres et contrôles sur chaque route) reste à réaliser.

## Identité et session

- Blobora Portal est l'autorité d'identité. Auto Cloud ne crée pas de mots de passe ni de comptes d'authentification concurrents.
- L'accès à l'application est privé et exige la permission Portal `cloud.acceder`. Les rôles globaux Portal — Lecteur, Contributeur, Gestionnaire et Administrateur — ne donnent pas, à eux seuls, accès aux véhicules ou à leurs données.
- Si Auto Cloud tourne comme module Portal, il réutilise le principal et la session Portal. S'il est déployé comme application séparée, il s'intègre au fournisseur OIDC Portal selon le flux code d'autorisation + PKCE S256 déjà imposé par Portal ; il crée au besoin une session applicative opaque, révocable, sans conserver de mot de passe.
- Déconnexion, désactivation ou rétrogradation du compte doivent supprimer l'accès Cloud selon les mécanismes de révocation Portal. Une session ancienne ne doit pas conserver un rôle retiré.
- Les actions qui modifient des données exigent un contrôle CSRF. Les cookies de session sont `HttpOnly`, `Secure` en HTTPS et `SameSite`; les jetons ne figurent jamais dans une URL ou un journal.

Référence de compatibilité : [exigences de sécurité du Portal](https://github.com/Geekmagfr/Blobora-Portal/blob/main/SECURITY.md), notamment les sections authentification et autorisation. Le choix entre module Portal et application OIDC reste à confirmer lors de CLD-02/J2.

## Appareils Launcher

J2-03 définit le futur appairage par un flux OAuth d'autorisation d'appareil, approuvé depuis une session Portal par un utilisateur ayant un rôle explicite sur le véhicule. L'octroi est limité à un compte, un appareil, un véhicule et la permission de lecture `vehicle.read`. Les jetons sont révocables ; le renouvellement doit tourner et détecter le rejeu. Aucun secret client ne peut être embarqué dans l'APK. Voir [contrat d'appairage v1](../../../contracts/device-pairing/v1/README.md).

Cette association est une autorisation applicative, pas une preuve d'installation du matériel dans le véhicule. La preuve réelle attend J7.1 ; jusque-là aucun accès Launcher à des données véhicule réelles n'est autorisé par cette proposition.

## Upload GPX depuis le Launcher

Le scope `trip.gpx.upload` est distinct de `vehicle.read` et doit faire l'objet d'une approbation explicite. Il autorise uniquement l'envoi d'un fichier GPX pour le véhicule lié au grant, si le rôle Cloud actuel permet `cloud.trajet.importer`. Il ne donne aucun droit de lire des données véhicule, de lire les trajets Cloud, d'exporter des données ou de commander le véhicule. Voir [contrat GPX Upload v1](../../../contracts/trip-gpx-upload/v1/README.md). Le Portal ne fournit pas encore ces grants ou routes.

## Entretiens véhicule (à spécifier)

Le futur lot CLD-13/CLD-14 applique ces mêmes contrôles au [module Entretiens](../../VEHICLE_MAINTENANCE.md). Les permissions métier et scopes d'appareil distincts restent à définir par le contrat. Aucun droit de lecture/modification d'entretiens n'est implicitement accordé par `cloud.acceder`, `vehicle.read` ou `trip.gpx.upload` ; toute donnée relève d'un véhicule autorisé, sans droit d'écriture sur le bus.

## Deux niveaux d'autorisation

Chaque accès doit satisfaire les deux contrôles suivants :

1. **Accès à l'application** : l'utilisateur est authentifié par Portal et possède `cloud.acceder`.
2. **Accès au véhicule** : l'utilisateur possède un rôle explicite sur le véhicule demandé.

Un identifiant de véhicule fourni dans une URL, un formulaire, un fichier GPX ou une requête API ne constitue jamais une autorisation. Chaque lecture et écriture est filtrée côté serveur avec l'identité authentifiée et l'appartenance au véhicule. Les fichiers importés sont protégés par le même contrôle. L'absence de règle ou une identité inconnue entraîne un refus.

Le rôle global Administrateur de Portal ne contourne pas cette séparation. Aucun accès de support implicite (« break glass ») n'est défini par CLD-01.

## Rôles par véhicule

Les rôles ci-dessous sont propres à Auto Cloud et ne remplacent pas les rôles globaux de Portal. Les permissions ne s'étendent qu'aux véhicules explicitement associés à l'utilisateur.

| Action | Propriétaire | Éditeur | Lecteur |
|---|---:|---:|---:|
| Consulter véhicule, trajets, pleins et configuration autorisés | Oui | Oui | Oui |
| Modifier les métadonnées et champs saisis par l'utilisateur | Oui | Oui | Non |
| Importer un GPX pour ce véhicule | Oui | Oui | Non |
| Ajouter ou modifier une saisie de plein/recharge | Oui | Oui | Non |
| Exporter les données du véhicule | Oui | Non | Non |
| Supprimer trajets, pleins ou fichiers importés | Oui | Non | Non |
| Inviter, retirer ou changer le rôle d'un membre | Oui | Non | Non |
| Transférer la propriété ou supprimer le véhicule et ses données Cloud | Oui | Non | Non |

Le propriétaire est une association explicite, jamais une déduction à partir d'un VIN ou d'un identifiant devinable. Le processus de preuve d'association à un véhicule réel est hors CLD-01 et doit être défini avant toute ingestion réelle.

## Permissions à implémenter

Les routes Cloud utiliseront des permissions nommées sous le préfixe `cloud.*`, distinctes des permissions Core `vehicle.read/write` qui protègent l'accès aux données du véhicule depuis le Launcher :

- `cloud.acceder` — ouvrir l'application ;
- `cloud.vehicule.consulter` — consulter un véhicule auquel l'utilisateur est associé ;
- `cloud.vehicule.modifier` — modifier les métadonnées autorisées ;
- `cloud.trajet.consulter`, `cloud.trajet.modifier`, `cloud.trajet.importer`, `cloud.trajet.exporter`, `cloud.trajet.supprimer` ;
- `cloud.plein.consulter`, `cloud.plein.modifier`, `cloud.plein.supprimer` ;
- `cloud.membres.gerer` — gérer les associations et rôles d'un véhicule ;
- `cloud.vehicule.supprimer` — suppression explicite des données Cloud du véhicule.

Le masquage d'un bouton n'est jamais un contrôle d'accès. Les permissions doivent être vérifiées côté serveur avant chaque lecture restreinte et chaque écriture. L'attribution d'une permission à un rôle ne suffit pas sans appartenance au véhicule correspondant.

## Séparation des données, confidentialité et audit

- Chaque trajet, plein, package de configuration et fichier GPX appartient à un seul identifiant de véhicule ; les requêtes ne retournent que les objets pour lesquels la vérification d'appartenance a réussi.
- Une erreur d'autorisation ne révèle pas l'existence, le nom ou le propriétaire d'un autre véhicule ; les détails de localisation et de contenu ne sont pas inclus dans les messages d'erreur.
- Les composants partagent le code sémantique `ACCESS_DENIED` défini dans [Shared error envelope v1](../../../contracts/errors/v1/README.md). Le contrat ne définit pas le statut HTTP ; quel que soit le transport, le refus ne doit pas confirmer l'existence d'un véhicule auquel le principal n'a pas accès.
- Aucun partage public, lien anonyme, export implicite ou import de GPX sans action explicite n'est activé par défaut.
- Journaliser les changements d'accès, imports, exports et suppressions avec l'identité et le véhicule concernés, sans écrire jetons, secrets, coordonnées GPX ou télémétrie détaillée dans les journaux.
- Révocation d'un membre : les requêtes suivantes et les sessions applicatives réévaluent les droits avant tout accès aux données de ce véhicule.

## Vérifications d'implémentation à conserver

CLD-01 définit la politique ; il ne prétend pas prouver son application dans un service qui n'existe pas encore. Les tâches d'implémentation devront vérifier au minimum : anonyme refusé, rôle Lecteur sans écriture, Éditeur sans gestion des membres/export/suppression, absence d'accès entre deux véhicules, refus après révocation et protection des fichiers GPX. Les routes de lecture restreinte seront également testées sans association de véhicule.
