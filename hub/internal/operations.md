# Exploitation et maintenance

Le Project Hub est un site statique généré localement. Il ne nécessite ni base de données ni service applicatif permanent.

## Commandes

```bash
python3 scripts/hub.py validate
python3 scripts/hub.py
python3 scripts/hub.py build-public
```

Les sorties et journaux sont conservés sous `.local/`, répertoire ignoré par Git. Le serveur de prévisualisation écoute uniquement sur `127.0.0.1`.

## Publication

Après validation du contenu et des médias, publier exclusivement le contenu de `.local/hub-public/`. Ne jamais publier le site local complet, qui contient également les pages internes.
