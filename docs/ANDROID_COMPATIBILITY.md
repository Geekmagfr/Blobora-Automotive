# Compatibilité Android

## Objectif

Fonctionner sur autoradios Android chinois anciens et parfois incohérents.

Collecter notamment :
- `SDK_INT` ;
- `RELEASE` ;
- fabricant ;
- modèle ;
- hardware/board ;
- ABI ;
- RAM ;
- résolution/densité ;
- WebView ;
- OpenGL ES.

Séparer :
```text
declared
observed
method
confidence
```

Exemple :
```json
{
  "android": {
    "declared": "13",
    "release": "9",
    "sdk": 28,
    "status": "inconsistent"
  }
}
```

Une incohérence ne prouve pas nécessairement une falsification. Le logiciel doit rester factuel.

Le `minSdk` définitif est une décision J0.

Toute capacité absente conduit à désactivation ou mode dégradé, jamais à un crash.

Profil de test faible :
```text
1 Go RAM
ARM
Android ancien
OpenGL ES 2.0
WebView ancien
```


## CORE-06 : rapport v1 proposé

Voir [contrat et exemples](../contracts/android-diagnostic/v1/README.md) et [source Kotlin candidate](../apps/core/android-diagnostic/README.md). Les champs Build et GL ES sont déclarés, les mesures via API ne constituent pas une preuve indépendante. Le minSdk reste à décider ; aucune compilation ou validation matérielle à ce stade.
