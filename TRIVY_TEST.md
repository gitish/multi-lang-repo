# Trivy Test Fixtures

This branch contains deliberately vulnerable test fixtures for verifying security scanning and automated remediation.

- **Critical dependency fixture:** `lodash@4.17.20` contains known critical/remote-code-execution and prototype-pollution findings in vulnerable versions.
- **Major source fixture:** `index.js` constructs and executes a shell command with user-controlled input, creating a command-injection test case.

## Intended use

Run scans without deploying or exposing the application:

```sh
trivy fs --security-checks vuln,secret,config .
trivy fs --scanners vuln,misconfig,secret .
```

For Trivy version 0.50 or newer:

```sh
trivy fs --scanners vuln,misconfig,secret .
trivy config .
```

Do not run the application with untrusted input. Remediation should pin a patched lodash release and replace shell command construction with safe argument handling or remove the diagnostic command.
