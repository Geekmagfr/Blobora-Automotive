# CORE-04 — Permission boundary reference

`permissions.py` is a host-side reference for fail-closed permission checks. It is not Android runtime code and does not claim to sandbox untrusted extension code.

## Permission model

- The permission vocabulary is closed: `vehicle.read`, `vehicle.write`, `obd.read`, `obd.write`, `can.read`, `can.write`, `media.control`, `radio.control`, `location.read`, `network`, and `storage`.
- Every extension starts with no grants. The trusted host must provide both the permissions requested by the extension and the subset it explicitly approves.
- An extension receives only a permission it requested. Unknown permissions are rejected.
- `vehicle.write`, `obd.write`, and `can.write` are recognized for clear denial, but can never be granted in this prototype.
- `AuthorizedVehicleReader` mediates `vehicle.read` through the Data Hub's semantic `resolve` and `snapshot` methods. It exposes no DataProvider, bus, raw frame, or Android API.

```python
permissions = PermissionManager()
permissions.configure(
    "trip-viewer",
    requested=["vehicle.read", "location.read"],
    granted=["vehicle.read"],
)
host_reader = AuthorizedVehicleReader(data_hub, permissions)
trip_reader = host_reader.for_extension("trip-viewer")
result = trip_reader.resolve("generic-demo", "vehicle.speed", now)
```

The host retains `PermissionManager` and the `AuthorizedVehicleReader` factory, authenticates the extension identity, and passes only the identity-bound reader to that extension. It also decides how explicit user approval is collected. Calling `configure` or `for_extension` is a trusted host operation, not an extension API.

## Security boundary and limits

This gate enforces access only when callers go through it. Python code in the same process can access other objects it is given; this module does not isolate memory, files, network access, Android APIs, or CPU resources. A production extension runtime needs a separately reviewed platform sandbox and a narrow native bridge before loading untrusted extensions. CORE-07 owns the lifecycle integration. No raw vehicle transport or write operation is provided here.

## Validation

From the repository root, install the isolated test dependency as documented in `requirements-contracts.txt`, then run:

```sh
python -m unittest discover -s tests -p test_permissions.py -v
```

Validation locale : 7 tests CORE-04 ciblés et suite Python complète (62 tests) réussis.
