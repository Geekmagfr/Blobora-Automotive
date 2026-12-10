"""Deterministic, deliberately simplified synthetic longitudinal model."""
from dataclasses import dataclass, asdict, field
from simulator.gear_advisor import GearAdvisor, AdvicePolicy

@dataclass(frozen=True)
class MechanicalProfile:
    id: str
    label: str
    ratios: tuple
    provenance: str
    idle: int = 850
    stall: int = 550
    free_max: int = 4500
    gauge_max: int = 6000
    acceleration: float = 10.0  # km/h/s, synthetic
    braking: float = 25.0
    drag: float = 1.0
    advice: AdvicePolicy = field(default_factory=AdvicePolicy)

PROFILES = {
    p.id: p for p in (
        MechanicalProfile("generic-diesel", "Diesel générique (synthétique)",
                          (10, 18, 28, 38, 48), "Paramètres fictifs de banc"),
        MechanicalProfile("307-20-hdi-reference", "307 SW 2.0 HDi 110 (référence documentaire)",
                          (9.1, 16.8, 27.3, 38.1, 47.5),
                          "Développements km77 ; autres paramètres synthétiques, pas le 1.6 HDi d'Eric"),
    )
}

def catalog():
    return [dict(asdict(p), origin="SIMULATED") for p in PROFILES.values()]

@dataclass
class Powertrain:
    profile: MechanicalProfile
    speed: float = 0.0
    rpm: float | None = 850.0
    running: bool = True
    gear: int = 0
    engagement: int = 0
    throttle: int = 0
    brake: int = 0
    status: str = "neutral"
    elapsed_ms: int = 0
    advisor: GearAdvisor = field(init=False, repr=False)

    def __post_init__(self):
        self.advisor = GearAdvisor(self.profile.advice)

    def snapshot(self):
        return dict(profile=self.profile.id, gear=self.gear, engagement=self.engagement,
                    throttle=self.throttle, brake=self.brake, running=self.running,
                    status=self.status, elapsedMs=self.elapsed_ms, origin="SIMULATED",
                    advice=self.advisor.result())

    def step(self, data):
        # Validate all inputs before changing state.
        if not isinstance(data, dict) or set(data) != {"gear", "engagement", "throttle", "brake", "ms"}:
            raise ValueError("Commande de simulation invalide")
        for key, low, high in (("gear", 0, 5), ("engagement", 0, 100),
                               ("throttle", 0, 100), ("brake", 0, 100), ("ms", 100, 1000)):
            if type(data[key]) is not int or not low <= data[key] <= high:
                raise ValueError("Paramètre hors limites")
        if data["ms"] % 100:
            raise ValueError("Pas de 100 ms requis")
        self.gear, self.engagement, self.throttle, self.brake = (
            data[k] for k in ("gear", "engagement", "throttle", "brake"))
        for _ in range(data["ms"] // 100):
            self._tick()
            self.advisor.update(speed=self.speed, rpm=self.rpm, gear=self.gear,
                                engagement=self.engagement, throttle=self.throttle,
                                brake=self.brake, running=self.running, status=self.status,
                                ratios=self.profile.ratios, elapsed_ms=100)
        self.elapsed_ms += data["ms"]

    def _tick(self):
        p = self.profile
        coupling = self.engagement / 100 if self.gear else 0
        ratio = p.ratios[self.gear - 1] if self.gear else None
        # A clutch partly engaged allows a synthetic launch; no torque curve claimed.
        drive = p.acceleration * self.throttle / 100 * coupling if self.running else 0
        if self.running and ratio and self.speed * 1000 / ratio >= p.free_max:
            drive = 0
        decel = p.drag + p.braking * self.brake / 100
        self.speed = min(220.0, max(0.0, self.speed + (drive - decel) * .1))
        if not self.running:
            self.rpm = 0
            self.status = "stalled"
            return
        free = p.idle + (p.free_max - p.idle) * self.throttle / 100
        if not coupling:
            self.rpm = free
            self.status = "neutral" if not self.gear else "clutch_open"
            return
        locked = self.speed * 1000 / ratio
        if coupling == 1 and locked < p.stall:
            self.running, self.rpm, self.status = False, 0, "stalled"
            return
        target = locked * coupling + free * (1 - coupling)
        if target > p.gauge_max:
            self.rpm, self.status = None, "out_of_range"
        else:
            self.rpm = target
            self.status = "coupled" if coupling == 1 else "slipping"

    def restart(self):
        if self.gear and self.engagement:
            raise ValueError("Sélectionner le point mort ou ouvrir l'embrayage")
        self.advisor.clear()
        self.running, self.rpm = True, self.profile.idle
        self.status = "neutral" if not self.gear else "clutch_open"
