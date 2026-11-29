# Extensions et thèmes

Les extensions sont l'équivalent des plugins d'un CMS.

Manifest :
```json
{
  "id": "trip-manager",
  "name": "Gestion des trajets",
  "version": "1.0.0",
  "api": "1",
  "license": "GPL-3.0-or-later",
  "permissions": ["vehicle.read", "storage"]
}
```

Cycle :
```text
available → installed → enabled/disabled → updated → removed
```

Extensions web possibles en HTML/CSS/JS/TypeScript.

Le bridge natif expose uniquement une API blanche.

Une extension qui plante ne doit pas faire tomber le Core.

Les thèmes modifient l'apparence, jamais la logique véhicule.

Catalogue futur :
- auteur ;
- version ;
- licence ;
- permissions ;
- compatibilité ;
- taille ;
- checksum ;
- signature ;
- changelog.
