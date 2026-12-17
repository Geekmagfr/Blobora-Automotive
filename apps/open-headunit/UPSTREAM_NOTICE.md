# Open Headunit intégré à Blobora Launcher

Le moteur Open Headunit est importé depuis [andreknieriem/open-headunit](https://github.com/andreknieriem/open-headunit) à la révision consignée dans [`UPSTREAM_REVISION`](UPSTREAM_REVISION). Son code amont est distribué sous **GNU Affero General Public License v3.0**. Le texte de licence est fourni à la racine du dépôt (`LICENSE`) et l'attribution de Michael Reid dans [`COPYRIGHT_MICHAEL_REID_GPLv3AFFERO.txt`](COPYRIGHT_MICHAEL_REID_GPLv3AFFERO.txt).

Les sources Kotlin/Java, C++, AIDL, ressources Android, bibliothèques natives et module de contrat amont restent dans `app/src/main/` et `contract/src/main/`. Les modifications Blobora du build et du manifeste adaptent ces sources au même APK que le Launcher : l'identifiant de l'application devient `org.blobora.automotive.launcher`, le lancement d'accueil appartient à `HomeActivity`, et l'écran Open Headunit reste accessible dans une tâche séparée.

La configuration de build importe également les sources locales du Launcher et de son écran Info autoradio. Les ressources d'interface Blobora sont ajoutées comme assets au moment du build ; le WebView garde JavaScript et les chargements réseau bloqués. Le réglage Open Headunit reste désactivé par défaut et n'active aucun démarrage automatique.

Les dépendances amont et leurs licences doivent rester vérifiables lors de chaque mise à jour. Cette notice ne remplace pas l'inventaire des licences des bibliothèques incluses dans l'APK.
