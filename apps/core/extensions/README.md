# CORE-07 — Extension Manager reference

This Python host reference validates extension metadata, evaluates prerequisites through CORE-05, and tracks registration and authorization state. A trusted host supplies the approved permission subset. Access defaults to none, and CORE-04 continues to disable vehicle, OBD, and CAN writes.

`enable` accepts only the host's supported API version and non-incompatible capability results. Missing or unknown required capabilities remain incompatible; optional gaps are accepted as degraded by CORE-05. `disable` and `remove` revoke permission grants. Records are in memory and removal leaves a tombstone for deterministic lifecycle checks.

The `enabled` state means the host accepted the metadata and approval state. This module has no extension loader or execution interface. It does not isolate memory, files, network access, Android APIs, or CPU resources. Production execution must remain blocked until a separately reviewed platform runtime provides and verifies OS-level isolation. This reference does not claim that a Python object or process boundary is a sandbox.

## Validation

From the repository root:

```sh
python -m unittest discover -s tests -p test_extensions.py -v
```
