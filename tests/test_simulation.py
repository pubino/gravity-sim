import json
import math
import subprocess
import tempfile
import unittest
from pathlib import Path

from web.simulation import create

ROOT = Path(__file__).resolve().parents[1]
CASES = [
    [10, 0, 0, 0, -0.3, 1, 1, 0, 0, 3],
    [2, -0.6, 0.4, 0.8, -1.1, 4, 1.3, 0.2, -0.4, 0.6],
    [3, 0, 0, 0, 0, 0, 1, 0, 0, 1],
]


class GravityTest(unittest.TestCase):
    def test_matches_java_states_and_radii(self) -> None:
        with tempfile.TemporaryDirectory() as classes:
            subprocess.run(
                [
                    "javac",
                    "--release",
                    "25",
                    "-d",
                    classes,
                    *sorted((ROOT / "myutil").glob("*.java")),
                    ROOT / "gravity/Gravity.java",
                    ROOT / "tests/GravityReference.java",
                ],
                check=True,
                timeout=30,
            )
            output = subprocess.check_output(
                [
                    "java",
                    "-Djava.awt.headless=true",
                    "-cp",
                    classes,
                    "gravity.GravityReference",
                ],
                timeout=30,
                text=True,
            )
        models = [create(json.dumps(case)) for case in CASES]
        lines = output.splitlines()
        self.assertEqual(len(lines), 30)
        for line in lines:
            case, step, index, *expected = line.split(",")
            model = models[int(case)]
            with self.subTest(case=case, step=step, body=index):
                while model.steps < int(step):
                    model.advance(min(int(step) - model.steps, 32))
                body = model.bodies[int(index)]
                actual = (body.x, body.y, body.vx, body.vy, body.radius)
                for value, reference in zip(actual, expected, strict=True):
                    self.assertTrue(
                        math.isclose(
                            value, float(reference), rel_tol=2e-12, abs_tol=2e-12
                        ),
                        f"got {value} from Python, expected {reference} from Java",
                    )

    def test_rejects_invalid_parameters_and_handles_collision(self) -> None:
        for invalid in ("[]", "[10,0,0,0,0,-1,1,0,0,0]", '{"x": 1}', "[NaN]"):
            with self.subTest(invalid=invalid), self.assertRaises(ValueError):
                create(invalid)
        with self.assertRaises(ValueError):
            create("[10,0,0,0,0,1,0,0,0,0]")
        model = create("[1,0,0,0,0,1,0.03,0,-1,0]")
        initial = model.frame()
        with self.assertRaisesRegex(ValueError, "same position"):
            model.advance(1)
        self.assertEqual(model.frame(), initial)
