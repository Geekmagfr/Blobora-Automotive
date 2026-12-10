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


## Diagnostic permanent et démarrage adaptatif (ID-16)

Le Launcher définitif expose le diagnostic dans Paramètres et collecte les capacités au lancement avant d'activer animations, 3D ou autres extensions coûteuses. CORE-06 collecte et qualifie ; CORE-05 décide selon les capacités observées, les incertitudes et des seuils documentés ; LCH-02 démarre sur une UI légère, puis active uniquement les capacités éprouvées, permet le retour au mode léger et un nouveau diagnostic. Aucune présomption de minSdk produit. Ne pas traiter SDK, RAM ou OpenGL déclarés comme un benchmark de fluidité ; vérifier sur matériel. Le Companion peut consulter un rapport partagé sans lancer le diagnostic du Launcher à distance. Le prototype CORE-09 est autonome, pas une implémentation du démarrage adaptatif.
