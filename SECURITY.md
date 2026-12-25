# Security Policy

DachaMate is an offline-first Android application. Security reports are welcome and should be handled responsibly.

## Supported versions

| Version | Security fixes |
| --- | --- |
| 1.0.x | Supported while this release line is maintained |

## Reporting a vulnerability

**Please do not report exploitable vulnerabilities in public GitHub issues, pull requests, discussions, or social media.**

Use GitHub's private vulnerability reporting for this repository:

https://github.com/ErTapanJatakia/DachaMate/security/advisories/new

Include, where possible:
- A concise description and potential impact.
- Affected version, commit, Android version and device details.
- Reproduction steps or a minimal proof of concept.
- Any suggested mitigation.

Do not include real user data, private signing material, passwords, access tokens, or other secrets in a report.

## Response and disclosure

The maintainer will acknowledge reports as soon as practical, assess severity and affected versions, coordinate a fix, and agree on a responsible disclosure timeline with the reporter. Please allow time for remediation before public disclosure.

## Scope

Relevant areas include local data storage and backup/restore, file import/export, Android component exposure, permissions, cryptographic or signing configuration, dependency vulnerabilities, CI/CD workflows, and accidental credential disclosure.

DachaMate does not provide cloud accounts or synchronisation. Reports about third-party services should identify the integration and the boundary at which the issue affects DachaMate.
