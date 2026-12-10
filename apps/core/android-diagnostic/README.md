# Collecteur Android CORE-06 — source candidate

AndroidDiagnostic.kt est un instantané en lecture seule, sans écran, dépendance tierce, permission supplémentaire ni réseau. La comparaison de la version annoncée (argument facultatif) et de la valeur Build est indicative. Les API conditionnées par SDK sont protégées ; une API indisponible renvoie null. Les informations Build et GL ES sont déclaratives, pas des preuves de compatibilité réelle.

Le fichier est destiné au futur module Kotlin natif (ADR-0009). Le minSdk définitif reste une décision J0. Le banc de qualification isolé compile avec SDK 36 et utilise un APK exclusivement de test (min API 23, cible 28, sans permission). Il exécute le collecteur sur émulateur Android 9/API 28 et valide les rapports avec le schéma partagé. Ces valeurs ne fixent pas le minSdk ni le targetSdk du futur produit. Le build utilise les outils Kotlin/Android déjà présents sur le runner Ubuntu 24.04 ; pas de nouveau framework ou action tierce. La clé de test est éphémère. Aucun APK signé de production ni rapport réel publié. Résultat CI à vérifier avant clôture ; autoradio réel et compatibilité étendue distincts.

Sources API officielles :
- https://developer.android.com/reference/android/os/Build.VERSION
- https://developer.android.com/reference/android/webkit/WebView
- https://developer.android.com/reference/android/app/ActivityManager.MemoryInfo

Contrat : ../../../contracts/android-diagnostic/v1/README.md.


Complément demandé par Eric : [APK autonome de qualification terrain](probe/README.md), distinct du Launcher ; version minimale produit inchangée.
