import unittest
from simulator.powertrain import Powertrain, PROFILES

def step(model, gear, engagement, throttle=0, brake=0, ms=1000):
    model.step(dict(gear=gear, engagement=engagement, throttle=throttle, brake=brake, ms=ms))

class PowertrainTests(unittest.TestCase):
    def setUp(self):
        self.model = Powertrain(PROFILES["307-20-hdi-reference"])

    def test_ratio_all_gears(self):
        for gear, ratio in enumerate(self.model.profile.ratios, 1):
            self.model.speed = ratio * 2 + .1
            step(self.model, gear, 100, ms=100)
            self.assertAlmostEqual(self.model.rpm, 2000)
            self.assertEqual(self.model.status, "coupled")

    def test_launch_shift_and_brake(self):
        m = self.model
        for _ in range(4):
            step(m, 1, 50, 100)
        self.assertGreater(m.speed, 10)
        step(m, 1, 100, 50)
        self.assertEqual(m.status, "coupled")
        before = m.speed
        step(m, 2, 0)
        self.assertLess(m.speed, before)
        self.assertEqual(m.rpm, m.profile.idle)
        step(m, 2, 100, 50)
        self.assertAlmostEqual(m.rpm, m.speed * 1000 / m.profile.ratios[1])
        before = m.speed
        step(m, 2, 0, brake=100)
        self.assertLess(m.speed, before)

    def test_neutral_open_stall_restart(self):
        m = self.model
        step(m, 0, 100, 100)
        self.assertEqual(m.speed, 0)
        self.assertEqual(m.rpm, m.profile.free_max)
        step(m, 1, 0, 100)
        self.assertEqual(m.speed, 0)
        step(m, 1, 100)
        self.assertFalse(m.running)
        self.assertEqual(m.rpm, 0)
        with self.assertRaises(ValueError):
            m.restart()
        step(m, 0, 0)
        m.restart()
        self.assertTrue(m.running)

    def test_out_of_range_and_validation(self):
        m = self.model
        m.speed = 100
        step(m, 1, 100, ms=100)
        self.assertIsNone(m.rpm)
        self.assertEqual(m.status, "out_of_range")
        before = m.snapshot()
        for data in ({"gear": 6}, dict(gear=1, engagement=100, throttle=True, brake=0, ms=100)):
            with self.assertRaises(ValueError):
                m.step(data)
            self.assertEqual(m.snapshot(), before)

    def test_fixed_steps_reproducible(self):
        a,b = self.model, Powertrain(self.model.profile)
        step(a,1,50,100)
        for _ in range(10):
            step(b,1,50,100,ms=100)
        self.assertEqual(a.snapshot(), b.snapshot())
        self.assertEqual((a.speed,a.rpm), (b.speed,b.rpm))
