# Repository Security Baseline

## Controls maintained in this repository

- Dependabot weekly updates for Gradle dependencies and GitHub Actions.
- CodeQL static analysis for Kotlin/Java on pull requests, pushes to main, and a weekly schedule.
- Dependency Review on pull requests, failing when a newly introduced dependency has a High or Critical advisory.
- Gitleaks scans all reachable Git history on pull requests, main pushes, and weekly/manual runs, including merge commits and commits reachable from all fetched refs. Its CLI version is pinned in tools/gitleaks/go.mod and updated by Dependabot.
- Two exact historical Gitleaks fingerprints for Android emulator cache identifiers containing the SDK marker are allowlisted in .gitleaksignore; no broad rule suppression is used.
- OpenSSF Scorecard scheduled supply-chain assessment, with SARIF results published to GitHub code scanning.
- Detekt 2.0.0-alpha.8 Kotlin static analysis, initially non-blocking while the project's baseline is triaged.
- MobSF v4.7.1 local-container static APK analysis. The unsigned analysis APK is processed on the GitHub-hosted runner; no MobSF cloud service or production signing credentials are used.
- CycloneDX Gradle plugin 3.6.1 generates the production APK SBOM from the resolved `releaseRuntimeClasspath` only; build, debug, unit-test and instrumentation-test dependencies are not misrepresented as shipped application components. One-time Gradle dependencyInsight review confirmed that the 21 matches from the earlier all-configuration SBOM did not resolve into either `releaseRuntimeClasspath` or `debugRuntimeClasspath`; the Guava query matched only `com.google.guava:listenablefuture:1.0`, not the vulnerable `com.google.guava:guava` module. The workflow requires non-empty library components and fails on unresolved dependencies before OSV Scanner v2.8.1 and Grype v0.124.0 scan the resulting CycloneDX JSON. Scanner reports are retained as workflow artifacts; vulnerability matches are report-only until reviewed and baselined, while scanner execution or SBOM-generation failures fail the job.
- Signed production release APKs receive GitHub artifact provenance attestations (SLSA build provenance) on trusted main-branch builds.
- Every external GitHub Action is pinned to a resolved full commit SHA, with a version comment so Dependabot can maintain the pin.
- Workflow permissions are explicitly scoped; security workflows use read-only repository access unless a specific write permission is required for security findings.
- Signing files and local credentials are excluded from Git by .gitignore. Production signing material must remain in GitHub Actions secrets and must never be exposed to pull-request jobs.

## Repository settings requiring administrator confirmation

**Audit finding (24 December 2026):** GitHub reports the main branch as unprotected and no repository rulesets were returned. Do not treat main as protected until the ruleset below is created and verified.

These are GitHub-side controls; workflow files cannot enable them. Confirm under Settings → Code security and analysis, Settings → Rules → Rulesets, and Settings → Actions.

1. Dependency graph: explicitly enable it. Dependabot alerts and Dependency Review depend on this graph. The Gradle dependency-submission workflow publishes a resolved graph on trusted main pushes and weekly; GitHub also exposes an SPDX-compatible SBOM export from the dependency graph.
2. Dependabot alerts: explicitly enable. GitHub documents that these are not enabled by default, even for public repositories.
3. Dependabot security updates: enable so vulnerable dependency alerts can generate remediation PRs.
4. Secret scanning alerts: available at no cost for public repositories; verify user alerts are enabled in Advanced Security. GitHub automatically scans public repositories, but the repository alert setting should still be confirmed.
5. Push protection: verify repository push protection is active. GitHub's personal push protection for users is on by default, but the repository-level control should be checked as well.
6. Code scanning: available at no cost for public repositories. The CodeQL workflow in this PR performs Kotlin/Java analysis; review CodeQL and Scorecard findings under Security → Code scanning.
7. Dependency Review: available for public repositories when the dependency graph is enabled; the PR workflow is already configured.
8. Private vulnerability reporting: enable it so vulnerability reports can be submitted privately rather than in public issues.
9. Protect main with an active ruleset:
   - Target branch: main.
   - Require a pull request before merging.
   - Require one approval only if an independent trusted reviewer is available; for a solo-maintained repository, do not configure an approval count that makes merges impossible.
   - Require these status checks after their first successful runs:
     - Analyze Kotlin and Java
     - Review dependency changes
     - Scan changed commits and full history
   - Do not require Build DachaMate unless its pull-request path filter is changed to run for every PR; otherwise documentation-only PRs can remain blocked by a missing check.
   - Block force pushes and branch deletion.
   - Do not allow bypass for routine changes; retain an emergency administrator bypass only if operationally necessary.
10. Actions settings:
   - Set default GITHUB_TOKEN permissions to read-only.
   - Require approval for workflows from outside collaborators and first-time contributors.
   - Restrict allowed actions to this repository's exact publishers: actions/checkout, actions/setup-java, actions/setup-go, actions/cache, actions/upload-artifact, actions/download-artifact, actions/dependency-review-action, actions/attest, github/codeql-action, gradle/actions, ossf/scorecard-action, reactivecircus/android-emulator-runner. The additional scanner jobs use version-pinned CLI/container releases rather than introducing additional GitHub Actions publishers.
   - Enforce full-length commit SHA pinning for actions if the policy is available.
   - Keep "Allow GitHub Actions to create and approve pull requests" disabled unless a future workflow explicitly needs it.
11. Review repository collaborators and remove stale access. Use least privilege.

## Operational cautions

- GitHub provides several security capabilities at no additional cost for public repositories, including CodeQL/code scanning, dependency review, secret scanning, and artifact attestations. Availability of enhanced or organization-only controls can differ; verify the actual controls in this repository's settings.
- Never add signing keys, keystore passwords, Tracer tokens, or other credentials to repository files, build logs, issue comments, or artifacts.
- Do not grant write-all permissions to CI workflows.
- Review dependency update PRs and CodeQL/Gitleaks alerts before merging.
- Re-run Android build and signing verification after security-workflow or build-workflow changes.

## Initial Android APK scanner triage

**MobSF v4.7.1 baseline (unsigned PR analysis APK, 24 December 2026):**

- The scan completed locally in the GitHub-hosted runner and detected no privacy trackers.
- The unsigned pull-request APK predictably has no signing certificate. This is not a release-signing failure; the trusted Android build workflow independently verifies the configured release certificate when signing secrets are available.
- MobSF flagged the AppWidget receiver as exported without an explicit permission. The receiver now declares `android.permission.BIND_APPWIDGET`; the next scanner run must confirm the finding is cleared.
- MobSF flagged the Android 8.0 minimum SDK. The app currently retains API 26 compatibility; do not raise minSdk solely to silence a scanner heuristic without a product compatibility decision.
- The AndroidX ProfileInstaller receiver is library-managed and protected by the platform `android.permission.DUMP`; review again if the AndroidX dependency changes.
- The merged APK includes Internet/network-state permissions associated with the Tracer diagnostics integration. Keep diagnostics collection constrained to the configured release behavior; do not add application-data synchronization or user-content upload.
- MobSF's generic hardcoded-secret heuristic detected the all-zero disabled-Tracer placeholder and opaque SDK strings. The all-zero value is an inert non-credential used only when Tracer is disabled for local/PR builds; never replace it with a real credential in a PR build.
- MobSF reported temporary-file usage in the garden export staging helper. The helper writes a private staged snapshot under an app-provided directory and deletes the staged file on write failure; retain explicit cleanup after successful document-provider handoff and keep this path covered by export lifecycle tests.

Treat this scan as a baseline for triage, not a certification. Re-scan the current commit and review the full report after each security-relevant manifest or dependency change.
