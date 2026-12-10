import json
import unittest
from pathlib import Path
from simulator.gear_advisor import GearAdvisor, AdvicePolicy
from simulator.powertrain import Powertrain, PROFILES
from simulator.drive_scenarios import validate

class AdviceTests(unittest.TestCase):
    def sample(self, a, gear=3, rpm=2800, **extra):
        ratios = (10,18,28,38,48)
        data = dict(speed=(rpm or 0)*ratios[gear-1]/1000, rpm=rpm, gear=gear,
                    engagement=100, throttle=40, brake=0, running=True,
                    status="coupled", ratios=ratios, elapsed_ms=100)
        return a.update(**{**data, **extra})

    def test_up_down_and_hysteresis(self):
        a = GearAdvisor()
        for _ in range(10):
            self.assertIsNone(self.sample(a)["target"])
        self.assertEqual(self.sample(a)["target"],4)
        self.assertEqual(self.sample(a,rpm=2450)["target"],4)
        self.assertIsNone(self.sample(a,rpm=2300)["target"])
        for _ in range(11):
            result=self.sample(a,gear=5,rpm=1450)
        self.assertEqual(result["target"],4)
        self.assertEqual(result["direction"],"down")

    def test_suppression_and_projection(self):
        for extra in (dict(engagement=50),dict(brake=1),dict(throttle=100),
                      dict(valid=False),dict(rpm=None),dict(running=False),
                      dict(status="out_of_range"),dict(speed=1),dict(throttle=None)):
            a=GearAdvisor()
            for _ in range(11):
                self.sample(a)
            self.assertIsNone(self.sample(a,**extra)["target"])
        a=GearAdvisor(AdvicePolicy(stable_ms=100))
        for _ in range(5):
            self.assertIsNone(self.sample(a,gear=1,rpm=2500)["target"])

    def test_demo_both_directions_and_deterministic(self):
        data=validate(json.loads((Path(__file__).parents[1]/"simulator/examples/drive-demo.json").read_text()))
        results=[]
        for _ in range(2):
            model=Powertrain(PROFILES[data["profile"]])
            trace=[]
            for step in data["steps"]:
                model.step(step)
                trace.append((model.snapshot(),model.speed,model.rpm))
            results.append(trace)
        self.assertEqual(*results)
        directions={s[0]["advice"]["direction"] for s in results[0]}
        self.assertTrue({"up","down",None} <= directions)
        self.assertEqual(results[0][-1][1],0)
