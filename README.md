# 4WayChaos — Four-Way Intersection Traffic Simulator

**Course:** CS 2114 · **Group:** 95 · **Deliverable:** Final Build (`V_Final`)  
**Team:** Ethan Gearhart, Xinchen, Makayla, Timothy Bungato  
**Interface:** Offline Java terminal application · **Tests:** JUnit 4

## Overview

4WayChaos simulates traffic approaching a four-way intersection from NORTH, SOUTH, EAST, and WEST. Vehicles enter per-approach, singly linked FIFO queues, wait for permission to cross, traverse a simplified 20-meter intersection, and contribute to throughput, waiting-time, and queue statistics. Users configure and rerun scenarios through a five-option terminal menu, then compare the two most recent runs.

Deliverable 4 extended the original fixed-time simulation with **adaptive signals, randomized turning, emergency vehicle priority requests, accidents, and slowdowns**. V_Final restores fixed-time signals as a selectable strategy alongside adaptive signals, allowing controlled comparisons between the two strategies without removing any V2 features. The simulation remains completely offline, text based, and independent of real-time clock delays. Each `SimulationModel.step()` represents one simulated second.

### Implemented behavior

- **Traffic:** Independent configurable arrival rates for four approaches (0–1,800 vehicles/hour each), deterministic arrival scheduling, distinct vehicle IDs, and FIFO release.
- **Turning:** Seeded randomized LEFT and U-turn selections; STRAIGHT receives the remaining probability. Turns are tracked as vehicle intentions but do not yet change paths or travel distances.
- **Signal strategies:** The user selects FIXED or ADAPTIVE for each run. Both use two mutually exclusive phases, `NS_GREEN` and `EW_GREEN`. Fixed mode alternates at independently configured NS/EW green durations regardless of queue demand or emergency requests. Adaptive mode uses configurable minimum and maximum green times and a queue-difference threshold. A phase may switch after its minimum when opposing serviceable demand warrants it, and must switch at its maximum.
- **Emergency requests:** A configurable fraction of arrivals is tagged `EMERGENCY`. In adaptive mode, an eligible emergency waiting on the opposing axis can request a phase switch after minimum green, but cannot bypass FIFO order or override maximum-green fairness. Requests from accident-blocked approaches are ignored until unblocked. In fixed mode, emergency vehicles are still generated and tracked, but do not influence signal timing.
- **Incidents:** At configurable simulated intervals, each approach without an active event independently draws ACCIDENT, SLOWDOWN, or NONE. Accidents prevent new departures on the affected approach. Slowdowns reduce crossing speed and increase departure headway. At most one active incident exists per approach; different approaches can have incidents simultaneously.
- **Metrics:** Total and emergency arrivals/completions, mean completed-vehicle queue wait, mean completed-emergency queue wait, waiting/crossing counts, average/maximum/final queues per approach, incident starts by type, signal strategy, and phase-switch count.
- **Repeatability:** One supplied `long` random seed deterministically seeds separate random streams for turn selection, emergency classification, and incidents.
- **Robustness:** Out-of-range and malformed terminal input is rejected and re-prompted; configuration is committed only after all fields pass validation; completed runs are immutable reports.

## How to Compile and Run

### Eclipse

1. Open the **4WayChaos** Java project in Eclipse, or import it with **File → Import → Existing Projects into Workspace**.
2. Ensure all `.java` files belong to package `defaultPackage` and use the same project source folders. The project uses Java 8-compatible language features or newer.
3. Ensure the project's build path contains **JUnit 4** for the `*Test.java` classes (**Project → Properties → Java Build Path → Libraries → Add Library → JUnit → JUnit 4**). If Eclipse already has JUnit 4 configured, no additional setup is needed.
4. Eclipse automatically compiles Java source when **Project → Build Automatically** is enabled. Otherwise select **Project → Clean**, then **Project → Build Project**. Resolve build errors before running.
5. Right-click `Main.java` → **Run As → Java Application** to start the interactive simulator.
6. To demonstrate that the model works independently of the view/controller, right-click `SimulationModelDriver.java` → **Run As → Java Application**. The driver needs **no input** and automatically completes two reproducible 180-second simulations (FIXED and ADAPTIVE) with the same traffic and incident settings and random seed, checks vehicle conservation at every step, and displays a side-by-side comparison.

**Terminal menu:** `1` Configure simulation · `2` Run simulation · `3` View latest results · `4` Compare last two runs · `5` Exit.

## Configuring a Run

