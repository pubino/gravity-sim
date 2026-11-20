"""The drift-kick update from the original GravityCanvas."""

import json
from dataclasses import dataclass
from math import isfinite, pow, sqrt
from typing import cast

DT = 0.03
G = 1.0


@dataclass(frozen=True, slots=True)
class Body:
    mass: float
    x: float
    y: float
    vx: float
    vy: float

    @property
    def radius(self) -> float:
        return pow(self.mass, 1 / 3) / 20


class Simulation:
    def __init__(self, earth: Body, moon: Body) -> None:
        if (earth.x, earth.y, earth.vx, earth.vy) == (moon.x, moon.y, moon.vx, moon.vy):
            raise ValueError("Choose different starting positions or velocities.")
        self.bodies = (earth, moon)
        self.steps = 0

    def advance(self, steps: int) -> None:
        if type(steps) is not int or not 1 <= steps <= 32:
            raise ValueError("Use 1 to 32 steps per update.")

        for _ in range(steps):
            earth, moon = self.bodies
            x0, y0 = earth.x + earth.vx * DT, earth.y + earth.vy * DT
            x1, y1 = moon.x + moon.vx * DT, moon.y + moon.vy * DT
            dx, dy = x1 - x0, y1 - y0
            distance = sqrt(dx * dx + dy * dy)
            distance_cubed = distance * distance * distance
            if distance_cubed == 0:
                raise ValueError("The bodies reached the same position.")
            if not isfinite(distance_cubed):
                raise ValueError("The orbit exceeded the numerical range.")

            vx0 = earth.vx + (G * moon.mass * dx / distance_cubed) * DT
            vy0 = earth.vy + (G * moon.mass * dy / distance_cubed) * DT
            vx1 = moon.vx - (G * earth.mass * dx / distance_cubed) * DT
            vy1 = moon.vy - (G * earth.mass * dy / distance_cubed) * DT
            if not all(map(isfinite, (vx0, vy0, vx1, vy1))):
                raise ValueError("The orbit exceeded the numerical range.")
            self.bodies = (
                Body(earth.mass, x0, y0, vx0, vy0),
                Body(moon.mass, x1, y1, vx1, vy1),
            )
            self.steps += 1

    def frame(self) -> tuple[int, float, float, float, float, float, float, float]:
        earth, moon = self.bodies
        return (
            self.steps,
            self.steps * DT,
            earth.x,
            earth.y,
            earth.radius,
            moon.x,
            moon.y,
            moon.radius,
        )


def create(parameters: str) -> Simulation:
    values = json.loads(parameters, parse_int=float)
    if (
        not isinstance(values, list)
        or len(values) != 10
        or not all(type(v) is float and isfinite(v) for v in values)
    ):
        raise ValueError("Enter a finite mass, position, and velocity for each body.")
    numbers = cast(list[float], values)
    if numbers[0] < 0 or numbers[5] < 0:
        raise ValueError("Masses must be zero or positive.")
    return Simulation(Body(*numbers[:5]), Body(*numbers[5:]))
