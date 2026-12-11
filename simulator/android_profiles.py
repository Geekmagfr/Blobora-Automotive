"""Synthetic Android environment profiles for the local simulator.

Profiles are demonstrations, not measurements of the host running the simulator.
"""
from copy import deepcopy
import json
from pathlib import Path

ROOT = Path(__file__).parents[1]
CONTRACT_EXAMPLES = ROOT / "contracts/android-diagnostic/v1/examples"
SIMULATOR_EXAMPLES = ROOT / "simulator/examples"

_DEFINITIONS = (
    {
        "id": "autoradio-api28-anonymized-demo",
        "label": "Autoradio fourni · API 28 · versions incohérentes",
        "path": SIMULATOR_EXAMPLES / "android-api28-anonymized.json",
    },
    {
        "id": "android-coherent-demo",
        "label": "Android API 28 · cohérent · synthétique",
        "path": CONTRACT_EXAMPLES / "coherent.json",
    },
    {
        "id": "android-unknown-demo",
        "label": "Android · capacités inconnues",
        "path": CONTRACT_EXAMPLES / "unavailable.json",
    },
)


def catalog():
    """Return fresh profile records; callers cannot mutate the built-in catalog."""
    result = []
    for definition in _DEFINITIONS:
        document = json.loads(definition["path"].read_text(encoding="utf-8"))
        if definition["id"] == "autoradio-api28-anonymized-demo":
            diagnostic = document["diagnostic"]
            extra = {
                "sdkExpectedRelease": "9",
                "sdkReleaseConsistency": "inconsistent",
                "displayedSdkConsistency": "inconsistent",
                "apiSdkConflicts": [],
                "apiProbes": [
                    {"introducedApi": 21, "name": "Size", "status": "success"},
                    {"introducedApi": 23, "name": "Process.is64Bit", "status": "success"},
                    {"introducedApi": 24, "name": "LocaleList.getDefault", "status": "success"},
                    {"introducedApi": 26, "name": "VibrationEffect.createOneShot", "status": "success"},
                    {"introducedApi": 30, "name": "SdkExtensions.getExtensionVersion", "status": "missing"},
                ],
                "note": (
                    "Profil synthétique anonymisé dérivé du diagnostic fourni ; aucun identifiant "
                    "fabricant, modèle ou carte n’est conservé."
                ),
            }
        else:
            diagnostic = document
            extra = {
                "sdkExpectedRelease": None,
                "sdkReleaseConsistency": "unknown",
                "displayedSdkConsistency": "unknown",
                "apiSdkConflicts": [],
                "apiProbes": [],
                "note": "Données synthétiques du contrat Android Diagnostic v1.",
            }
        result.append({
            "id": definition["id"],
            "label": definition["label"],
            "origin": "SIMULATED",
            "diagnostic": diagnostic,
            **extra,
        })
    return deepcopy(result)


def get_profile(profile_id):
    """Return a fresh profile by exact id, or None for unknown identifiers."""
    return next((profile for profile in catalog() if profile["id"] == profile_id), None)