The terminal prompts for **19 fields in FIXED mode or 20 fields in ADAPTIVE mode**. Select the strategy after entering the U-turn probability. Only timing inputs relevant to the selected strategy are requested. The table shows prompt positions for both modes; a dash indicates a skipped input. Percentages are probability weights subject to the combined caps listed below.

| Fixed # | Adaptive # | Configuration input | Allowed values | Meaning |
|---:|---:|---|---|---|
| 1–4 | 1–4 | NORTH, SOUTH, EAST, WEST arrival rates | 0–1,800 veh/hour each | Scheduled arrivals for each incoming approach |
| 5 | 5 | Simulation duration | 60–7,200 s | Number of simulated one-second steps |
| 6 | 6 | Left-turn probability | 0–100% | Fraction of new vehicles expected to turn left |
| 7 | 7 | U-turn probability | 0–(100 − left%) | Fraction expected to U-turn; remaining fraction goes straight |
| 8 | 8 | Traffic signal mode | 1 = Fixed, 2 = Adaptive | Select the signal strategy for the entire run |
| 9 | — | Fixed NS green | 5–120 s | Duration of NORTH/SOUTH green in each fixed cycle |
| 10 | — | Fixed EW green | 5–120 s | Duration of EAST/WEST green in each fixed cycle |
| — | 9 | Minimum adaptive green | 5–120 s | Phase cannot switch before this many seconds |
| — | 10 | Maximum adaptive green | minimum–120 s | Phase must switch when it reaches this duration |
| — | 11 | Queue-switch threshold | 1–50 vehicles | Required opposing minus current serviceable queue difference; idle-current-axis exception applies |
| 11 | 12 | Emergency vehicle probability | 0–100% | Chance an arrival is an emergency vehicle |
| 12 | 13 | Event-check interval | 10–120 s | How often eligible approaches draw an incident, starting after t=0 |
| 13 | 14 | Accident probability | 0–100% | Per-eligible-approach chance of an accident at a check |
| 14 | 15 | Slowdown probability | 0–(100 − accident%) | Per-eligible-approach chance of a slowdown at a check |
| 15 | 16 | Accident duration | 5–300 s | How long new departures are blocked |
| 16 | 17 | Slowdown duration | 5–300 s | How long reduced speed and larger headway apply |
| 17 | 18 | Slowdown speed | 1–9 m/s | Affected crossing speed (normal speed is 10 m/s) |
| 18 | 19 | Slowdown departure headway | 2–20 s | Minimum seconds between releases (normally 2 s) |
| 19 | 20 | Random seed | Any signed 64-bit integer | Reproduces random turns, emergencies, and incidents. Used for debugging. |

### Recommended demonstration configuration

The two input blocks below can be copied into the Eclipse console separately after selecting **1 Configure**. They use the same arrival rates, duration, turning probabilities, emergency probabilities, incidents and seed; only the signal strategy and its timing parameters differ.

| Input | Fixed | Adaptive |
|---|---:|---:|
| NORTH / SOUTH / EAST / WEST arrival rates (veh/hour) | 600 / 900 / 1200 / 1800 | 600 / 900 / 1200 / 1800 |
| Duration (s) | 180 | 180 |
| Left / U-turn (%) | 20 / 10 | 20 / 10 |
| Mode | 1 | 2 |
| Fixed NS / EW green (s) | 30 / 45 | — |
| Adaptive min / max green (s) | — | 10 / 40 |
| Queue-switch threshold | — | 3 |
| Emergency probability (%) | 30 | 30 |
| Event-check interval (s) | 10 | 10 |
| Accident / slowdown probability (%) | 25 / 35 | 25 / 35 |
| Accident / slowdown duration (s) | 15 / 20 | 15 / 20 |
| Slowdown speed (m/s) | 5 | 5 |
| Slowdown headway (s) | 4 | 4 |
| Random seed | 20271118 | 20271118 |

Select **2 Run** after configuring each strategy, then select **4 Compare** after both runs. To save time during the demonstration, prepare these newline-separated inputs before launching the application.

**Fixed (19 inputs):**

```text
600
900
1200
1800
180
20
10
1
30
45
30
10
25
35
15
20
5
4
20271118
```

**Adaptive (20 inputs):**

```text
600
900
1200
1800
180
20
10
2
10
40
3
30
10
25
35
15
20
5
4
20271118
```

