# Example – Automated test pipeline (no live Jenkins)

## Goal
See how the existing PTS suites fit a **repeatable pipeline**: choose a suite, run it outside the IDE, publish Surefire XML + `target/artifacts`, and refuse a green result when reports are missing or tests fail.

This week’s presentation describes Jenkins. This repo ships an **example `Jenkinsfile`** plus a **local runner** so you can practice the same rules without a Jenkins server.

---

## What was added

| Path | Role |
|------|------|
| `Jenkinsfile` | Example declarative pipeline (API stage + always publish JUnit/artifacts). |
| `scripts/pipeline-local.sh` | Same stages on your machine: env → Maven → copy reports → decide. |
| `pom.xml` profiles `suite-api`, `suite-gui`, `suite-mobile`, `suite-demo-fail` | Select which tests a pipeline stage runs. |
| `src/test/java/sk/testlab/api/ApiPipelineDemoFailTest.java` | Intentional failing test for a documented red run. |

Course rules from the slides, mirrored here:

1. Keep Maven’s non-zero exit code (do not hide failures).
2. Publish reports even when tests fail.
3. Empty / missing Surefire XML is **not** success.
4. Config and secrets stay out of Git (`config/test.properties`, env `TEST_API_KEY`).

---

## 1. Prerequisites

- Java 21+, Maven on `PATH`
- TestLab Shop backend running (same as previous weeks)
- `config/test.properties` filled (from `config/test.example.properties`)
- Prefer `fixtures.mode=api` and a real `TEST_API_KEY` / `test.api.key` for API runs

Optional CI-like env overrides (same keys `TestConfig` already reads):

```bash
export HEADLESS=true
export ALLOW_HTTP=true
export FIXTURES_MODE=api
export TEST_API_KEY='your-32+-char-key'
export BASE_URL='http://127.0.0.1:8080/'
```

---

## 2. Green run (API suite)

```bash
chmod +x scripts/pipeline-local.sh
./scripts/pipeline-local.sh api
```

Or plain Maven:

```bash
mvn -B -Psuite-api clean test
```

Expect:

- Maven exit code `0`
- `target/surefire-reports/TEST-*.xml`
- API evidence under `target/artifacts/`
- Local copy under `pipeline-out/` (summary + reports)

Open one Surefire XML and one `run.properties` folder. Check that a stranger could see **what ran** and **how to repeat it**.

---

## 3. Red run (must not be approved)

```bash
./scripts/pipeline-local.sh demo-fail
```

Expect:

- Maven non-zero exit
- Surefire XML still published under `pipeline-out/surefire-reports/`
- Script ends with an error (pipeline not approved)

That is the slide rule: a green icon only counts when you know what actually executed and assertions held.

---

## 4. Optional GUI stage

Needs a browser on the agent/machine:

```bash
./scripts/pipeline-local.sh gui
# or
mvn -B -Psuite-gui test
```

Mobile stays a separate profile (`suite-mobile`) because it needs Appium + a device; leave it out of the default API pipeline.

---

## 5. How this maps to Jenkins

Read `Jenkinsfile`. Locally you already practiced the same contract:

| Jenkins idea | Local equivalent |
|--------------|------------------|
| `stage('API suite')` + `mvn … test` | `./scripts/pipeline-local.sh api` |
| `junit … allowEmptyResults: false` | script refuses zero `TEST-*.xml` |
| `archiveArtifacts 'target/artifacts/**/*'` | copy into `pipeline-out/artifacts/` |
| `post { always { … } }` | publish runs even when Maven failed |
| Credentials / env | `TEST_API_KEY`, not committed properties |

You do **not** need to install Jenkins for this example. If you later have an agent, the committed `Jenkinsfile` is the starting point.
