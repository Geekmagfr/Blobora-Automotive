# Shared error envelope v1

J1-02 : vocabulaire sémantique versionné et neutre du transport. Le schéma strict et les exemples synthétiques se trouvent dans [error.schema.json](error.schema.json) et [synthetic-errors.json](examples/synthetic-errors.json).

## Codes

| Code | Sens |
|---|---|
| `INVALID_INPUT` | Requête ou donnée fournie non conforme au contrat. |
| `UNAUTHENTICATED` | Identité ou session absente ou non vérifiée. |
| `ACCESS_DENIED` | Permission ou association requise absente ; ne révèle pas l'existence d'une ressource privée. |
| `NOT_FOUND` | Ressource non sensible inexistante, ou absence pouvant être révélée sans fuite d'accès. Pour les ressources privées, préférer `ACCESS_DENIED` si la distinction révélerait leur existence. |
| `CONFLICT` | État actuel incompatible avec l'opération demandée. |
| `UNAVAILABLE` | Fonction ou donnée temporairement indisponible ; aucune promesse de reprise automatique n'est impliquée. |
| `UNSUPPORTED_VERSION` | Version du contrat non prise en charge. |
| `INTERNAL` | Erreur inattendue, sans détail interne exposé au client. |

## Règles

- L'enveloppe ne contient que `errorSchemaVersion` et `code` ; le client associe le code à un libellé localisé.
- Ne pas inclure secret, jeton, VIN, identifiant de compte, détail de requête, nom de fichier privé, localisation, trace ou message d'exception.
- Le schéma ne définit ni statut HTTP, ni transport, ni identifiant de corrélation, ni nouvelle tentative, ni délai de reprise ; J2 définira ces aspects.
- L'ajout ou le retrait d'un code change le vocabulaire fermé et nécessite une révision versionnée coordonnée avec les producteurs et consommateurs.

Ce contrat ne prouve pas qu'un composant applique ces règles. Chaque implémentation devra tester les refus et la non-divulgation selon sa politique d'accès.