Both modes use identical seeded arrivals, emergency classifications and incident schedules when all non-signal settings match. Fixed mode starts with NS green and alternates according to its configured durations; adaptive mode starts with NS green and applies its demand/priority policy. A new configuration applies to the next run, not a running model.


## Architecture and Model–View Separation

```text
Main
  ├── TerminalView (terminal input/output only)
  └── SimulationController (configuration, input parsing, run coordination)
        ├── uses TerminalView to prompt, display snapshots, and show results
        └── SimulationModel (simulated traffic rules/state)
              ├── Lane → LinkedQueue<Vehicle>
              ├── TrafficSignal (fixed/adaptive phase policy)
              ├── TrafficEventManager → TrafficEvent (incident lifecycle)
              ├── StatisticsAccumulator (statistics)
              ├── SimulationConfig → SimulationOptions → SignalMode (immutable settings)
              └── SimulationSnapshot / SimulationResults (immutable output)
                  (returned to controller, which asks TerminalView to display)

SimulationModelDriver → SimulationModel → SimulationSnapshot / SimulationResults
(standalone headless demonstration; does not construct TerminalView or SimulationController)
```

The **model** implements arrival scheduling, random outcomes, signal changes, FIFO queue management, movement, events, and statistics. The **controller** turns raw menu entries into validated typed configuration, advances the model, and decides when the view should display progress. The **view** formats data and reads input but does not retain mutable model state or inspect live queues/vehicles. `SimulationSnapshot` and `SimulationResults` are immutable and copy their maps defensively.

The interface is **pull-based**: the controller calls `getSnapshot()` after steps and `getResults()` at completion. The earlier specification proposed an Observer/callback approach, but this simpler implementation does not require model-to-view observers. `SimulationModelDriver` independently demonstrates that the model can run without the terminal MVC application.

### Simulation-step order and invariants

For each simulated second `t`:

1. Expire old incidents and start any newly scheduled incidents for `t`.
2. Generate arrivals and classify randomized turns/emergencies.
3. Compute serviceable queue lengths and eligible emergency requests, excluding accident-blocked approaches.
4. Let `TrafficSignal` select the phase for interval `t` according to the configured fixed or adaptive strategy.
5. Release at most one vehicle per eligible approach, subject to FIFO, green permission, accident blocking, and headway.
6. Advance all crossing vehicles (including new releases) at normal or incident-reduced speed; complete vehicles that reach 20 meters.
7. Sample queue statistics and advance the completed-step counter.

The central conservation check is:

`totalArrived = totalCompleted + totalWaiting + totalCrossing`

Waiting-time averages are calculated **only for completed vehicles**. Emergency vehicles are already included in overall totals, so their counts must never be added again. Incident statistics count **event starts**, not active event-seconds.

## Testing and Bad-Input Recovery

### Running JUnit 4 tests

1. In Eclipse, confirm **JUnit 4** is on the Java Build Path.
2. Right-click the project's test source folder, package `defaultPackage`, or an individual `*Test.java` file → **Run As → JUnit Test**.
3. Run the **whole suite after the latest changes**, not only individual test classes. The JUnit result panel should show zero failures and errors.
4. Separately run `Main` with representative normal and invalid input, and run `SimulationModelDriver` without a view.

`LinkedQueueTest` specifically tests FIFO ordering after **interleaved enqueues and dequeues** (`A`, `B`, dequeue `A`, enqueue `C`, dequeue `B`, etc.), plus draining/reusing the queue and 10,000-operation stress tests. Other tests target core model behavior directly (including normal and invalid cases), rather than relying solely on UI output.

### V_Final regression results

The final project contains 23 production Java files and 15 test files. A clean Java 8-compatible compilation and local regression using the actual reconstructed V_Final sources passed **443/443 test methods**, compared with 404 in V2. The 39 additional tests cover signal configuration, exact fixed phase timing, mode propagation, interactive input, comparison output, and the dual-strategy driver. The local regression used a JUnit 4-compatible harness, not the genuine Eclipse JUnit 4 runner; the final full-suite Eclipse result should be confirmed separately.

Additional regression checks passed across 102 configurations, 408 runs, and 185,048 one-second model steps. These checked fixed timing against a mathematical schedule, adaptive timing bounds, deterministic replay, matching incident schedules and vehicle conservation. `Main` and `SimulationModelDriver` both executed successfully, and the driver compiled and ran without the view or controller classes.

The standard demonstration above produced the following results in both the interactive application and standalone driver:

