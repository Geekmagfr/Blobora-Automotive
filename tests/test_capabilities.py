import sys
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "apps/core/capabilities"))

from manager import (  # noqa: E402
    Availability,
    CapabilityConfigurationError,
    CapabilityManager,
    CapabilityRequirements,
    Compatibility,
)


class CapabilityManagerTests(unittest.TestCase):
    def setUp(self):
        self.manager = CapabilityManager()

    def test_all_observed_requirements_are_compatible(self):
        requirements = CapabilityRequirements(
            required=["software.android_api_26", "hardware.bluetooth_le"],
            optional=["hardware.usb_host"],
        )
        result = self.manager.evaluate(requirements, observed={
            "software.android_api_26": True,
            "hardware.bluetooth_le": True,
            "hardware.usb_host": True,
        })
        self.assertEqual(result.compatibility, Compatibility.COMPATIBLE)
        self.assertTrue(all(x.availability is Availability.AVAILABLE for x in result.decisions))

    def test_required_absent_or_unknown_is_incompatible(self):
        requirements = CapabilityRequirements(required=["hardware.can_adapter"])
        absent = self.manager.evaluate(requirements, observed={"hardware.can_adapter": False})
        unknown = self.manager.evaluate(requirements, observed={})
        self.assertEqual(absent.compatibility, Compatibility.INCOMPATIBLE)
        self.assertEqual(absent.decisions[0].reason, "REQUIRED_OBSERVED_UNAVAILABLE")
        self.assertEqual(unknown.compatibility, Compatibility.INCOMPATIBLE)
        self.assertEqual(unknown.decisions[0].reason, "REQUIRED_UNKNOWN")

    def test_declaration_alone_never_satisfies_a_required_prerequisite(self):
        requirements = CapabilityRequirements(required=["software.android_api_28"])
        result = self.manager.evaluate(
            requirements, observed={}, declared=["software.android_api_28"]
        )
        self.assertEqual(result.compatibility, Compatibility.INCOMPATIBLE)
        self.assertEqual(result.decisions[0].availability, Availability.UNKNOWN)
        self.assertEqual(result.decisions[0].reason, "REQUIRED_DECLARED_ONLY")

    def test_optional_absent_or_unknown_is_degraded(self):
        requirements = CapabilityRequirements(optional=["hardware.bluetooth_le"])
        absent = self.manager.evaluate(requirements, observed={"hardware.bluetooth_le": False})
        unknown = self.manager.evaluate(requirements, observed={})
        self.assertEqual(absent.compatibility, Compatibility.DEGRADED)
        self.assertEqual(unknown.compatibility, Compatibility.DEGRADED)

    def test_required_failure_takes_precedence_over_optional_gap(self):
        requirements = CapabilityRequirements(
            required=["software.android_api_26"], optional=["hardware.bluetooth_le"]
        )
        result = self.manager.evaluate(requirements, observed={"hardware.bluetooth_le": False})
        self.assertEqual(result.compatibility, Compatibility.INCOMPATIBLE)

    def test_reasons_and_order_are_deterministic(self):
        requirements = CapabilityRequirements(
            required=["software.android_api_28", "hardware.usb_host"],
            optional=["hardware.bluetooth_le"],
        )
        first = self.manager.evaluate(requirements, observed={})
        second = self.manager.evaluate(requirements, observed={})
        self.assertEqual(first, second)
        self.assertEqual([x.capability for x in first.decisions], [
            "hardware.usb_host", "software.android_api_28", "hardware.bluetooth_le"
        ])

    def test_invalid_or_overlapping_prerequisites_are_rejected(self):
        with self.assertRaisesRegex(CapabilityConfigurationError, "^INVALID_REQUIREMENTS$"):
            CapabilityRequirements(required=["raw.can.frame"])
        with self.assertRaisesRegex(CapabilityConfigurationError, "^INVALID_REQUIREMENTS$"):
            CapabilityRequirements(required=["hardware.bluetooth_le"], optional=["hardware.bluetooth_le"])
        with self.assertRaisesRegex(CapabilityConfigurationError, "^INVALID_REQUIREMENTS$"):
            CapabilityRequirements(required=["hardware.bluetooth_le", "hardware.bluetooth_le"])

    def test_invalid_evidence_is_rejected(self):
        requirements = CapabilityRequirements(required=["software.android_api_26"])
        for observed in ({"software.android_api_26": 1}, {"unknown.claim": True}, None):
            with self.subTest(observed=observed):
                with self.assertRaisesRegex(CapabilityConfigurationError, "^INVALID_EVIDENCE$"):
                    self.manager.evaluate(requirements, observed=observed)
        with self.assertRaisesRegex(CapabilityConfigurationError, "^INVALID_EVIDENCE$"):
            self.manager.evaluate(requirements, observed={}, declared=["claimed.device"])


if __name__ == "__main__":
    unittest.main()
