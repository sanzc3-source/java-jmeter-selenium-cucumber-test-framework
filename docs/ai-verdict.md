# AI-assisted analysis of the load test results

This is a one-time, manual demo. The results were pasted into an AI chat by hand. It is not an automated integration, and it does not decide pass or fail (that is `perf/check.sh`).

## Prompt

```text
You are reviewing JMeter load test results for a demo online shop. Write a short report in plain English: a verdict for each run, what the results suggest, what they do not prove, and one next test. Do not invent causes. Under 300 words. Report only, no greeting. No icons or em dashes.

Pass limits: p95 under 200 ms, errors under 1 percent.
Setup: the shop and the load tool ran on the same laptop. Each test ran once.

Run | Users | Requests | Errors | Median ms | p95 ms | p99 ms | Average requests/sec
Browse baseline | 50 | 8161 | 0% | 26 | 55 | 129 | 22.8
Cart load | 50 | 8122 | 0% | 26 | 47 | 78 | 22.7
Stress, ramp over 5 min | 500 | 44156 | 0% | 230 | 924 | 1612 | 122.7
Spike, ramp over 10 sec | 500 | 18467 | 0% | 1010 | 1768 | 2464 | 153.6

Stress detail: requests/sec levelled off around 175 from about 400 users while response time kept rising.
```

## AI report

Limits: p95 under 200 ms, errors under 1 percent.

| Run | Users | p95 | Errors | Verdict |
|---|---|---|---|---|
| Browse baseline | 50 | 55 ms | 0% | Pass |
| Cart load | 50 | 47 ms | 0% | Pass |
| Stress | 500 | 924 ms | 0% | Fail (p95) |
| Spike | 500 | 1768 ms | 0% | Fail (p95) |

### What the results suggest

At 50 users, browse and cart were well within both limits.

At 500 users, requests still succeeded but were much slower. In the spike run, half took about a second or longer.

In the stress run, throughput levelled off around 175 requests/sec from about 400 users while response time kept rising. This suggests the test setup had reached a throughput ceiling.

### What they do not prove

- Where the limit is. The shop and load tool shared one laptop, so either one, or the machine itself, could be responsible.
- How many users the shop can handle within the limits. These figures do not show where p95 crossed 200 ms.
- That results are repeatable. Each test ran once.
- Production performance. A laptop demo does not represent a production environment.
- That spike throughput is better than stress throughput. The averages cover runs with different ramp shapes, so they are not directly comparable.

### Next test

Repeat the stress run with JMeter on a separate machine, keeping the same 500 users and 5 minute ramp. Record CPU and memory on both machines, and chart p95 and throughput against active users. This shows whether the ceiling moves when the load tool is removed from the shop's laptop, and at what user count p95 exceeds 200 ms.

## How the report was checked

- Every p95, error rate and verdict was compared with the JMeter results. They match.
- No cause was claimed that the data does not support.
- Context the AI was not given: the 200 ms limit was set after these runs, based on the normal load results.
- The suggested next test has not been run.
