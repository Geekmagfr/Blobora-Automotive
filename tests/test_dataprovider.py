"""CORE-02 lifecycle and fail-closed synthetic adapter tests."""
import copy
import json
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "apps/core/dataprovider"))
from provider import Capabilities, DataProvider, MAX_BATCH, ProviderError, Session, State

FIXTURES = json.loads((ROOT / "contracts/vehicle-api/v1/examples/synthetic-observations.json").read_text())


class Fake(DataProvider):
    def __init__(self):
        self.items = copy.deepcopy(FIXTURES)
        self.closed = 0
        self.fail_connect = self.fail_read = self.fail_close = False

    def connect(self):
        if self.fail_connect:
            raise OSError("private transport details")
        return Capabilities("SIMULATOR", "generic-demo", frozenset(x["signal"] for x in FIXTURES))

    def read(self):
        if self.fail_read:
            raise OSError("private transport details")
        return iter(self.items)

    def disconnect(self):
        self.closed += 1
        if self.fail_close:
            raise OSError("private transport details")


class ProviderTests(unittest.TestCase):
    def setUp(self):
        self.fake = Fake()
        self.session = Session(self.fake)

    def test_lifecycle_and_reconnect(self):
        self.assertEqual(self.session.state, State.DISCONNECTED)
        with self.assertRaisesRegex(ProviderError, "NOT_CONNECTED"):
            self.session.poll()
        caps = self.session.connect()
        self.assertEqual(caps.provider, "SIMULATOR")
        with self.assertRaisesRegex(ProviderError, "NOT_DISCONNECTED"):
            self.session.connect()
        batch = self.session.poll()
        self.assertEqual(batch, tuple(FIXTURES))
        self.assertIsNone(batch[4]["value"])
        self.assertEqual(batch[1]["value"], 0)
        self.assertIs(batch[3]["value"], False)
        batch[0]["value"] = 42
        self.assertEqual(self.fake.items[0]["value"], FIXTURES[0]["value"])
        self.session.disconnect()
        self.session.disconnect()
        self.assertEqual(self.fake.closed, 1)
        self.session.connect()
        self.session.disconnect()
        self.assertEqual(self.fake.closed, 2)

    def test_partial_connect_cleanup(self):
        self.fake.fail_connect = True
        with self.assertRaisesRegex(ProviderError, "^CONNECT_FAILED$"):
            self.session.connect()
        self.assertEqual(self.fake.closed, 1)
        self.assertEqual(self.session.state, State.FAILED)
        self.assertIsNone(self.session.capabilities)
        self.session.disconnect()
        self.assertEqual(self.session.state, State.DISCONNECTED)

    def test_read_failure_and_cleanup_retry(self):
        self.session.connect()
        self.fake.fail_read = self.fake.fail_close = True
        with self.assertRaisesRegex(ProviderError, "^READ_FAILED$"):
            self.session.poll()
        self.assertEqual(self.session.state, State.FAILED)
        with self.assertRaisesRegex(ProviderError, "^DISCONNECT_FAILED$"):
            self.session.disconnect()
        self.fake.fail_close = False
        self.session.disconnect()
        self.assertEqual(self.session.state, State.DISCONNECTED)

    def test_invalid_batch_is_atomic(self):
        for mutation in ({"rawFrame": "00"}, {"vehicleProfile": "other"},
                         {"provider": "OBD2"}, {"signal": "vehicle.speed", "unit": "km/h"},
                         {"value": float("nan")}, {"receivedAt": "2026-02-30T12:00:00Z"},
                         {"observedAt": "2026-12-10T12:00:01Z"}):
            with self.subTest(mutation=mutation):
                self.fake.items = [FIXTURES[0], dict(FIXTURES[0], **mutation)]
                self.session.connect()
                with self.assertRaisesRegex(ProviderError, "^READ_FAILED$"):
                    self.session.poll()
                self.assertEqual(self.session.state, State.FAILED)
                self.session.disconnect()

    def test_batch_limit_and_empty(self):
        self.session.connect()
        self.fake.items = []
        self.assertEqual(self.session.poll(), ())
        self.fake.items = [FIXTURES[0]] * MAX_BATCH
        self.assertEqual(len(self.session.poll()), MAX_BATCH)
        self.fake.items.append(FIXTURES[0])
        with self.assertRaisesRegex(ProviderError, "READ_FAILED"):
            self.session.poll()

    def test_capability_constraints(self):
        for provider, profile, signals in (("bad", "generic-demo", frozenset()),
            ("SIMULATOR", "VIN PRIVATE", frozenset()),
            ("SIMULATOR", "generic-demo", frozenset(["raw.frame"]))):
            with self.assertRaises(ValueError):
                Capabilities(provider, profile, signals)

    def test_no_write_surface(self):
        for method in ("write", "send", "command", "raw_frame"):
            self.assertFalse(hasattr(DataProvider, method))
            self.assertFalse(hasattr(Session, method))
