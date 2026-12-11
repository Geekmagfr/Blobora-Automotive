# Compatibilité Android

## Objectif

Fonctionner sur autoradios Android anciens et parfois incohérents **et** sur plateformes Android modernes, smartphone, tablette ou Blobbox Android. La légèreté du socle n'est pas un plafond de performances.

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

Voir [contrat et exemples](../contracts/android-diagnostic/v1/README.md) et [source Kotlin candidate](../apps/core/android-diagnostic/README.md). Les champs Build et GL ES sont déclarés, les mesures via API ne constituent pas une preuve indépendante. Le minSdk reste à décider ; aucune compilation ou validation matérielle à ce stade. SIM-05 intègre au simulateur un profil anonymisé issu d'un diagnostic d'autoradio (SDK 28, RELEASE 12, déclaration 15) afin de tester le traitement d'une incohérence sans publier le rapport brut ni prétendre qualifier l'appareil.


## Diagnostic permanent et démarrage adaptatif (ID-16)

Le Launcher définitif expose le diagnostic dans Paramètres et collecte les capacités au lancement avant d'activer animations, 3D ou autres extensions coûteuses. CORE-06 collecte et qualifie ; CORE-05 décide selon les capacités observées, les incertitudes et des seuils documentés ; LCH-02 démarre sur une UI légère, puis active uniquement les capacités éprouvées, permet le retour au mode léger et un nouveau diagnostic. Aucune présomption de minSdk produit. Ne pas traiter SDK, RAM ou OpenGL déclarés comme un benchmark de fluidité ; vérifier sur matériel. Le Companion peut consulter un rapport partagé sans lancer le diagnostic du Launcher à distance. Le prototype CORE-09 est autonome, pas une implémentation du démarrage adaptatif.

## Compatibilité ascendante et performances (CORE-11)

- Le prototype conserve minSdk 19 (minimum technique, pas un engagement produit), compileSdk 36 et cible targetSdk 36. Les mises à niveau du SDK cible font partie du MCO ; ne pas abaisser la cible pour contourner les protections Android.
- Qualification CI sur API 28 et 36 ; ajouter les nouvelles versions et qualifier le minimum réel après collecte terrain. Un émulateur ne mesure pas les performances physiques.
- CORE-05/LCH-02 : démarrage léger, puis niveaux léger, standard et avancé selon mesures réelles (latence UI, mémoire, GPU, fluidité, thermique), avec retour automatique au niveau inférieur et choix utilisateur. Pas de plafond lié uniquement à l'âge du véhicule ou au SDK annoncé.
- Blobbox : qualifier séparément capacités locales de l'écran et capacités de calcul du boîtier (CPU/GPU, accélération, réseau, latence, disponibilité). Une Blobbox puissante peut exécuter des traitements additionnels sans imposer leur rendu lourd à un autoradio faible. Déconnexion : fonctions essentielles locales et mode dégradé. Aucune plateforme matérielle présumée.
- Play Protect et signature : une cible moderne ne garantit pas l'absence de signalement d'un APK sideloadé ; ne pas désactiver les protections. Clé de test éphémère, non destinée à la distribution finale.
