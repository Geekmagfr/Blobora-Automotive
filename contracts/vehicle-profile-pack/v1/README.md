# Pack véhicule v1 — contrat candidat CORE-10

Archive ZIP déclarative, avec manifeste JSON strict à la racine. Identifiant, révision entière, marque/modèle, version Vehicle API et licence obligatoires. Génération, moteur, transmission et sections facultatifs ; aucune valeur manquante n'est inventée. Un pack minimal ne fournit aucune capacité supplémentaire. Une section présente n'est pas nécessairement compatible ni exploitable.

| Section | Emplacement fixe |
|---|---|
| technical | vehicle.json |
| networks | networks.json |
| powertrain | powertrain.json |
| learning | learning.json |
| model3d | assets/vehicle.glb |

Chaque section déclare chemin, taille exacte, SHA-256, licence et provenance (documented, estimated, measured, simulated, unknown). Les contenus JSON sont seulement vérifiés comme objets JSON ; leurs schémas métier, permissions, licences effectives, confidentialité et compatibilité restent à qualifier. GLB réservé comme donnée opaque : aucune analyse ou ouverture par un moteur 3D. Aucune commande CAN/VAN/OBD, aucun script, firmware, URL de chargement, extraction ou exécution autorisés par cet inspecteur.

`info-perso.json` est une entrée privée facultative séparée du manifeste redistribuable. L'inspecteur la refuse par défaut ; option locale `--private` pour autoriser sa présence et vérifier que c'est un objet version 1. Aucun contenu privé n'est retourné. Cela ne prouve pas l'absence de PII dans les champs libres ou sections : l'export communautaire devra reconstruire une archive à partir de champs autorisés, revue et consentement, jamais transférer directement un ZIP privé. Aucun export communautaire implémenté dans ce lot.

## Qualification locale

Depuis la racine, installer les dépendances de tests existantes puis lancer `python tools/inspect_vehicle_pack.py chemin.zip`. Option `--private` pour une archive personnelle. Code retour non nul en cas de refus. Résultat : sections présentes/manquantes, présence privée, intégrité vérifiée, signature non vérifiée, activation NOT_QUALIFIED. Aucun nouveau runtime Android. Les digests détectent une incohérence avec le manifeste et ne prouvent pas l'origine ou l'authenticité ; aucune signature validée.

Limites : ZIP jusqu'à 24 Mio, total décompressé déclaré 22 Mio, manifeste 64 Kio, JSON métier 256 Kio par section, données privées 16 Kio, GLB 20 Mio, nombre maximum de sept entrées. Noms exacts, aucune entrée non déclarée, chemin relatif fixe, aucun doublon, répertoire, lien, chiffrement ou compression autre que stored/deflate. Contrôle du CRC par la bibliothèque ZIP et de SHA-256 en lecture bornée. Aucun fichier extrait. La version v1 non reconnue ou une Vehicle API incompatible est refusée ; extension du format via version ultérieure et tests.

[Exemple minimal synthétique](examples/minimal.manifest.json). Les tests construisent les ZIP temporaires à partir de fixtures ; aucun fichier véhicule réel.
