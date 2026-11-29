# Vehicle API

Contrat générique entre sources de données et extensions.

Exemples :
```text
vehicle.speed
vehicle.rpm
vehicle.fuel.level
vehicle.engine.temperature
vehicle.engine.running
vehicle.doors.driver
vehicle.doors.passenger
vehicle.doors.rearLeft
vehicle.doors.rearRight
vehicle.tailgate
vehicle.hood
vehicle.lights.hazard
vehicle.lights.leftIndicator
vehicle.lights.rightIndicator
vehicle.lights.lowBeam
vehicle.lights.highBeam
vehicle.lights.brake
vehicle.lights.reverse
```

Événements :
```text
DOOR_DRIVER_OPEN
DOOR_DRIVER_CLOSED
HAZARD_ON
HAZARD_OFF
ENGINE_STARTED
ENGINE_STOPPED
LOW_FUEL
ENGINE_OVERHEAT
BRAKE_ON
REVERSE_ON
```

Provenance :
`OBD_STANDARD`, `CAN`, `VEHICLE_SPECIFIC`, `HEAD_UNIT_MCU`, `SIMULATED`, `UNKNOWN`.

Ne jamais fabriquer une donnée absente.

Séparer strictement State et Command.

API versionnée.
