# Anytime Jason

Anytime Jason is an implementation of the **Anytime BDI** agent architecture on top of the [Jason](https://github.com/jason-lang/jason) interpreter for AgentSpeak. It lets a BDI agent perceive, deliberate and act within a time bound (t<sub>Δ</sub>) that you set. To do so, it turns Jason's *Sense*, *Deliberate* and *Act* stages into interruptible (anytime) algorithms. It then uses each agent's performance profile and multi-objective optimisation (the ε-constraint method) to split t<sub>Δ</sub> among the three stages. At the end of every cycle, the agent executes the best external action found so far, or a default action if none was found.

The model and its evaluation are described in:

> Márcio Fernando Stabile Junior. *Anytime BDI: A time-bounded agent architecture*. PhD thesis, Instituto de Matemática e Estatística, Universidade de São Paulo, 2022. Advisor: Jaime Simão Sichman.

## Repository contents

| Path | Contents |
|---|---|
| `src/`, `build.gradle`, … | Jason 2.6.2 extended with the Anytime BDI architecture (see [Implementation](#implementation)) |
| `thesis-experiments/` | Agents, configuration, raw data and analysis notebooks of the eight experiments in the thesis (see [`thesis-experiments/README.md`](thesis-experiments/README.md)) |
| `README-jason.adoc` | The original Jason README |

## Versions

| Tag | Description |
|---|---|
| [`thesis-experiments`](../../tree/thesis-experiments) | The Anytime Jason version described in the PhD thesis |

New versions, for example for a journal article, will get their own tags. The `main` branch holds the latest code.

## Building

Requires a JDK 8 or 11; Gradle 5.6 does not run on newer JDKs. The Gradle wrapper downloads everything else.

```sh
./gradlew jar
```

This creates `build/libs/jason-2.6.2.jar`, which includes the Anytime Jason classes and their dependencies (Apache Commons Math 3 and Gson), together with Jason's own dependencies.

## Usage

### Selecting the architecture

In the `.mas2j` file of the multi-agent system, select the `anytime` infrastructure and give the response time t<sub>Δ</sub> in milliseconds:

```
MAS mars {
    infrastructure: Centralised(anytime, 40, 0.5, 0, 0.59, 0.04)
    environment: MarsEnv
    executionControl: jason.control.ExecutionControl
    agents: agent1;
}
```

| Form | Meaning |
|---|---|
| `Centralised(anytime, t)` | Response time `t` ms; any time allocation can be chosen |
| `Centralised(anytime, t, pMin, dMin)` | Also sets minimum quality levels (0 to 1) for the perception and deliberation modules |
| `Centralised(anytime, t, pMin, dMin, pMax, dMax)` | Also sets maximum quality levels; the ε-constraint method picks a time allocation whose quality lies between the bounds |

Run the system as usual, with the Anytime Jason jar on the classpath:

```sh
java -cp build/libs/jason-2.6.2.jar:<your classes> jason.infra.centralised.RunCentralisedMAS mars.mas2j
```

### Default action

Each agent should have a plan labelled `default`. Its first body action is executed whenever no other external action was found by the end of t<sub>Δ</sub>:

```
@default +default <- skip.
```

### Profiling

The time allocation is computed from the agent's performance profile, which is stored in `profiling/<agent name>.json` in the working directory.

1. **Profiling run.** If the file does not exist, the agent runs in profiling mode. It runs the standard Jason cycle while measuring the cost of each stage, and saves the profile after each external action.
2. **Anytime runs.** If the file exists, it is loaded, the time allocation is computed, and the agent runs within t<sub>Δ</sub>.

Delete the profile files to profile the agent again, for example after changing its code or the environment.

### Plan priorities

When more than one external action is available, the action from the plan with the lowest `priority` value is executed first. Plans without a priority come after those that have one.

```
@label[priority(1)]
+!moveNorthwest <- move(north); move(west).
```

### Perception filters

Internal actions in the `.filter` library control which percepts the Belief Manager processes first when time is short. Percepts matching filters with lower priority values are processed first.

```
+!useFilters <- .filter.create(name1, 3, [[0,ne,insect]]);
                .filter.create(name2, 2, [[1,gt,5]]);
                .filter.create(name3, 4, [[0,bg,position],[2,le,10]]);
                .filter.delete(name3);
                .filter.deactivate(name2);
                .filter.activate(name2);
                .filter.changePriority(name1, 1).
```

`create(name, priority, constraints)` takes a list of `[position, operator, value]` constraints. Position 0 is the predicate and position *n* is the *n*-th term. Operators: `eq`, `ne`, `bg` (begins with), `gt`, `ge`, `lt`, `le`.

## Implementation

The main changes to Jason are listed below. The full diff against the upstream base commit is in the git history, which keeps all of Jason's history.

| File | Role |
|---|---|
| `jason/infra/centralised/CentralisedAgArchAnytimeAsynchronous.java` | Monitor: runs the stages within their time allocations and executes the selected action at the end of t<sub>Δ</sub> |
| `jason/infra/anytimeStructures/AnytimeProfiler.java` | Collects and stores performance profiles |
| `jason/infra/anytimeStructures/AnytimeCompiler.java` | Computes the time allocation (ε-constraint optimisation) |
| `jason/infra/anytimeStructures/ExecutionTimeManager.java` | Tracks the time left for each stage |
| `jason/infra/anytimeStructures/PerceptionFilter*.java`, `jason/stdlib/filter/` | Perception filters |
| `jason/asSemantics/TransitionSystem.java` | Interruptible Semantic Rules and the delayed-action queue of the Intention Executor |

## License

Anytime Jason is a derivative work of [Jason](https://github.com/jason-lang/jason) by Rafael H. Bordini, Jomi F. Hübner and contributors. Like Jason, it is distributed under the **GNU Lesser General Public License v3.0**; see [`LICENSE`](LICENSE).

## Acknowledgements

This work was supported by CNPq, Brazil, Grant 140448/2016-0.
