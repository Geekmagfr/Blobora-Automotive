"""Built-in logical simulation profiles, not physical bus definitions."""

MOTOR = ("vehicle.speed", "vehicle.rpm", "vehicle.engine.temperature")
BODY = (
    "vehicle.doors.driver", "vehicle.doors.passenger", "vehicle.doors.rearLeft",
    "vehicle.doors.rearRight", "vehicle.tailgate", "vehicle.hood",
    "vehicle.lights.hazard", "vehicle.lights.leftIndicator",
    "vehicle.lights.rightIndicator", "vehicle.lights.lowBeam",
    "vehicle.lights.highBeam", "vehicle.lights.brake", "vehicle.lights.reverse",
    "vehicle.gear.reverse",
)

def catalog(signals):
    """Return fresh metadata; all channels are scenario assumptions."""
    def profile(id, label, channels, mapping):
        return dict(id=id, label=label, origin="SIMULATED", channels=channels,
                    sources={signal: mapping.get(signal, "UNASSIGNED") for signal in signals})
    generic = profile("generic-demo", "Générique · sans réseau", ["GENERIC"],
                      dict.fromkeys(signals, "GENERIC"))
    psa = profile("peugeot-307-2004-aee2001-demo",
                  "Peugeot 307 SW 2004 · hypothèse VAN/OBD",
                  ["VAN", "OBD", "CAN"],
                  {**dict.fromkeys(MOTOR, "OBD"), **dict.fromkeys(BODY, "VAN")})
    can = profile("generic-can-demo", "Générique · CAN logique", ["CAN"],
                  dict.fromkeys(signals, "CAN"))
    return {p["id"]: p for p in (generic, psa, can)}
