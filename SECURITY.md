# Security Policy

## Supported versions

AndroidCleanStarter is currently maintained on the `main` branch. Before the first tagged release, security fixes are applied there only.

| Version | Supported |
| --- | --- |
| `main` | Yes |
| Older snapshots/forks | No |

## Reporting a vulnerability

Please do not open a public issue for a suspected vulnerability.

Use GitHub’s private vulnerability reporting/security advisory feature when available. Otherwise, contact the repository maintainer privately through the contact method shown on the repository profile.

Include:

- A description of the issue and potential impact.
- Affected files, versions, or configurations.
- Reproduction steps or a minimal proof of concept.
- Any known mitigations.

You should receive an acknowledgement within seven days. Maintainers will investigate, coordinate a fix, and disclose the issue responsibly. Please allow reasonable time for remediation before public discussion.

## Scope notes

The included API is fake and contains no production credentials or transport security. Downstream apps are responsible for secure endpoint configuration, certificate policy, secret management, data classification, backup rules, and platform security reviews.
