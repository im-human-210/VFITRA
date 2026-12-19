# Security Policy

## Supported versions

| Version | Supported |
|---|---|
| 1.0.x | Yes |
| Older or modified builds | No |

## Reporting a vulnerability

Please do not report security problems in a public issue.

1. Open a private report through [GitHub Security Advisories](https://github.com/im-human-210/VFITRA/security/advisories/new).
2. Describe the affected version, Android version, device (if relevant), impact and clear steps to reproduce.
3. Remove personal health data, account details, keystore files, passwords and tokens from logs or screenshots before you attach them.

If private reporting is unavailable, open a normal issue that only asks the maintainer for a private contact channel. Do not include vulnerability details in that issue.

## What to expect

This is a free community project maintained on a best-effort basis. Reports are reviewed as time allows. Confirmed problems are fixed in a new release and described in the changelog when it is safe to do so.

## Scope

VFITRA is offline and keeps user data in local app storage. Reports about data leaks, unintended network access, unsafe exported components, backup exposure, signing problems or dependency vulnerabilities are in scope.

General fitness questions, meal suggestions and device-specific reminder delays are not security issues. Use the normal issue templates for those.

## Safe development practices

- Never commit keystores, `keystore.properties`, passwords, tokens or local machine files. They are listed in `.gitignore`.
- Do not add the `INTERNET` permission, analytics, ads or tracking SDKs without a public design discussion and a privacy policy update.
- Keep dependencies current and review Dependabot alerts if they are enabled on your fork.
- Release builds should be signed with the project's private release key and verified before upload.
