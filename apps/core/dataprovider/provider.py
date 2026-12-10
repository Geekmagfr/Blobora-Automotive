"""CORE-02: synchronous reference lifecycle for semantic read-only providers.

Host-side reference, not an Android runtime. A transport owns its resources;
the session validates a complete bounded batch before returning it to a caller.
"""
from abc import ABC, abstractmethod
from dataclasses import dataclass
from datetime import datetime
from enum import Enum
from pathlib import Path
import copy
import itertools
import json
import math
import re

from jsonschema import Draft202012Validator

_SCHEMA = json.loads((Path(__file__).resolve().parents[3] /
    "contracts/vehicle-api/v1/observation.schema.json").read_text())
_VALIDATOR = Draft202012Validator(_SCHEMA)
_SIGNALS = frozenset(_SCHEMA["properties"]["signal"]["enum"])
_PROVIDERS = frozenset(_SCHEMA["properties"]["provider"]["enum"])
MAX_BATCH = 64


class State(Enum):
    DISCONNECTED = "disconnected"
    CONNECTED = "connected"
    FAILED = "failed"


class ProviderError(RuntimeError):
    """Stable, non-sensitive failure code; no raw transport payload."""


@dataclass(frozen=True)
class Capabilities:
    provider: str
    vehicle_profile: str
    signals: frozenset[str]

    def __post_init__(self):
        if self.provider not in _PROVIDERS:
            raise ValueError("unknown provider")
        if not re.fullmatch(r"[a-z0-9][a-z0-9-]{0,127}", self.vehicle_profile):
            raise ValueError("invalid profile")
        if not isinstance(self.signals, frozenset) or not self.signals <= _SIGNALS:
            raise ValueError("invalid signals")


class DataProvider(ABC):
    """Adapter contract; no write, raw frame or vehicle command surface."""

    @abstractmethod
    def connect(self) -> Capabilities:
        """Acquire resources and return discovered/declared semantic capabilities."""

    @abstractmethod
    def read(self):
        """Return iterable of semantic observation dictionaries, at most MAX_BATCH."""

    @abstractmethod
    def disconnect(self):
        """Release resources, including after partial connect; must be idempotent."""


class Session:
    """Single-owner synchronous session; not thread-safe; no retries or background I/O."""

    def __init__(self, adapter: DataProvider):
        self._adapter = adapter
        self.state = State.DISCONNECTED
        self.capabilities = None

    def connect(self):
        if self.state is not State.DISCONNECTED:
            raise ProviderError("NOT_DISCONNECTED")
        try:
            caps = self._adapter.connect()
            if not isinstance(caps, Capabilities):
                raise ValueError("invalid capabilities")
            self.capabilities = caps
            self.state = State.CONNECTED
            return caps
        except Exception:
            self._fail()
            raise ProviderError("CONNECT_FAILED") from None

    def _fail(self):
        self.state = State.FAILED
        self.capabilities = None
        try:
            self._adapter.disconnect()
        except Exception:
            # Remain FAILED; explicit disconnect retries cleanup.
            pass

    def poll(self):
        if self.state is not State.CONNECTED:
            raise ProviderError("NOT_CONNECTED")
        try:
            items = list(itertools.islice(self._adapter.read(), MAX_BATCH + 1))
            if len(items) > MAX_BATCH:
                raise ValueError("batch too large")
            batch = []
            for item in items:
                _VALIDATOR.validate(item)
                if isinstance(item["value"], float) and not math.isfinite(item["value"]):
                    raise ValueError("nonfinite")
                received = datetime.fromisoformat(item["receivedAt"][:-1] + "+00:00")
                observed = item.get("observedAt")
                if observed is not None and datetime.fromisoformat(observed[:-1] + "+00:00") > received:
                    raise ValueError("inverted clocks")
                if (item["provider"] != self.capabilities.provider or
                        item["vehicleProfile"] != self.capabilities.vehicle_profile or
                        item["signal"] not in self.capabilities.signals):
                    raise ValueError("capability mismatch")
                batch.append(copy.deepcopy(item))
            return tuple(batch)
        except Exception:
            self._fail()
            raise ProviderError("READ_FAILED") from None

    def disconnect(self):
        if self.state is State.DISCONNECTED:
            return
        self.capabilities = None
        try:
            self._adapter.disconnect()
        except Exception:
            self.state = State.FAILED
            raise ProviderError("DISCONNECT_FAILED") from None
        self.state = State.DISCONNECTED
