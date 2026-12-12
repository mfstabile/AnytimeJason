# Run selection: E7 / article E3, Clustered / Anytime

The article reports scores of 10, 22, 10 and zero lost actions by timeout for all three repetitions.

| Selection | Simulation ID | Score | Timeout evidence |
|---|---|---:|---|
| Included (r1 or r3) | `1660251014052_LTIUSPB` | 10 | 0 in the archived server log |
| Included (r2) | `1660264560487_LTIUSPB` | 22 | 0 LTIUSPB `no_action` events in the replay, steps 0–749 |
| Included (r1 or r3) | `1660252048687_LTIUSPB` | 10 | 0 in the archived server log |
| Not used in the table | `1660251457944_LTIUSPB` | 5 | 31 in the archived server log |

The order of the two score-10 runs has not been established. The score-5 session is retained as an archived extra session; it is not a reported repetition.

The r2 score is in [the original result JSON](result_2022-08-11-21-48-05.json). Its [static metadata](2022-08-11-21-36-00-1660264560487_LTIUSPB/static.json) is included here. The replay has 150 JSON chunks covering all 750 played steps, plus the initialization frame. No original r2 server log is included; its timeout evidence comes from the archived replay, not a new run.
