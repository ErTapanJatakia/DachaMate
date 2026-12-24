# Repository Security Baseline

## Controls maintained in this repository

- Dependabot weekly updates for Gradle dependencies and GitHub Actions.
- CodeQL static analysis for Kotlin/Java on pull requests, pushes to main, and a weekly schedule.
- Dependency Review on pull requests, failing when a newly introduced dependency has a High or Critical advisory.
- Gitleaks scans all reachable Git history on pull requests, main pushes, and weekly/manual runs, including merge commits and commits reachable from all fetched refs. Its CLI version is pinned in .github/security-tools/go.mod and updated by Dependabot.
- Two exact historical Gitleaks fingerprints for Android emulator cache identifiers containing the SDK marker are allowlisted in .gitleaksignore; no broad rule suppression is used.
- OpenSSF Scorecard scheduled supply-chain assessment, with SARIF results published to GitHub code scanning.
- Signed production release APKs receive GitHub artifact provenance attestations (SLSA build provenance) on trusted main-branch builds.
- Every external GitHub Action is pinned to a resolved full commit SHA, with a version comment so Dependabot can maintain the pin.
- Workflow permissions are explicitly scoped; security workflows use read-only repository access unless a specific write permission is required for security findings.
- Signing files and local credentials are excluded from Git by .gitignore. Production signing material must remain in GitHub Actions secrets and must never be exposed to pull-request jobs.

## Repository settings requiring administrator confirmation

**Audit finding (24 December 2026):** GitHub reports the main branch as unprotected and no repository rulesets were returned. Do not treat main as protected until the ruleset below is created and verified.

These are GitHub-side controls; workflow files cannot enable them. Confirm under Settings → Code security and analysis, Settings → Rules → Rulesets, and Settings → Actions.

1. Dependency graph: enabled. The Gradle dependency-submission workflow publishes a resolved graph on trusted main pushes and weekly.
2. Dependabot alerts: enabled.
3. Dependabot security updates: enabled.
4. Secret scanning: verify repository alerts are enabled. DachaMate is public, so GitHub's public-repository secret scanning features are available without a paid Advanced Security add-on.
5. Push protection: verify public-repository push protection is active. This blocks supported secrets before they are pushed.
6. Code scanning: enabled; review CodeQL and Scorecard findings under Security → Code scanning.
7. Private vulnerability reporting: enabled, so vulnerability reports can be submitted privately rather than in public issues.
8. Protect main with an active ruleset:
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
9. Actions settings:
   - Set default GITHUB_TOKEN permissions to read-only.
   - Require approval for workflows from outside collaborators and first-time contributors.
   - Restrict allowed actions to the required publishers where practical: actions/*, github/codeql-action, gradle/actions, ossf/scorecard-action, reactivecircus/android-emulator-runner.
   - Enforce full-length commit SHA pinning for actions if the policy is available.
   - Keep "Allow GitHub Actions to create and approve pull requests" disabled unless a future workflow explicitly needs it.
10. Review repository collaborators and remove stale access. Use least privilege.

## Operational cautions

- GitHub provides several security capabilities at no additional cost for public repositories, including CodeQL/code scanning, dependency review, secret scanning, and artifact attestations. Availability of enhanced or organization-only controls can differ; verify the actual controls in this repository's settings.
- Never add signing keys, keystore passwords, Tracer tokens, or other credentials to repository files, build logs, issue comments, or artifacts.
- Do not grant write-all permissions to CI workflows.
- Review dependency update PRs and CodeQL/Gitleaks alerts before merging.
- Re-run Android build and signing verification after security-workflow or build-workflow changes.
