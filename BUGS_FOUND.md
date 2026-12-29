# Bug Log

Problems found while building this framework, with the cause, the fix and how each was checked.

## Environment and containers

### 1. Web server image would not run on an Intel Mac
- **Symptom:** The shop's web server did not run on an Intel machine.
- **Cause:** The image in use was built for ARM only.
- **Fix:** Switched to an nginx image that supports Intel, pinned by digest.
- **Checked:** The shop starts on an Intel Mac and on GitHub's Linux runners.

### 2. Browser and library versions drifted apart silently
- **Symptom:** Tests passed although the Selenium library and the Selenium server were different versions.
- **Cause:** The two versions were set in separate places.
- **Fix:** Aligned both on 4.49.0 and pinned the browser image.
- **Checked:** The UI tests pass with matching versions.

### 3. Leftover container after a rename
- **Symptom:** A container with the old project name was still there.
- **Cause:** Renaming a Compose project does not remove what the old name created.
- **Fix:** Removed the orphaned container.
- **Checked:** Only the current project's containers remain.

## UI tests

### 4. The browser in Docker could not reach the shop
- **Symptom:** The shop's page calls its API at `localhost`, which inside the browser container means the container itself.
- **Fix:** Added a small `browser-bridge` proxy that shares the browser's network and forwards both addresses.
- **Checked:** UI tests pass inside Docker.

### 5. Address lookup overwrote typed fields
- **Symptom:** Checkout address values changed after the test had typed them.
- **Cause:** The shop looks up the address from the postal code and replaces the fields.
- **Fix:** The test waits for the lookup, then fills only the empty fields.
- **Checked:** The checkout journey passes.

### 6. Mixed wait styles
- **Symptom:** Found in review: implicit and explicit waits were both in use, which gives unpredictable timeouts.
- **Fix:** Explicit waits only, in one class.
- **Checked:** The UI suite passes.

### 7. Failure screenshots were not kept
- **Symptom:** The screenshot folder was not shared with the host computer.
- **Fix:** Screenshots are now written under `artifacts`, which is shared.

## Load testing

### 8. Dashboard totals only use part of a long run
- **Symptom:** The Total row percentiles do not cover every request on large runs.
- **Cause:** JMeter's dashboard calculates them over the latest 20,000 samples by default.
- **Fix:** The pass or fail check calculates p95 from every request in the results file.
- **Checked:** Noted next to the published results.

## CI/CD

### 9. Jenkins started the shop under the wrong name
- **Symptom:** `port is already allocated` on 4200, and the pipeline stopped.
- **Cause:** The pipeline's `COMPOSE_PROJECT_NAME` also applied to the shop, so it became a second copy.
- **Fix:** The shop is started with its own project name.
- **Checked:** The next build started the shop and passed all 12 tests.

### 10. A slow download site broke the pipeline
- **Symptom:** The load test stage failed with `DeadlineExceeded` while fetching JMeter.
- **Cause:** The image was rebuilt on every run, which contacts the download site each time.
- **Fix:** The image is built only if it does not exist. After changing `perf/Dockerfile`, rebuild it by hand.
- **Checked:** The following builds passed.

## Found in the first version of the framework

This code has since been replaced. Kept as history.

| Problem | Fix |
|---|---|
| A public API rejected automated requests with 403 | Replaced the calls with WireMock |
| Wrong Jackson annotations version stopped WireMock | Corrected the version |
| Pinned HttpClient versions broke WireMock | Removed the pins |
| Data tables converted to the wrong type | Read them as key and value pairs |
| Step text too specific to reuse | Made the step take parameters |
| Reports written to a folder nothing read | Wrote them to `artifacts` |
| Firefox option started a Chrome container | Corrected the image name |