| Metric | FIXED | ADAPTIVE |
|---|---:|---:|
| Arrived | 225 | 225 |
| Completed | 86 | 106 |
| Waiting | 137 | 118 |
| Crossing | 2 | 1 |
| Average waiting time (s) | 50.22 | 45.90 |
| Emergency arrivals | 79 | 79 |
| Emergency completions | 32 | 38 |
| Average emergency waiting time (s) | 41.13 | 41.26 |
| Accidents | 7 | 7 |
| Slowdowns | 20 | 20 |
| Signal switches | 4 | 6 |

Both runs conserve all 225 vehicles. Adaptive mode completes more vehicles and reduces average completed-vehicle waiting time in this example, but does not universally outperform fixed timing. Waiting-time averages exclude vehicles that have not completed crossing.

### Scope-specific bad inputs and expected recovery

| Input or action | Required behavior / current mechanism |
|---|---|
| Letters, decimal text, blank fields, or overly long values | Show an error and re-prompt without committing partial configuration |
| Negative arrival rate or arrival rate of 1,000,000 vehicles/hour | Reject outside 0–1,800 veh/hour; re-prompt |
| Zero or too-short duration | Reject duration below 60 s; re-prompt |
| Zero-second or out-of-range fixed/adaptive green | Reject green time outside 5–120 s; re-prompt |
| Invalid signal mode | Reject values other than 1 (Fixed) or 2 (Adaptive); re-prompt |
| Inverted min/max green | Enforce `maxGreen >= minGreen` in prompt and options validation |
| Left + U-turn probabilities exceeding 100% | Restrict U-turn to the remainder and re-prompt |
| Accident + slowdown probabilities exceeding 100% | Restrict slowdown to the remainder and re-prompt |
| Nonnumeric or overflowing random seed | Reject and re-prompt for a signed 64-bit integer |
| EOF during configuration | Leave the previously committed configuration intact |
| Run without configuring | Display an error; do not start the model |
| Concurrent/reentrant run request | Running guard prevents a second overlapping simulation |
| Configuration changed programmatically while a run is active | Current model retains its immutable configuration; change applies to the next run |
| Repeated keystrokes during a synchronous terminal run | No new menu command is processed until the run returns; buffered input may be processed afterward |
| Empty `dequeue`/`peek`, null `enqueue` | `LinkedQueue` throws its documented exception without corrupting queue state |

## Reflection

### How did the design absorb the change? D3 predictions versus actual edits

Our D3 Next Steps identified the adaptive-signal feature as a primary D4 target. The main predicted change points were `TrafficSignal`, `SimulationModel`, `SimulationConfig`, `SimulationController`, and terminal presentation. Those prediction areas were correct: the signal changed from fixed-cycle calculation to a stateful adaptive policy, the model had to provide queue demand each step, configuration gained adaptive parameters, and the controller/view needed the new settings and status fields.

D3 anticipated that reusable structures such as `LinkedQueue<T>`, `Vehicle`, and `StatisticsAccumulator` could remain unchanged. Only the `LinkedQueue` production implementation remained untouched. `Vehicle` needed a type field and crossing behavior, and `StatisticsAccumulator` needed emergency and incident metrics.

| Class or group | D3 expectation / original role | What D4 actually required |
|---|---|---|
| `TrafficSignal` | Change for adaptive signals | Replaced fixed-cycle logic with min/max green, serviceable demand, emergency priority, switch tracking |
| `SimulationModel` | Change for adaptive integration | Rewrote step order; integrated RNG, incidents, emergency requests, movement, statistics, and snapshots |
| `SimulationConfig`, `SimulationController` | Change for new configuration | Added immutable `SimulationOptions`, 19-field validation, seed handling, and change-triggered progress |
| `TerminalView` | Likely presentation changes | Added signal timing, emergency/incident tables, richer results and comparisons |
| `LinkedQueue` | Remain unchanged | **Unchanged production class**; added stronger interleaved-order JUnit tests |
| `Vehicle`, `Lane` | Mostly reusable / limited anticipated change | Added emergency type, seeded random turns, queue emergency counts, new release/headway logic |
| `StatisticsAccumulator` | Expected to remain stable in narrow adaptive plan | Added type-specific arrivals/completions/wait times and incident counters |
| `SimulationSnapshot`, `SimulationResults` | Existing reporting DTOs | Expanded immutable payloads and conservation checks for all new V2 fields |
| `SimulationModelDriver` | Existing model-only demonstrator | Updated configuration/output to exercise full V2 independently |
| New V2 classes | Not in original minimal adaptive prediction | Added `VehicleType`, `TrafficEventType`, `SimulationOptions`, `TrafficEvent`, `TrafficEventManager` |
| `Main`, original basic enums | Remain unchanged | Retained as-is |

