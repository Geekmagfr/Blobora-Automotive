"""Separate versioned driving scenario format; validation precedes mutation."""
from simulator.powertrain import Powertrain, PROFILES

def validate(data):
    if (not isinstance(data, dict) or set(data) != {"driveScenarioVersion", "origin", "name", "profile", "steps"}
            or type(data["driveScenarioVersion"]) is not int or data["driveScenarioVersion"] != 1
            or data["origin"] != "SIMULATED" or not isinstance(data["name"], str)
            or not 1 <= len(data["name"].strip()) <= 100
            or not isinstance(data["profile"], str) or data["profile"] not in PROFILES
            or not isinstance(data["steps"], list) or not 1 <= len(data["steps"]) <= 200):
        raise ValueError("Scénario de conduite invalide")
    # Exercise isolated model to validate each step; bounded by 200 × 1 s.
    model = Powertrain(PROFILES[data["profile"]])
    for step in data["steps"]:
        model.step(step)
    return {**data, "name": data["name"].strip(), "steps": [dict(s) for s in data["steps"]]}
