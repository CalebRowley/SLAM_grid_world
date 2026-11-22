---
name: run-sim
description: Start the BayesWorld server and compile + run theRobot in debug mode for the PA_BayesFilter assignment. Use when the user says "run the sim", "start the simulation", "run the robot", "start the server", "launch BayesWorld", or wants to test theRobot.java end to end.
---

# Run the Bayes filter simulation

Run this one command. Do not verify, poll, or check output afterward — just report the attach instructions.

```bash
cd /Users/calebr/Nerdify/CS470/PA_BayesFilter
pkill -f "BayesWorld mundo" ; pkill -f "theRobot manual" ; sleep 2
(cd Server && javac BayesWorld.java World.java && java BayesWorld mundo_maze.txt 0.9 0.8 unknown) &
sleep 3
(cd Robot && javac -g theRobot.java && java -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=localhost:5005 theRobot manual 0) &
sleep 3
```

Run it with `run_in_background: false`; the trailing `&` already detaches both JVMs.

Then tell the user: set breakpoints in `Robot/theRobot.java`, press `F5`, pick **Attach to theRobot**. That is the whole report — no status dumps.

## Why it is shaped this way

- `theRobot` is a socket client on port 3333; the `sleep 3` gives the server time to bind. Starting the robot first makes it exit immediately.
- `World.java:17` hardcodes `"../Mundos/" + worldFile`, so each JVM runs from `Server/` or `Robot/` and the world argument is a bare filename.
- The robot always runs under JDWP (`suspend=y`) so breakpoints bind. It prints `Listening for transport dt_socket at address: 5005` and freezes until the debugger attaches — expected, not a hang. No GUI windows appear until then.
- `pkill` first because the server does not set `SO_REUSEADDR`.

## Stopping

```bash
pkill -f "BayesWorld mundo" ; pkill -f "theRobot manual"
```

## Variations

- Different world: swap `mundo_maze.txt` for `mundo_15_15.txt`, `mundo_30_30.txt`, or `mundo_maze2.txt` (bare filename only).
- AI control: `automatic 250` instead of `manual 0`.
- Known start position: `known` instead of `unknown`.
- Skip the debugger pause: `suspend=n`.

## If it fails

Only investigate when the user reports a problem.

- **Robot died instantly**: server was not up yet — raise the first `sleep 3`.
- **`Address already in use` 3333**: stale server, rerun the stop command.
- **Breakpoints never hit**: user picked **Debug theRobot** (starts a second robot) instead of **Attach to theRobot**.
