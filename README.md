# Gravity Simulator

[Run in your browser](https://pubino.github.io/gravity-sim/).

Select **Start** to run, **Step** to advance once, or **Reset** to use the current inputs from the beginning.
Python runs locally in a Pyodide Web Worker.

The browser model preserves the Java drift-kick update with `G = 1` and a step of 0.03 in simulator units. The position advances before the force is evaluated.

Part of [Prof. Robert Vanderbei's Java Applications](https://pubino.github.io/vanderbei-apps#gravity-sim).

An interactive Java application for simulating two-body gravitational dynamics. Originally developed by Professor Robert Vanderbei, Princeton University (1997).

## Overview

This educational tool allows users to:
- Simulate gravitational interactions between two bodies (Earth and Moon)
- Adjust masses, positions, and velocities of both bodies
- Visualize orbital motion in real-time
- Experiment with different initial conditions to explore orbital mechanics

## Features

- **Configurable Parameters**: Set mass, position (X, Y), and velocity (VX, VY) for both bodies
- **Real-time Simulation**: Watch bodies orbit under gravitational attraction
- **Start/Stop Control**: Run and pause the simulation at any time
- **Visual Scaling**: Body sizes scale with the cube root of mass

## Requirements

- Java 14+ (for running the JAR)
- Java 14+ with `jpackage` (for building macOS app bundle)

## Building

```bash
# Build the JAR file
make jar

# Build macOS .app bundle (unsigned)
make app
```

## Running

```bash
# Run the JAR
make run

# Or run directly
java -jar dist/GravitySim.jar
```

## Usage

### Setting Up a Simulation

1. Enter parameters for Earth (the larger body):
   - **Mass**: Gravitational mass (default: 10)
   - **X-Pos/Y-Pos**: Initial position coordinates
   - **X-Vel/Y-Vel**: Initial velocity components

2. Enter parameters for Moon (the smaller body):
   - **Mass**: Gravitational mass (default: 1)
   - **X-Pos/Y-Pos**: Initial position coordinates
   - **X-Vel/Y-Vel**: Initial velocity components

3. Click **Start** to begin the simulation
4. Click **Stop** to pause at any time

### Interesting Configurations

**Circular Orbit** (default):
- Earth: Mass=10, Position=(0,0), Velocity=(0,-0.3)
- Moon: Mass=1, Position=(1,0), Velocity=(0,3)

**Elliptical Orbit**:
- Try reducing Moon's initial velocity to create more eccentric orbits

**Binary System**:
- Set similar masses to see both bodies orbit their common center of mass

## Project Structure

```
gravity-sim/
├── gravity/
│   └── Gravity.java        # Main app, Body class, GravityCanvas
├── myutil/
│   ├── AppletFrame.java    # Applet-to-Frame wrapper
│   ├── GridPanel.java      # Grid layout panel
│   ├── GL.java             # Graphics library utilities
│   ├── SL.java             # String parsing utilities
│   └── Format.java         # Number formatting
├── Makefile                # Build configuration
└── .github/workflows/      # CI/CD configuration
```

## Physics

The simulation uses Euler integration to solve Newton's equations of motion:

1. **Gravitational Force**: F = G * m1 * m2 / r^2
2. **Acceleration**: a = F / m (directed toward the other body)
3. **Position Update**: x += v * dt
4. **Velocity Update**: v += a * dt

The gravitational constant G is normalized to 1 for simplicity.

## Browser development

Preview the static site locally with Docker, or use Python 3.13 and uv.

```sh
docker-compose up --build preview
# Or build and serve directly
uv sync --locked
uv run python scripts/build_site.py
uv run python -m http.server 8000 --bind 127.0.0.1 --directory build/site
```

Run the same checks as GitHub Actions. The Python tests compare the port against the original Java code in headless mode. Browser tests exercise the built site with Chromium.

```sh
docker-compose run --build --rm -T js-check
docker-compose run --build --rm -T test
```