**What surprised us:** The most significant implication with these new additions was the way data had to be preserved through the simulation. To report emergency wait times correctly, the vehicle type had to survive from arrival generation through completion statistics. To show incident countdowns without exposing model internals, both immutable reporting classes needed new fields.

### V_Final changes relative to D4

V_Final restores the original fixed-timing MVP requirement and completes the fixed-versus-adaptive comparison stretch goal. The final change was deliberately limited to the signal strategy and its configuration/reporting interfaces to avoid destabilizing the validated V2 model before submission.

| Class | V_Final change |
|---|---|
| `SignalMode` (new) | Defines FIXED and ADAPTIVE strategies |
| `SimulationOptions` | Adds immutable mode and fixed NS/EW durations, defaults to adaptive, validates both timing configurations |
| `TrafficSignal` | Adds fixed-duration switching while preserving adaptive logic and public update API |
| `SimulationResults` | Stores the actual strategy used for each completed run |
| `SimulationModel` | Passes the selected strategy into results; simulation step logic unchanged |
| `SimulationController` | Prompts for mode and only the applicable timing settings |
| `TerminalView` | Displays the strategy in results and comparisons |
| `SimulationModelDriver` | Runs both strategies using identical non-signal inputs and reports a comparison |

All seven modified classes had their corresponding test suites extended or updated. `SimulationConfig`, `SimulationSnapshot`, `StatisticsAccumulator`, `Lane`, `Vehicle`, `LinkedQueue`, incident classes, `Main`, and the existing enumerations required no changes. This limited ripple confirms that the model absorbed the final feature without redesigning vehicle movement or queue management.

### Did the change cross the model/view boundary?

**No traffic rules moved into the view.** `TerminalView` learned about *new immutable output fields* (emergency queue lengths, active event type and remaining time, phase elapsed/switch counts), but never learned how to compute a signal decision, generate an event, access a linked queue, or modify a vehicle. The controller learned how to prompt for configuration and when to show a changed snapshot; it does not evaluate traffic rules.

The change necessarily **rippled across layer interfaces**: `SimulationModel` produces richer snapshots/results; the controller passes these to the view; and the view formats them. This is an intentional data-contract expansion, not a violation of MVC. The separate `SimulationModelDriver` runs the entire model without constructing `TerminalView` or `SimulationController`, demonstrating the separation. The view also keeps no copy of model state between display calls.

For V_Final, the view additionally displays the immutable `SignalMode` from `SimulationResults`; the controller collects mode-specific inputs, but fixed and adaptive timing decisions remain entirely within `TrafficSignal`.

The earlier D3 design work discussed an Observer arrangement. V2 instead uses synchronous steps and controller-initiated snapshot reads. This avoided extra callback state for a synchronous terminal program while retaining the ability to replace the presentation layer later.

### What changed from the D3 plan, and why?

- **Feature scope:** D3 planned adaptive lights as the immediate follow-on; D4 additionally implemented randomized turning, emergency classification/requests, accidents, and slowdowns. These make adaptive behavior testable under changing demand and disruptions.
- **Fixed-mode compatibility:** D4 replaced fixed timing with adaptive timing rather than maintaining both. V_Final restores fixed timing as a selectable strategy within the same `TrafficSignal` class, enabling side-by-side performance comparisons without separate simulation engines.
- **Signatures/configuration:** Added `SimulationOptions` builder and new `SimulationConfig` constructor; revised `Vehicle`, `Lane`, `TrafficSignal`, `StatisticsAccumulator`, `SimulationSnapshot`, and `SimulationResults` APIs. D4 accepted 19 inputs; V_Final now accepts 19 inputs in fixed mode or 20 in adaptive mode.
- **Emergency policy:** Instead of forcing all signals red (one original stretch concept), emergencies request earlier service after minimum green in adaptive mode; vehicles remain FIFO, and simultaneous requests defer to maximum-green fairness. Fixed mode tracks emergency vehicles without changing its schedule.
- **Incident policy:** A `TrafficEventManager` owns reproducible one-per-approach incident lifecycles. `SimulationModel` applies effects instead of generating events inside the controller or view.
- **Validation/tests:** Added dependent probability constraints, signed-long seed parsing, sequential simulation updates, overflow/immutability checks, stress tests, and interleaved FIFO verification. Tests moved beyond basic happy-path function checks to integrated seeded runs and every-step vehicle conservation.

