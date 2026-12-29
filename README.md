# Test Automation Framework: Load, API and UI Testing

[![Tests](https://github.com/sanzc3-source/automation-framework-java-selenium/actions/workflows/tests.yml/badge.svg?branch=master)](https://github.com/sanzc3-source/automation-framework-java-selenium/actions/workflows/tests.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![JMeter 5.6.3](https://img.shields.io/badge/JMeter-5.6.3-red)
![Selenium 4.49](https://img.shields.io/badge/Selenium-4.49-green)
![Cucumber 7](https://img.shields.io/badge/Cucumber-7-brightgreen)

One repository that covers **performance testing with JMeter** and **functional testing with Cucumber** (API and UI) against the same online shop, with AI analysis of the load test results. Everything runs locally in Docker.

**Contents:** [Architecture](#architecture) | [Load testing](#load-testing) | [AI analysis](#ai-analysis-of-the-results) | [API tests](#api-tests) | [UI tests](#ui-tests) | [CI/CD](#cicd) | [Run it](#run-it)

## At a glance

| Area | What is covered | Result |
|---|---|---|
| Load | Smoke, baseline, cart load, stress, spike | Passes at 50 users, breaks the p95 limit at 500 |
| Performance gate | Jenkins fails the build if p95 or errors are too high | p95 under 200 ms, errors under 1 percent |
| API | 5 scenarios: headers, access rules, pre-authorization | Run on every push |
| UI | 5 journeys plus 2 payment failure cases | Run on every push |

## Architecture

The system under test is [Toolshop](https://github.com/testsmith-io/practice-software-testing), a practice online shop, started from public Docker images.

```mermaid
flowchart LR
    subgraph tests [Test tools]
        J[JMeter]
        C[Cucumber and TestNG]
    end
    subgraph shop [Toolshop in Docker]
        W[nginx web server]
        A[Laravel API]
        D[(MariaDB)]
        U[Angular web page]
    end
    C -->|RestAssured| W
    C -->|Selenium and Chrome| U
    J -->|HTTP load| W
    U --> W
    W --> A
    A --> D
    classDef load fill:#ffedd5,stroke:#ea580c,color:#111
    classDef func fill:#dbeafe,stroke:#2563eb,color:#111
    classDef app fill:#dcfce7,stroke:#16a34a,color:#111
    class J load
    class C func
    class W,A,D,U app
```

## Load testing

### How a load test flows

```mermaid
flowchart LR
    subgraph user [Each virtual user repeats]
        direction LR
        B[GET /products] --> C[GET /products/id]
        C --> E[Buyers, 30 percent:<br/>create cart and add item]
        E --> G[Think time<br/>1 to 3 seconds]
    end
    user --> R[(results.jtl)]
    R --> H[HTML dashboard]
    R --> I{check.sh}
    I -->|within limits| P[PASS]
    I -->|over limits| X[FAIL]
    classDef step fill:#ffedd5,stroke:#ea580c,color:#111
    classDef ok fill:#dcfce7,stroke:#16a34a,color:#111
    classDef bad fill:#fee2e2,stroke:#dc2626,color:#111
    class B,C,E,G step
    class P ok
    class X bad
```

### Test plans

| File | Purpose |
|---|---|
| `perf/smoke.jmx` | One user, a few requests: is the setup working? |
| `perf/load.jmx` | Browsing only, used to set the baseline |
| `perf/cart.jmx` | Browsing plus carts, used for load, stress, spike and the Jenkins gate |

Users, ramp up, duration and buyer percentage are parameters, so one plan serves several kinds of test.

### How the benchmark was set

1. There was no existing requirement, so a **baseline** was measured first with 50 users browsing (p95 55 ms).
2. The **cart journey** was added at the same load (p95 47 ms).
3. The limit was then set at **p95 under 200 ms and errors under 1 percent**, leaving headroom above normal results.
4. Load was increased to 500 users, first gradually (**stress**) and then suddenly (**spike**).

### Results

| Run | Users | Ramp up | Requests | Errors | Median ms | p95 ms | p99 ms | Requests/s | Verdict |
|---|---|---|---|---|---|---|---|---|---|
| Browse baseline | 50 | 60 s | 8,161 | 0% | 26 | 55 | 129 | 22.8 | Pass |
| Cart load | 50 | 60 s | 8,122 | 0% | 26 | 47 | 78 | 22.7 | Pass |
| Stress | 500 | 5 min | 44,156 | 0% | 230 | 924 | 1612 | 122.7 | Fail (p95) |
| Spike | 500 | 10 s | 18,467 | 0% | 1010 | 1768 | 2464 | 153.6 | Fail (p95) |

In the stress run, throughput levelled off around 175 requests per second from about 400 users while response time kept climbing. No requests failed, but users would have felt the shop slow down.

**Limits of these results:** the shop and JMeter shared one laptop, each test ran once, and recovery after the spike was not tested. They show how to run and read a load test, not how a production system would perform. The dashboard calculates the Total row percentiles over the latest 20,000 samples by default, which affects the stress run. `perf/check.sh` uses every request.

<details>
<summary>Dashboard screenshots: baseline and cart load</summary>

![Baseline statistics](docs/screenshots/1-baseline-statistics.png)
![Cart load statistics](docs/screenshots/2-cart-statistics.png)
![Cart percentiles by request](docs/screenshots/3-cart-percentiles-by-request.png)
![Cart response time over time](docs/screenshots/4-cart-response-over-time.png)

</details>

<details>
<summary>Dashboard screenshots: stress and spike</summary>

![Stress statistics](docs/screenshots/5-stress-statistics.png)
![Stress response time over time](docs/screenshots/6-stress-response-times-over-time.png)
![Stress transactions per second](docs/screenshots/7-stress-transactions-per-second.png)
![Spike statistics](docs/screenshots/8-spike-statistics.png)

</details>

## AI analysis of the results

```mermaid
flowchart LR
    A[JMeter results] --> B[Summary table and limits]
    B --> C[AI report: verdicts, limits of the data, next test]
    C --> D[Human check against the numbers]
    classDef ai fill:#ede9fe,stroke:#7c3aed,color:#111
    class B,C,D ai
```

AI was used to turn the numbers into a plain English report with a suggested next test. It is a one-time manual step, not an automated integration, and it never decides pass or fail. The prompt, the report and how it was checked are in [docs/ai-verdict.md](docs/ai-verdict.md).

## API tests

Gherkin scenarios call the API through a client class, so steps never build requests themselves. There is no create, update or delete testing here: the focus is headers and access rules.

```mermaid
sequenceDiagram
    participant F as Feature file
    participant H as Before hook
    participant S as Step definitions
    participant C as ShopApiClient
    participant A as Shop API
    F->>H: scenario tagged preauth
    H->>A: POST /users/login
    A-->>H: access token
    F->>S: When I request a path
    S->>C: get(path, token)
    C->>A: GET with Authorization header
    A-->>S: status, headers, body
    S->>S: assert
```

| Scenario | Checks |
|---|---|
| Public product list | 200, JSON content type, cache headers, data present |
| Profile without a login | 401 (who are you?) |
| Customer on the admin user list | 403 (you are not allowed) |
| Unknown account | 401 and no token returned |
| Own profile | Pre-authorized request returns the right user |

![API headers](docs/screenshots/9-api-headers.png)

<details>
<summary>More API screenshots</summary>

![API access rules](docs/screenshots/10-api-access.png)
![API pre-authorization](docs/screenshots/11-api-preauth.png)

</details>

## UI tests

Page Object Model with explicit waits only. Scenarios that need a logged in user get a token from the API and place it in the browser, so only the login test uses the login screen.

```mermaid
flowchart LR
    F[Feature files] --> S[Step definitions]
    S --> P[Page objects]
    P --> B[Chrome in a Selenium container]
    B --> SHOP[Shop web page]
    H[Hooks: log in, open browser, screenshot on failure] -.-> B
    B -.payment check.-> M[WireMock fake payment service<br/>answers 402 or 503]
    classDef code fill:#dbeafe,stroke:#2563eb,color:#111
    classDef mock fill:#fef9c3,stroke:#ca8a04,color:#111
    classDef app fill:#dcfce7,stroke:#16a34a,color:#111
    class F,S,P,H code
    class M mock
    class B,SHOP app
```

| Journey | Tag |
|---|---|
| Search finds matching products | `@search` |
| Add a product to the cart | `@cart` |
| Buy a product from cart to confirmation | `@checkout @e2e` |
| Log in through the login screen | `@login` |
| Customer is kept out of the admin dashboard | `@access` |

**Payment failures:** the real shop cannot decline a card on demand, so WireMock stands in for the payment check only. For a declined card (402) and an unavailable service (503), the tests confirm the message is shown, no order is placed and the service was called once.

<details>
<summary>UI screenshots</summary>

![Search](docs/screenshots/12-ui-search.png)
![Cart, checkout and login](docs/screenshots/13-ui-cart-checkout-login.png)
![Admin access](docs/screenshots/14-ui-access.png)
![Payment failures](docs/screenshots/15-wiremock-payment-failures.png)

</details>

### Tags

| Tag | Runs |
|---|---|
| `@regression` | All 12 tests |
| `@api` | API tests |
| `@ui` | UI tests, including payment failures |
| `@mock` | Payment failures only |
| `@preauth` | Logs in before the scenario starts |

## CI/CD

GitHub Actions gives functional feedback on every push and pull request. Jenkins adds the load test gate on a dedicated machine, because shared cloud runners give unstable response times.

### GitHub Actions

```mermaid
flowchart LR
    A[Push or pull request] --> B[Start the shop]
    B --> C[Run 12 Cucumber tests]
    C --> D[Save the report]
    D --> E[Badge turns green or red]
    classDef gh fill:#dbeafe,stroke:#2563eb,color:#111
    class A,B,C,D,E gh
```

### Jenkins

```mermaid
flowchart TD
    A[Checkout] --> B[Docker check]
    B --> C[Start the shop with fresh data]
    C --> D[Functional tests]
    D --> E{Load test gate}
    E -->|pass| G[Build green]
    E -->|fail| R[Build red]
    G --> Z[Archive reports and clean up]
    R --> Z
    classDef stage fill:#ede9fe,stroke:#7c3aed,color:#111
    classDef ok fill:#dcfce7,stroke:#16a34a,color:#111
    classDef bad fill:#fee2e2,stroke:#dc2626,color:#111
    class A,B,C,D,E,Z stage
    class G ok
    class R bad
```

To set it up, create a Pipeline job, choose **Pipeline script from SCM**, point it at this repository and keep the script path `Jenkinsfile`. It is started by hand with these parameters:

| Parameter | Default | Meaning |
|---|---|---|
| `SUITE` | `@regression` | Which tag to run |
| `LOAD_TEST` | on | Run the load test after the functional tests |
| `LOAD_SECONDS` | 120 | Length of the load test |
| `P95_LIMIT_MS` | 200 | The build fails if p95 reaches this |

The run stops your local shop when it ends.

![Jenkins stages](docs/screenshots/18-jenkins-pipeline-stages.png)

<details>
<summary>Jenkins test and load gate results</summary>

![Functional tests](docs/screenshots/16-jenkins-functional-tests.png)
![Load test gate](docs/screenshots/17-jenkins-load-gate.png)

</details>

## Run it

You need Docker Desktop and a bash shell. Tested on an Intel Mac and on GitHub's Linux runners; not tested on Apple Silicon or Windows.

**1. Start the shop** (first run downloads the images and creates random local database passwords):

```bash
bash shop/start.sh
```

**2. Run the functional tests:**

```bash
mkdir -p artifacts perf/results && TAGS=@regression docker compose run --rm tests
```

The report is written to `artifacts/cucumber.html`. On Linux, run `chmod 777 artifacts perf/results` so the containers can write to them.

**3. Run a load test.** Build the JMeter image once:

```bash
docker build -t toolshop-jmeter:5.6.3 perf
```

Cart load test, about 6 minutes. Use new result names each time, the report folder must be empty. Use `perf/load.jmx` for the browsing baseline.

```bash
mkdir -p perf/results && docker run --rm --network toolshop_default -v "$PWD/perf:/home/jmeter/perf" toolshop-jmeter:5.6.3 -n -t perf/cart.jmx -l perf/results/cart.jtl -e -o perf/results/cart-report
```

Pass or fail check:

```bash
bash perf/check.sh perf/results/cart.jtl
```

For a stress test add `-Jusers=500 -Jrampup=300`. For a spike test add `-Jusers=500 -Jrampup=10 -Jduration=120`.

**4. Stop the shop:**

```bash
docker compose down && (cd shop && docker compose down)
```

Only load test systems you own or have permission to test. These plans point at the local shop.

## Tech stack

Java 17, Maven, Cucumber 7, TestNG, Selenium 4, RestAssured, WireMock, Apache JMeter, Docker Compose, Jenkins, GitHub Actions

## Project layout

```text
perf/       JMeter test plans, JMeter image, pass or fail check
shop/       Local shop: Docker Compose, web server settings, start script
src/test/   Features, steps, page objects, API client, hooks
docs/       AI analysis and screenshots
```

## Bug log

Problems found while building this, with cause and fix: [BUGS_FOUND.md](BUGS_FOUND.md).

## License

[MIT](LICENSE). It covers the code in this repository. Toolshop is a separate project with its own license; its code is not included here.

## Author

sanzc3-source
