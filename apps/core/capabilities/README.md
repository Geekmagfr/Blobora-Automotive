# CORE-05 — Capability Manager reference

This host-side Python reference compares an extension's required and optional hardware/software prerequisites with facts observed by a trusted caller. It does not probe a device, load an extension, or activate one.

```python
from manager import CapabilityManager, CapabilityRequirements

requirements = CapabilityRequirements(
    required=["software.android_api_26"],
    optional=["hardware.bluetooth_le"],
)
result = CapabilityManager().evaluate(
    requirements,
    observed={"software.android_api_26": True},
    declared=["hardware.bluetooth_le"],
)
assert result.compatibility.value == "compatible_degraded"
```

Capability identifiers use `hardware.*` or `software.*`. The caller supplies observed probe outcomes: `True` means confirmed available, `False` means confirmed unavailable, and a missing identifier means unknown. Unverified declarations, including firmware claims, are retained only as context and never satisfy a prerequisite.

The outcome is deterministic: an absent or unknown required prerequisite is `incompatible`; a missing or unknown optional prerequisite is `compatible_degraded`; all prerequisites observed available is `compatible`. Each requirement has a stable reason code. Inputs and outputs contain capability identifiers only; the manager accepts no vehicle profile, VIN, observation values, or transport data.

This module is a decision reference, not an Android integration, device probe, permission system, extension loader, or operating-system sandbox. CORE-07 owns extension lifecycle integration.

## Validation

From the repository root:

```sh
python -m unittest discover -s tests -p test_capabilities.py -v
```