### What does not work yet or remains simplified?

- Only **one incoming FIFO queue per approach** is modeled; physical multi-lane geometry and dedicated turn lanes are not implemented.
- RIGHT-turn selection and route-specific crossing paths are not implemented. LEFT and U-turn intent is randomized, but all vehicles use the same simplified 20-meter crossing distance.
- No collision/conflict zones, pedestrians/crosswalks, yellow/all-red clearance state, red-light violations, or GUI animation.
- Emergency vehicles cannot pass blocked cars or preempt the minimum green, and emergencies do not trigger a real-world all-red clearance interval.
- Accident blocking applies to *new departures*; it does not model crashes occurring inside the intersection.
- The terminal runs synchronously. There is no live pause/resume or editable prompt during an active run; programmatic changes to the selected next configuration do not alter the running model.
- A visual model or GUI to display the simulation in near-real time has not been implemented.

### Design change that would make the next feature cheaper 

Before adding pedestrians or dedicated turning lanes, **extract movement permission and crossing conflict rules from `SimulationModel` into a `MovementPolicy` / intersection-conflict component**. Right now, `SimulationModel` decides which queued vehicles may depart and advances their crossing progress; it assumes all allowed vehicles can traverse the same 20-meter segment without collision conflicts. Pedestrian crossings and realistic turns would otherwise require more special cases inside the main step loop. A dedicated policy could answer whether a vehicle/pedestrian movement is permitted, its path/distance, and whether its conflict zone is occupied, while the model continues orchestrating the step. This would centralize safety constraints, keep tests smaller, and allow later GUI work without changing core movement rules.

## Next Steps

### Remaining submission work, in order

The V_Final feature implementation and local regression are complete. Remaining work is **final Eclipse confirmation, packaging, and a rehearsed demonstration**, not additional feature development. The assignments below reflect the team's D3 planning roles and are **proposed for confirmation**, not claims that a member has already performed an unverified task.

| Order | Remaining task and pass condition | Proposed owner |
|---:|---|---|
| 1 | Confirm the final clean Eclipse build and **all 443 JUnit 4 tests** pass; verify `Main` and standalone `SimulationModelDriver` launch | **Timothy** (integration) + **Xinchen** (test review); **Ethan** (model verification) |
| 2 | Review completed bad-input and regression checks; document the remaining buffered-keypress limitation (commands may execute sequentially after a run) | **Makayla** (terminal cases) + **Xinchen** (JUnit cases) |
| 3 | Confirm the submitted version matches the locally verified V_Final sources and regression results; fix only confirmed regressions | **Ethan** (model) + **Xinchen** (tests) |
| 4 | Verify README commands, D3/D4/V_Final reflection, source/test attribution with each contributor, and accurate AI disclosure; remove any unverified authorship claims | **Ethan** (README) + **all four members** (attribution approval) |
| 5 | Rehearse the three-minute live demo, confirm the terminal scroll output is readable, and freeze the version used for submission | **Timothy** (demo coordination) + **Makayla** (presentation) + **Ethan** (driver/model) |

### Stretch goals & Final Build Status

| Goal | Decision | Rationale |
|---|---|---|
| Adaptive traffic signals | **Implemented; committed to keep** | Central D4 change; validated min/max green and demand selection |
| Emergency requests | **Implemented; committed to keep** | Demonstrates priority control while retaining FIFO fairness |
| Random accidents and slowdowns | **Implemented; committed to keep** | Seeded checks, realistic disruptions at simplified lane level |
| Randomized turning | **Implemented; committed to keep** | Seeded LEFT/U-turn/STRAIGHT choices; route geometry remains simplified |
| More edge-case tests, input recovery, deterministic replay | **Implemented** | 443 passing local test methods and additional regression checks increase reliability without architectural disruption |
| Fixed versus adaptive mode toggle | **Implemented in V_Final** | Restores fixed timing and permits controlled comparisons while preserving V2 features |
| Pedestrians/crosswalk signal | **Deferred from V_Final** | Previously committed in D4; deferred because conflict rules and pedestrian states would require substantial additional development and testing |
| Extra physical lanes and dedicated turning lanes | **Deferred from V_Final** | Previously committed in D4; deferred because lane routing and movement rules require substantial additional development and testing |
| RIGHT turns, turn-specific paths, collision zones | **Deferred, not committed** | Requires movement/conflict abstraction described in the Reflection |
| GUI animation | **Deferred, not committed** | Deliverable uses an offline terminal view; MVC separation permits future view replacement |
| Red-light running / all-red emergency preemption | **Dropped from current final build** | Would require a safety/clearance model beyond current two-phase signal logic |

