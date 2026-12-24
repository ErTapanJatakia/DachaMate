# Repository Security Baseline

## Controls maintained in this repository

- Dependabot weekly updates for Gradle dependencies and GitHub Actions.
- CodeQL static analysis for Kotlin/Java on pull requests, pushes to main, and a weekly schedule.
- Dependency Review on pull requests, failing when a newly introduced dependency has a High or Critical advisory.
- Gitleaks scans all reachable Git history on pull requests, main pushes, and weekly/manual runs, including merge commits and commits reachable from all fetched refs.
- OpenSSF Scorecard scheduled supply-chain assessment, with SARIF results published to GitHub code scanning.
- Signed production release APKs receive GitHub artifact provenance attestations (SLSA build provenance) on trusted main-branch builds.
- Every external GitHub Action is pinned to a resolved full commit SHA, with a version comment so Dependabot can maintain the pin.
- Workflow permissions are explicitly scoped; security workflows use read-only repository access unless a specific write permission is required for security findings.
- Signing files and local credentials are excluded from Git by .gitignore. Production signing material must remain in GitHub Actions secrets and must never be exposed to pull-request jobs.

## Required GitHub repository settings

These are GitHub-side controls and must be enabled by an administrator. Confirm under Settings → Code security and analysis and Settings → Rules → Rulesets:

1. Dependency graph: enabled.
2. Dependabot alerts: enabled.
3. Dependabot security updates: enabled.
4. Secret scanning: enabled.
5. Push protection: enabled.
6. Code scanning: enabled; review CodeQL and Scorecard findings under Security → Code scanning.
7. Private vulnerability reporting: enabled.
8. Protect main with a ruleset:
   - Require a pull request before merging.
   - Require at least one approval if another trusted reviewer is available; otherwise retain owner review and do not pretend this is independent review.
   - Require the Analyze Kotlin and Java CodeQL check and Review dependency changes check after their first successful runs.
   - Block force pushes and branch deletion.
   - Do not allow bypass for routine changes; retain an emergency administrator bypass only if operationally necessary.
9. Actions settings:
   - Set default GITHUB_TOKEN permissions to read-only.
   - Require approval for workflows from outside collaborators.
   - Restrict actions to GitHub-authored actions and verified creators where practical; allow the actions used by this repository.
   - Enable approval for first-time contributors.
10. Review repository collaborators and remove stale access. Use least privilege.

## Operational cautions

- Native secret scanning and push protection availability depends on GitHub plan and repository eligibility. Verify the actual controls in repository settings; a workflow scan is an additional layer, not a replacement for GitHub's native secret scanning.
- Never add signing keys, keystore passwords, Tracer tokens, or other credentials to repository files, build logs, issue comments, or artifacts.
- Do not grant write-all permissions to CI workflows.
- Review dependency update PRs and CodeQL/Gitleaks alerts before merging.
- Re-run Android build and signing verification after security-workflow or build-workflow changes.
