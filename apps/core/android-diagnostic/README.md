# Collecteur Android CORE-06 — source candidate

AndroidDiagnostic.kt est un instantané en lecture seule, sans écran, dépendance tierce, permission supplémentaire ni réseau. La comparaison de la version annoncée (argument facultatif) et de la valeur Build est indicative. Les API conditionnées par SDK sont protégées ; une API indisponible renvoie null. Les informations Build et GL ES sont déclaratives, pas des preuves de compatibilité réelle.

Le fichier est destiné au futur module Kotlin natif (ADR-0009). Le dépôt ne contient pas encore de configuration Gradle/SDK Android ; le minSdk définitif reste une décision J0. Cette source **n'est pas compilée ni exécutée** à ce stade. Ne pas considérer cette PR comme une livraison de CORE-06 : intégrer au module après choix J0, compiler, tester le collecteur contre le schéma et vérifier les résultats sur émulateur ou appareil.

Sources API officielles :
- https://developer.android.com/reference/android/os/Build.VERSION
- https://developer.android.com/reference/android/webkit/WebView
- https://developer.android.com/reference/android/app/ActivityManager.MemoryInfo

Contrat : ../../../contracts/android-diagnostic/v1/README.md.