### Timed three-minute demonstration path

| Presentation time | Action | What the audience can verify |
|---|---|---|
| **0:00–0:20** (20 s) | Introduce four directional FIFO queues, V_Final features, and MVC boundary | Purpose and architecture |
| **0:20–1:20** (60 s) | Launch `Main`, choose **1 Configure**, paste the prepared 19 fixed-mode values, choose **2 Run**; configure again with the 20 adaptive-mode values and run | User input flows through controller into model; both strategies use the same non-signal settings |
| **1:20–2:05** (45 s) | Highlight signal changes and incident countdowns in progress; scroll to emergency, incident, mean-wait, and queue statistics | New features affect real model state and appear in the view |
| **2:05–2:25** (20 s) | Choose **4 Compare** and highlight the strategy labels and differences in throughput and waiting time | Controlled comparison of completed reports |
| **2:25–2:55** (30 s) | Run `SimulationModelDriver` separately and point out both strategies and model-only conservation verification | Model runs without `TerminalView` or `SimulationController` |
| **2:55–3:00** (5 s) | Summarize known simplifications and point to JUnit 4 tests/README | Limitations and verification |

## Attribution

This table covers **each production class and test file in the V_Final class inventory**. Preexisting D3 files were retained where indicated. The D4 contributor assignments are preserved from the D4 README. A separate column records V_Final changes directed by Ethan with ChatGPT assistance; it does not replace earlier contributions.


