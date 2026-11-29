# Sécurité

Le logiciel peut dialoguer avec un système physique.

## Permissions

- vehicle.read
- vehicle.write
- obd.read
- obd.write
- can.read
- can.write
- media.control
- radio.control
- location.read
- network
- storage

## Par défaut

```text
vehicle.write = OFF
obd.write = OFF
can.write = OFF
```

Une extension web ne reçoit jamais :
- socket CAN brut ;
- USB brut ;
- filesystem global ;
- API Android arbitraire.

Toute écriture véhicule doit être explicitement permissionnée, documentée, journalisée et validée.

Le prototype initial reste en lecture seule côté véhicule.

Les extensions distribuées doivent idéalement disposer d'un manifest, d'une licence, de permissions, d'un checksum et d'une signature.

Ne jamais loguer inutilement localisation, identifiants, tokens ou secrets.
