# PA_BayesFilter

CS470 assignment: a robot in a noisy grid world uses a **Bayes filter** to estimate where it is and an **MDP (value iteration)** policy to reach the goal while avoiding stairwells.

## Layout

| Path | Purpose |
|------|---------|
| `Server/BayesWorld.java` | Simulator. Holds the true robot position, applies noisy moves, returns noisy sonar readings over a socket (port 3333). |
| `Robot/theRobot.java` | Client. Bayes filter (`updateProbabilities`), value iteration (`valueIteration`), and action selection (`automaticAction`). Draws the belief map. |
| `*/World.java` | Loads a world file. |
| `Mundos/` | World files: `mundo_15_15`, `mundo_30_30`, `mundo_maze`, `mundo_maze2`. |
| `PA_BayesFilter_Handout.pdf` | Assignment spec. |

World grid values: `0` open, `1` wall, `2` stairwell (lose), `3` goal (win).

## How it works

- **Filter:** each step applies a transition model (`moveProb` chance of the intended move, the rest split among other moves) then a sensor model (each of the 4 sonar bits is correct with probability `sensorAccuracy`), then normalizes.
- **MDP:** rewards are `-1` per open cell, `-67` for stairwells, `+1000` for the goal; `GAMMA = 0.99`, `EPSILON = 0.1`. The action is chosen by weighting each cell's neighbor values by the current belief.

## Running

Start the server first, then the robot in a second terminal. Both must run from their own directory (world paths resolve to `../Mundos/`).

```bash
cd Server && javac BayesWorld.java World.java
java BayesWorld mundo_maze.txt 0.9 0.8 unknown   # world, moveProb, sensorAccuracy, known|unknown

cd Robot && javac theRobot.java
java theRobot automatic 250                       # manual|automatic, delay in ms
```

Manual controls (focus the robot window): `i` north, `,` south, `j` west, `l` east, `k` stay.
