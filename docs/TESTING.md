# Tests et validation

## Ordre

```text
Unit
↓
Integration
↓
Simulator
↓
Emulator / BlueStacks / Tablet
↓
Head Unit
↓
Vehicle
```

## Scénarios minimum

Portes :
- toutes fermées ;
- conducteur ;
- passager ;
- arrière gauche/droite ;
- coffre ;
- capot ;
- combinaisons.

Éclairage :
- position ;
- croisement ;
- route ;
- antibrouillard ;
- clignotants ;
- warnings ;
- stop ;
- recul.

Moteur :
- off ;
- on ;
- ralenti ;
- haut régime ;
- température ;
- surchauffe.

Carburant :
- 100 % ;
- 50 % ;
- 10 % ;
- réserve.

Défauts :
- ABS ;
- ESP ;
- airbag ;
- moteur ;
- générique.

Conduite :
- vitesse 0 ;
- vitesse faible ;
- vitesse élevée ;
- marche arrière ;
- frein ;
- frein à main.

Compatibilité :
- Android ancien ;
- Android récent ;
- version déclarée incohérente ;
- faible RAM ;
- WebView ancien ;
- GPU faible.

Tout bug reproductible corrigé doit devenir un test lorsque possible.
