# Releases et OTA

Sources :
- serveur privé ;
- GitHub Releases ;
- GitLab Releases.

Manifest exemple :
```json
{
  "version": "0.1.0",
  "minAndroidApi": 26,
  "url": "https://example.invalid/release.apk",
  "sha256": "...",
  "signature": "..."
}
```

Vérifier :
1. version ;
2. compatibilité ;
3. checksum ;
4. signature.

Utiliser le mécanisme Android approprié pour l'installation.

Prévoir une stratégie de rollback.
