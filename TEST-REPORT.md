# Xcrate 0.2.1 test report

Target: Paper 1.21.11 / Java 21  
Report date: 2026-12-21

## Passed in this environment

- Java runtime detected: OpenJDK 21.0.12.
- `scripts/test-odds.sh`: `RewardOddsSelfTest` passed 18 checks.
- Seeded distribution smoke test: 200,000 rolls passed the expected 4%, 76%, and 20% no-reward frequency tolerances.
- Added edge-case checks for exact 100%, totals above 100% (including a tiny excess), negative/NaN/infinite chances, null input, and invalid roll boundaries.
- `plugin.yml` and `config.yml` parsed as valid YAML; the plugin name, main class, API version, command, and crate section were checked.
- Archive source layout inspected: main Java, test Java, and resource files are present in their standard Gradle locations.

## Not run / not certified

- Full Gradle build and Paper API compilation were **not run**. Gradle is not installed in this execution environment, and outbound DNS/network access is unavailable to download Gradle or Paper API dependencies.
- No JAR was generated or claimed as built.
- Plugin startup, GUI interactions, item metadata serialization round-trip, key/block interactions, animation timing, and ItemsAdder behavior were not tested on a live Paper 1.21.11 server.

The Gradle build now explicitly declares `src/main/java`, `src/main/resources`, and `src/test/java`; it fails with a clear missing-source message before compilation if the required files are absent. `verifyOdds` waits for `testClasses` and verifies that the self-test class file exists before invoking it.
