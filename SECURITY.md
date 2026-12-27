# DachaMate Security Policy

DachaMate is an offline-first Android garden-management application. Security reports are welcome, particularly reports affecting local garden data, Android components, backup/restore, export, dependencies or the build and release pipeline.

## Supported release line

| Release | Security-fix policy |
|---|---|
| `1.0.x` | Security issues will be assessed and fixes considered while this release line is maintained. Support status and any end-of-support decision will be published here. |

Development snapshots, pull-request builds and unsigned APKs are not supported production releases.

## Report privately

**Do not publish exploit details, proof-of-concept code, affected user data or attack instructions in public GitHub issues, pull requests, discussions or social media.**

Use GitHub's private vulnerability reporting:

**[Report a vulnerability privately](https://github.com/ErTapanJatakia/DachaMate/security/advisories/new)**

If private vulnerability reporting is unavailable to you, contact the repository maintainer through the GitHub profile and request a private security-reporting channel. Do not attach secrets or personal garden data to a public issue.

### Helpful report details

Where safe and practical, include:

- A concise description and realistic impact.
- Affected release/version, commit, Android version and device model.
- Preconditions and reproducible steps.
- A minimal proof of concept that does not access another person's data.
- Relevant logs with tokens, identifiers and personal information removed.
- A suggested mitigation, if known.

Never include private signing keystores, passwords, access tokens, Tracer credentials, personal data or unredacted backups.

## Scope

Examples of in-scope security areas:

- App-private storage, local preferences and data isolation between gardens.
- Plant-photo handling and file-provider or URI exposure.
- JSON backup, restore, import and export validation.
- Android manifest declarations, exported components, receivers, widgets and permissions.
- Notification scheduling and boot/time-change handling.
- Tracer diagnostics configuration, data minimisation and third-party data boundaries.
- Dependency vulnerabilities, Gradle configuration, GitHub Actions, secret handling and release signing.
- APK integrity, certificate verification and supply-chain provenance.

DachaMate does not provide user accounts, a remote garden database or cloud synchronisation. Reports about external platforms are in scope only where a concrete DachaMate integration or data boundary is affected.

## Response and coordinated disclosure

The maintainer will review reports as soon as practical, validate the issue, determine affected versions and severity, and coordinate remediation and disclosure with the reporter. Please allow reasonable time for investigation and a fix before public disclosure. No fixed response or remediation SLA is promised.

The maintainer may request additional reproduction information, publish a security advisory when appropriate, and credit the reporter if the reporter wishes to be credited.

## Security hygiene

- Never commit signing keys, keystore files, passwords or service credentials.
- Do not place secrets in screenshots, test fixtures, logs or issue attachments.
- Use synthetic garden data when testing security-sensitive workflows.
- Keep reports focused on the minimum information needed to reproduce the issue.
