"""Host-side Capability Manager reference; performs no hardware probing."""

from dataclasses import dataclass
from enum import Enum
import re
from collections.abc import Iterable, Mapping


_CAPABILITY_ID = re.compile(r"^(hardware|software)\.[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*$")


class CapabilityConfigurationError(ValueError):
    """Invalid prerequisite or evidence data, reported without payload details."""


class Availability(str, Enum):
    AVAILABLE = "available"
    UNAVAILABLE = "unavailable"
    UNKNOWN = "unknown"


class Compatibility(str, Enum):
    COMPATIBLE = "compatible"
    DEGRADED = "compatible_degraded"
    INCOMPATIBLE = "incompatible"


def _normalize_ids(values, code):
    if isinstance(values, (str, bytes)) or not isinstance(values, Iterable):
        raise CapabilityConfigurationError(code)
    result = []
    seen = set()
    try:
        for value in values:
            if not isinstance(value, str) or not _CAPABILITY_ID.fullmatch(value) or value in seen:
                raise CapabilityConfigurationError(code)
            seen.add(value)
            result.append(value)
    except TypeError:
        raise CapabilityConfigurationError(code) from None
    return frozenset(result)


@dataclass(frozen=True, init=False)
class CapabilityRequirements:
    """Hardware and software prerequisites declared by an extension."""

    required: frozenset[str]
    optional: frozenset[str]

    def __init__(self, *, required=(), optional=()):
        required_ids = _normalize_ids(required, "INVALID_REQUIREMENTS")
        optional_ids = _normalize_ids(optional, "INVALID_REQUIREMENTS")
        if required_ids & optional_ids:
            raise CapabilityConfigurationError("INVALID_REQUIREMENTS")
        object.__setattr__(self, "required", required_ids)
        object.__setattr__(self, "optional", optional_ids)


@dataclass(frozen=True)
class RequirementDecision:
    capability: str
    required: bool
    availability: Availability
    reason: str


@dataclass(frozen=True)
class CapabilityEvaluation:
    compatibility: Compatibility
    decisions: tuple[RequirementDecision, ...]


class CapabilityManager:
    """Evaluate prerequisites against caller-supplied, explicitly observed facts.

    `observed` contains probe outcomes: True means present and False means
    confirmed absent. Missing keys mean unknown. `declared` captures
    unverified claims (for example firmware declarations) and never satisfies
    a requirement on its own.
    """

    def evaluate(self, requirements, *, observed, declared=()):
        if not isinstance(requirements, CapabilityRequirements) or not isinstance(observed, Mapping):
            raise CapabilityConfigurationError("INVALID_EVIDENCE")
        declared_ids = _normalize_ids(declared, "INVALID_EVIDENCE")
        observed_values = {}
        try:
            for capability, available in observed.items():
                if not isinstance(capability, str) or not _CAPABILITY_ID.fullmatch(capability):
                    raise CapabilityConfigurationError("INVALID_EVIDENCE")
                if type(available) is not bool:
                    raise CapabilityConfigurationError("INVALID_EVIDENCE")
                observed_values[capability] = available
        except (AttributeError, TypeError):
            raise CapabilityConfigurationError("INVALID_EVIDENCE") from None

        decisions = []
        required_blocked = False
        optional_gap = False
        for required, capability_ids in ((True, requirements.required), (False, requirements.optional)):
            for capability in sorted(capability_ids):
                if capability in observed_values:
                    available = observed_values[capability]
                    state = Availability.AVAILABLE if available else Availability.UNAVAILABLE
                else:
                    state = Availability.UNKNOWN

                declared_only = capability in declared_ids and capability not in observed_values
                if required:
                    if state is Availability.AVAILABLE:
                        reason = "REQUIRED_OBSERVED_AVAILABLE"
                    elif state is Availability.UNAVAILABLE:
                        reason = "REQUIRED_OBSERVED_UNAVAILABLE"
                        required_blocked = True
                    else:
                        reason = "REQUIRED_DECLARED_ONLY" if declared_only else "REQUIRED_UNKNOWN"
                        required_blocked = True
                elif state is Availability.AVAILABLE:
                    reason = "OPTIONAL_OBSERVED_AVAILABLE"
                elif state is Availability.UNAVAILABLE:
                    reason = "OPTIONAL_OBSERVED_UNAVAILABLE"
                    optional_gap = True
                else:
                    reason = "OPTIONAL_DECLARED_ONLY" if declared_only else "OPTIONAL_UNKNOWN"
                    optional_gap = True
                decisions.append(RequirementDecision(capability, required, state, reason))

        if required_blocked:
            result = Compatibility.INCOMPATIBLE
        elif optional_gap:
            result = Compatibility.DEGRADED
        else:
            result = Compatibility.COMPATIBLE
        return CapabilityEvaluation(result, tuple(decisions))