| Class or test file | D4 contributor(s) / assistance | Work performed for Deliverable 4 | V_Final contribution |
|---|---|---|---|
| `Direction.java` | D3 retained | Kept four-direction enum used throughout the V2 model | Unchanged from D4. |
| `Turn.java` | D3 retained | Retained existing turn enum for randomized turn choices | Unchanged from D4. |
| `SignalMode.java` | — | Not present in D4 | Ethan + ChatGPT: Added FIXED and ADAPTIVE enum values. |
| `SignalPhase.java` | D3 retained | Retained NS/EW phase labels for adaptive controller | Unchanged from D4. |
| `VehicleState.java` | D3 retained | Retained WAITING/CROSSING/DONE lifecycle labels | Unchanged from D4. |
| `VehicleType.java` | Ethan | Introduced NORMAL/EMERGENCY classification | Unchanged from D4. |
| `TrafficEventType.java` | Ethan | Introduced NONE/ACCIDENT/SLOWDOWN classifications | Unchanged from D4. |
| `LinkedQueue.java` | D3 retained | Original singly linked FIFO queue unchanged | Unchanged from D4. |
| `LinkedQueueTest.java` | Timothy | Reworked JUnit 4 suite with invalid operations, interleaved FIFO order, reuse, and stress cases | Unchanged from D4. |
| `Vehicle.java` | Xinchen | Extended type, crossing progress, movement, and state transitions | Unchanged from D4. |
| `VehicleTest.java` | Xinchen | Added vehicle-type, lifecycle, boundary, and invalid-input tests | Unchanged from D4. |
| `SimulationOptions.java` | Ethan | Added immutable V2 options/builder, bounds, probabilities, durations, and seed | Ethan + ChatGPT: Added mode and fixed green durations to immutable options/builder. |
| `SimulationOptionsTest.java` | Ethan | Verified options defaults, builder validation, and dependent bounds | Ethan + ChatGPT: Added seven mode, duration, validation and immutability tests. |
| `SimulationConfig.java` | Timothy | Replaced fixed-signal config with validated rates, turns, duration, and V2 options | Unchanged from D4. |
| `SimulationConfigTest.java` | Timothy | Verified complete configurations, null/invalid values, and defensive copies | Unchanged from D4. |
| `Lane.java` | Makayla | Integrated FIFO arrivals, random turns/emergency classification, headways, and release tracking | Unchanged from D4. |
| `LaneTest.java` | Makayla | Verified arrivals, FIFO releases, headway, random choices, and invalid cases | Unchanged from D4. |
| `TrafficEvent.java` | Ethan | Added immutable incident intervals and overflow-safe timing | Unchanged from D4. |
| `TrafficEventTest.java` | Ethan | Verified event classification, time boundaries, invalid input, and immutability | Unchanged from D4. |
| `TrafficEventManager.java` | Xinchen | Added seeded, per-approach event scheduling, active-state and expiration tracking | Unchanged from D4. |
| `TrafficEventManagerTest.java` | Makayla | Tested event odds, scheduled starts, exact expiry, overlap prevention, and reproducibility | Unchanged from D4. |
| `TrafficSignal.java` | Ethan | Replaced fixed-time cycle with adaptive queues, min/max green, emergency requests, and counters | Ethan + ChatGPT: Added fixed-phase switching; preserved adaptive logic and public API. |
| `TrafficSignalTest.java` | Timothy | Tested queue thresholds, minimum/maximum, emergencies, bad input, and long-run timing | Ethan + ChatGPT: Added six fixed-mode tests including exact mathematical timing. |
| `StatisticsAccumulator.java` | Ethan | Added emergency arrivals/completions/wait times and incident-start counts | Unchanged from D4. |
| `StatisticsAccumulatorTest.java` | Ethan | Tested total/emergency accounting, averages, incidents, queues, and invalid input | Unchanged from D4. |
| `SimulationSnapshot.java` | Ethan | Expanded immutable step-boundary status with emergencies, incidents, signal timing | Unchanged from D4. |
| `SimulationSnapshotTest.java` | Timothy | Tested conservation, event countdowns, queue subsets, validation, and immutability | Unchanged from D4. |
| `SimulationResults.java` | Makayla | Expanded final immutable report with emergency/event/phase metrics | Ethan + ChatGPT: Added immutable strategy field, constructor overload and getter. |
| `SimulationResultsTest.java` | Makayla | Tested report consistency, queue limits, emergency subsets, and invalid values | Ethan + ChatGPT: Added six strategy storage and validation tests. |
| `SimulationModel.java` | Timothy | Integrated all V2 subsystems in one deterministic second-by-second engine | Ethan + ChatGPT: Passed actual strategy into final results; retained step logic. |
| `SimulationModelTest.java` | Xinchen | Tested end-to-end traffic lifecycle, incident effects, seed replay, and max-load conservation | Ethan + ChatGPT: Added five integration tests covering both strategies, timing, conservation and replay. |
| `SimulationController.java` | Xinchen | Added V2 prompts, safe parsing/commit, rerun comparison, progress triggers, and running guard | Ethan + ChatGPT: Added mode selection and conditional fixed/adaptive timing prompts. |
| `SimulationControllerTest.java` | Ethan | Tested all inputs, menu paths, error recovery, reruns, callbacks, and concurrency guard | Ethan + ChatGPT: Updated input fixtures and added seven configuration and comparison tests. |
| `TerminalView.java` | Makayla | Added formatted V2 progress, emergency/incident tables, results, and comparisons | Ethan + ChatGPT: Displayed strategy labels in results and comparisons. |
| `TerminalViewTest.java` | Timothy | Verified output, null cases, incident/queue tables, comparisons, and locale formatting | Ethan + ChatGPT: Added three mode-display tests. |
| `SimulationModelDriver.java` | Timothy | Updated standalone model demonstration, seeded scenario, and conservation checks | Ethan + ChatGPT: Added automatic fixed/adaptive runs and controlled comparison. |
| `SimulationModelDriverTest.java` | Ethan | Tested standalone execution, exact output, seeded reproducibility, and conservation | Ethan + ChatGPT: Added five dual-strategy demonstration tests. |
| `Main.java` | D3 retained | Existing interactive application entry point unchanged | Unchanged from D4. |


### GenAI Attribution

GenAI was used as an **engineering assistant** during the specification, implementation, testing, and documentation of 4WayChaos. Earlier project work used Gemini to probe model/view boundaries and adversarial input cases. During D4, ChatGPT was used to propose the V2 architecture, draft/revise Java classes and JUnit 4 test cases, investigate edge conditions and validation strategies, explain configuration behavior, and draft this README. During V_Final, Ethan used ChatGPT to draft and revise the fixed/adaptive implementation and its tests, conduct local regression checks, and update this README. The team directed the requested behavior, reviewed the generated changes, compiled and ran the supplied tests in Eclipse, and reported results that informed subsequent revisions. Generated code and documentation were not treated as automatically correct; behavior was checked through unit tests, seeded integration scenarios, and the standalone model driver. This disclosure does not assign unverified contributions to teammates or imply that AI independently performed the user's Eclipse verification.
