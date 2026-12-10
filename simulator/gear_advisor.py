"""Pure, reusable advisory logic. Synthetic defaults, not qualified for road use."""
from dataclasses import dataclass
from math import isfinite

@dataclass(frozen=True)
class AdvicePolicy:
    up_rpm: int = 2500
    down_rpm: int = 1500
    projected_min: int = 1750
    projected_max: int = 3000
    high_load: int = 65
    hysteresis: int = 100
    stable_ms: int = 1000

class GearAdvisor:
    def __init__(self, policy=AdvicePolicy()):
        self.policy = policy
        self.gear = None
        self.pending = None
        self.duration = 0
        self.active = None

    def clear(self):
        self.pending = self.active = None
        self.duration = 0

    def update(self, *, speed, rpm, gear, engagement, throttle, brake, running,
               status, ratios, elapsed_ms, valid=True):
        p = self.policy
        changed = gear != self.gear
        self.gear = gear
        if (changed or not valid or running is not True or status != "coupled"
                or engagement != 100 or brake != 0 or type(gear) is not int
                or not 1 <= gear <= len(ratios)
                or any(type(v) not in (int,float) or not isfinite(v)
                       for v in (speed,rpm,throttle,elapsed_ms))
                or speed <= 0 or rpm <= 0 or not 0 <= throttle <= 100
                or not 0 < elapsed_ms <= 1000
                or abs(speed * 1000 / ratios[gear-1] - rpm) > 100):
            self.clear()
            return self.result()
        target = None
        up = p.up_rpm - (p.hysteresis if self.active == gear+1 else 0)
        down = p.down_rpm + (p.hysteresis if self.active == gear-1 else 0)
        if gear < len(ratios) and throttle < p.high_load and rpm >= up:
            target = gear+1
        elif gear > 1 and throttle > 0 and rpm <= down:
            target = gear-1
        if target is not None:
            projected = speed * 1000 / ratios[target-1]
            if not p.projected_min <= projected <= p.projected_max:
                target = None
        if target is None:
            self.clear()
        elif target != self.pending:
            self.active = None
            self.pending, self.duration = target, elapsed_ms
        else:
            self.duration += elapsed_ms
        if self.pending is not None and self.duration >= p.stable_ms:
            self.active = self.pending
        return self.result()

    def result(self):
        return {"target": self.active,
                "direction": ("up" if self.active > self.gear else "down") if self.active is not None else None,
                "origin": "SIMULATED"}
