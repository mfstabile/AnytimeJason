# Thesis experiments

This folder holds the agents, configuration, data and analysis notebooks of the eight experiments in the PhD thesis *Anytime BDI: A time-bounded agent architecture* (Stabile Jr., IME-USP, 2022). The experiment names (E1 to E8) and the table and figure contents match the thesis.

All experiments use the $2^k r$ factorial design (Jain, 1991) with $r = 3$ repetitions. The notebooks compute the allocation of variation for each factor.

## Large files

To keep the repository small, two kinds of files are published as an asset of the [`thesis-experiments` release](../../../releases/tag/thesis-experiments) (`anytime-jason-thesis-experiments-large-data.zip`, about 270 MB):

- the per-step MASSim replay files (`<run>_LTIUSPB/<step>.json`, about 445 MB uncompressed);
- the agents' performance profiles (`profiling/` and `profiling-compiled/`, about 650 MB uncompressed).

Unzip the asset in the repository root to put the files in place:

```sh
unzip anytime-jason-thesis-experiments-large-data.zip
```

Everything else is in this folder: per-match results, server logs, insect-scenario logs and notebooks.

## Insect capture scenario (`insects/`)

The environment is a grid where agents capture insects that try to escape. The architecture factor compares the same agent code run by standard Jason (`default`) and by Anytime Jason (`anytime`).

| Thesis | Description | Factors | Results folder | Agent code |
|---|---|---|---|---|
| E1 | Single agent, bounded response time | insects (90, 810) × time bound (7, 12 ms) × architecture | `results/E1-single-agent-bounded` | `agents/single-agent-E1` |
| E2 | Single agent, unbounded response time | insects × architecture | `results/E2-single-agent-unbounded` | `agents/single-agent-E2` |
| E2 (variant) | Same, accepting a 10% utility reduction | insects × architecture | `results/E2-single-agent-unbounded-utility-minus-10` | `agents/single-agent-E2` |
| E3 | Multi-agent, bounded response time | insects × time bound (8, 16 ms) × agents (2, 4) × architecture | `results/E3-multi-agent-bounded` | `agents/multi-agent-E3-E4` |
| E4 | Multi-agent (4 agents), unbounded response time | insects × architecture | `results/E4-multi-agent-unbounded` | `agents/multi-agent-E3-E4` |
| E4 (variant) | Same, processing time reduced by 30% | insects × architecture | `results/E4-multi-agent-unbounded-time-minus-30` | `agents/multi-agent-E3-E4` |
| E4 (variant) | Same, processing time reduced by 50% | insects × architecture | `results/E4-multi-agent-unbounded-time-minus-50` | `agents/multi-agent-E3-E4` |

**Results layout:** `<architecture>/<insects>-<time bound in ms>-<agents>/<repetition>/env_log.csv`. A time bound of `0` means unbounded (E2). In E4, the folder name gives only `<insects>-<agents>` (for example `810-4` = 810 insects, 4 agents). Folders marked `ruim` or `descartado` hold discarded runs that were not used in the thesis. The notebooks (`*.ipynb`) read the logs with paths relative to their own folder.

## Multi-Agent Programming Contest scenario (`mapc/`)

The agents are those of the LTI-USP team in MAPC 2020/21 ("Agents Assemble"), 15 agents per team. They play against the server with two maps: *clustered* (folder names `cheio`/`clustered`) and *sparse* (`vazio`/`sparse`/`sparce`).

| Thesis | Description | Factors | Results folder |
|---|---|---|---|
| E5 | Contest settings: 4 s response time, 1% random action failure | map × architecture | `results/E5-default-response-time` |
| E6 | Response time reduced to 1 s, 1% random failure | map × architecture | `results/E6-reduced-response-time` |
| E7 | Response time 1 s, no random failure | map × architecture | `results/E7-reduced-response-time-no-random-failure` |
| E8 | One independently built profile per agent (Single PP) vs. one shared profile built from all agents’ data (Combined PP, `compilado`); E5 settings | map × profile | `results/E8-performance-profile` |

**Results layout:** for each run of each configuration, the folder holds:
- `result_<date>.json`: final scores, as written by MASSim;
- `MASSim-log-<date>.log`: the server log, used to count actions lost by timeout;
- `<date>-<id>_LTIUSPB/static.json`: the simulation parameters actually used. The per-step replay files of the same folder are in the release asset.

The E8 Single PP condition reuses the E5 Anytime runs; the Combined PP condition uses separate runs. The MAPC notebooks store transcribed scores and lost-action counts rather than loading them from raw files. For E7 Clustered / Anytime, see the [run selection and timeout evidence](mapc/results/E7-reduced-response-time-no-random-failure/experimento%20mapc%201sec/experimento%201%20seg%20clustered/anytime/RUN_SELECTION.md), including the extra run not used in the article table.

**Other folders:**
- `agents/`: the team's AgentSpeak code, the EIS adapter and the EISMASSim configuration (`conf/`). To run them, add `eismassim-4.3-jar-with-dependencies.jar` from the [MASSim 2020 release](https://github.com/agentcontest/massim_2020) to the classpath.
- `server-config/`: the MASSim server configuration files from the machine that ran the server. They reflect the last runs. For the exact parameters of each run, see its `static.json`.

## Notes on reproducing

- The `.mas2j` files are as they were left after the last run, so the infrastructure parameters (time bound and quality limits) may differ from those of a given experiment. The levels of each run are given by the folder names and the thesis.
- Some `.mas2j` files use the infrastructure name `anytime_asynch`, from an earlier version of the code. In the tagged version it is called `anytime`: change it before running, or the agents will run with standard Jason.
- Hardware: agents ran on a MacBook Pro (16-inch, 2019; 2.6 GHz 6-core Intel Core i7; 16 GB RAM). The MAPC server ran on a MacBook Air (13-inch, early 2014; 1.4 GHz dual-core Intel Core i5; 4 GB RAM). The two machines communicated over Wi-Fi on the same LAN.
