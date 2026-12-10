"""CORE-03: reference Vehicle Data Hub and deterministic source arbitration.

Host-side reference implementation. It consumes semantic Vehicle API v1
observations only; it has no transport, raw-frame, or vehicle-write surface.
"""
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
import copy
import itertools
import json
import math

from jsonschema import Draft202012Validator

_SCHEMA = json.loads((Path(__file__).resolve().parents[3] /
    "contracts/vehicle-api/v1/observation.schema.json").read_text())
_VALIDATOR = Draft202012Validator(_SCHEMA)
_MAX_BATCH = 64
_QUALITIES = {"measured": 0, "calculated": 1, "simulated": 2}
_PROVIDERS = frozenset(_SCHEMA["properties"]["provider"]["enum"])


class DataHubError(ValueError):
    """Stable, non-sensitive Data Hub input error."""


@dataclass(frozen=True)
class Candidate:
    observation: dict
    state: str
    age_ms: int | None


class DataHub:
    """Stores the latest observation per profile, signal, and provider.

    ``priorities`` maps profile -> signal -> ordered provider names. Providers
    omitted from a policy remain eligible after listed providers. Without an
    explicit policy, quality then age determine preference; a tied disagreement
    is reported as a conflict with no selected value.

    Calls are synchronous and single-owner, matching the CORE-02 reference.
    The caller supplies ``now`` when reading to keep freshness deterministic.
    """

    def __init__(self, priorities=None):
        self._observations = {}
        self._priorities = copy.deepcopy({} if priorities is None else priorities)
        self._validate_priorities()

    def _validate_priorities(self):
        if not isinstance(self._priorities, dict):
            raise DataHubError("INVALID_POLICY")
        for profile, signals in self._priorities.items():
            if (not isinstance(profile, str) or not isinstance(signals, dict) or
                    not profile or len(profile) > 128 or
                    any(ch not in "abcdefghijklmnopqrstuvwxyz0123456789-" for ch in profile) or
                    not profile[0].isalnum()):
                raise DataHubError("INVALID_POLICY")
            for signal, providers in signals.items():
                if (signal not in _SCHEMA["properties"]["signal"]["enum"] or
                        not isinstance(providers, (list, tuple)) or
                        any(not isinstance(p, str) or p not in _PROVIDERS
                            for p in providers) or
                        len(set(providers)) != len(providers)):
                    raise DataHubError("INVALID_POLICY")

    @staticmethod
    def _parse_utc(value):
        # Contract timestamps are UTC Z with at most microsecond precision.
        return datetime.fromisoformat(value[:-1] + "+00:00").astimezone(timezone.utc)

    def ingest(self, observations):
        """Validate and atomically store a bounded batch of observations."""
        try:
            batch = list(itertools.islice(observations, _MAX_BATCH + 1))
            if len(batch) > _MAX_BATCH:
                raise ValueError("batch too large")
            prepared = []
            for observation in batch:
                _VALIDATOR.validate(observation)
                item = copy.deepcopy(observation)
                if isinstance(item["value"], float) and not math.isfinite(item["value"]):
                    raise ValueError("nonfinite value")
                received = self._parse_utc(item["receivedAt"])
                observed = item.get("observedAt")
                if observed is not None and self._parse_utc(observed) > received:
                    raise ValueError("observation after receipt")
                prepared.append((item["vehicleProfile"], item["signal"],
                                 item["provider"], item))
        except Exception:
            raise DataHubError("INVALID_BATCH") from None

        for profile, signal, provider, item in prepared:
            key = (profile, signal, provider)
            previous = self._observations.get(key)
            if (previous is None or
                    self._parse_utc(item["receivedAt"]) >=
                    self._parse_utc(previous["receivedAt"])):
                self._observations[key] = item
        return len(prepared)

    def candidates(self, profile, signal, now):
        """Return independently retained source observations and freshness."""
        now = self._normalize_now(now)
        found = [value for (p, s, _), value in self._observations.items()
                 if p == profile and s == signal]
        return tuple(self._classify(copy.deepcopy(item), now) for item in
                     sorted(found, key=lambda x: x["provider"]))

    def resolve(self, profile, signal, now):
        """Resolve one signal without averaging or hiding source conflicts."""
        candidates = self.candidates(profile, signal, now)
        eligible = [c for c in candidates if c.state == "current"]
        if not eligible:
            return {"state": self._empty_state(candidates), "value": None,
                    "selected": None, "conflict": False,
                    "candidates": tuple(self._candidate_dict(c) for c in candidates)}

        profile_policy = self._priorities.get(profile, {})
        has_policy = signal in profile_policy
        provider_order = profile_policy.get(signal, [])
        order = {provider: i for i, provider in enumerate(provider_order)}
        if has_policy:
            best_policy_rank = min(order.get(c.observation["provider"], len(order))
                                   for c in eligible)
            ranked = [c for c in eligible
                      if order.get(c.observation["provider"], len(order)) == best_policy_rank]
            # Within a source-priority tier, prefer measured over calculated over simulated.
            best_quality = min(_QUALITIES[c.observation["quality"]] for c in ranked)
            ranked = [c for c in ranked
                      if _QUALITIES[c.observation["quality"]] == best_quality]
        else:
            best_quality = min(_QUALITIES[c.observation["quality"]] for c in eligible)
            ranked = [c for c in eligible
                      if _QUALITIES[c.observation["quality"]] == best_quality]
            best_age = min(c.age_ms for c in ranked)
            ranked = [c for c in ranked if c.age_ms == best_age]

        conflict = self._disagrees(eligible)
        if self._disagrees(ranked):
            return {"state": "conflict", "value": None, "selected": None,
                    "conflict": True,
                    "candidates": tuple(self._candidate_dict(c) for c in candidates)}
        winner = min(ranked, key=lambda c: c.observation["provider"])
        return {"state": "current", "value": winner.observation["value"],
                "selected": self._candidate_dict(winner), "conflict": conflict,
                "candidates": tuple(self._candidate_dict(c) for c in candidates)}

    def snapshot(self, profile, now):
        """Resolve all known signals for a profile at one instant."""
        signals = sorted({s for p, s, _ in self._observations if p == profile})
        return {signal: self.resolve(profile, signal, now) for signal in signals}

    @staticmethod
    def _normalize_now(now):
        if (not isinstance(now, datetime) or now.tzinfo is None or
                now.utcoffset() is None):
            raise DataHubError("INVALID_CLOCK")
        return now.astimezone(timezone.utc)

    def _classify(self, observation, now):
        received = self._parse_utc(observation["receivedAt"])
        observed_text = observation.get("observedAt")
        observed = self._parse_utc(observed_text) if observed_text else None
        if received > now or (observed is not None and observed > received):
            return Candidate(observation, "unknown", None)
        age = now - (observed or received)
        age_us = ((age.days * 86400 + age.seconds) * 1_000_000 +
                  age.microseconds)
        age_ms = max(0, age_us // 1000)
        if observation["quality"] == "stale":
            return Candidate(observation, "stale", age_ms)
        if not observation["valid"] or observation["quality"] in (
                "invalid", "unavailable"):
            return Candidate(observation, "unavailable", age_ms)
        if age_us >= observation["ttlMs"] * 1000:
            return Candidate(observation, "stale", age_ms)
        return Candidate(observation, "current", age_ms)

    @staticmethod
    def _empty_state(candidates):
        states = {c.state for c in candidates}
        if "unknown" in states:
            return "unknown"
        if "stale" in states:
            return "stale"
        if "unavailable" in states:
            return "unavailable"
        return "unavailable"

    @staticmethod
    def _typed_value(observation):
        value = observation["value"]
        if isinstance(value, bool):
            return "boolean", value
        if isinstance(value, (int, float)):
            return "number", value
        return type(value).__name__, value

    @classmethod
    def _disagrees(cls, candidates):
        return len({cls._typed_value(c.observation) for c in candidates}) > 1

    @staticmethod
    def _candidate_dict(candidate):
        return {"observation": copy.deepcopy(candidate.observation),
                "state": candidate.state, "ageMs": candidate.age_ms}
