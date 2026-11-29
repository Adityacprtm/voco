# Contributing to Voco

Thank you for your interest in contributing to **Voco**!

## Development Setup

### Android App (`app/`)
- **Requirements:** JDK 17, Android SDK 37 (`compileSdk 37`, `targetSdk 36`, `minSdk 26`), and Gradle `9.3.1` (or Android Studio).
- Run unit tests and verify a debug build before opening a pull request:
  ```bash
  gradle testDebugUnitTest
  gradle assembleDebug
  ```

### Landing Website (`web/`)
- **Requirements:** Node.js 22+ and `pnpm`.
- Run type/Astro checks and verify the production build:
  ```bash
  cd web
  pnpm install
  pnpm check
  pnpm build
  ```

## Pull Request Guidelines

1. **Keep changes focused:** One logical change or fix per PR. Avoid unrelated refactors or formatting churn.
2. **Use Conventional Commits:** e.g., `feat(cast): ...`, `fix(scheduler): ...`, `docs: ...`, `chore(web): ...`.
3. **Add or update tests:** Include unit tests under `app/src/test/` for domain, data, or scheduler behavior changes.
4. **Verify CI checks:** Ensure Android unit tests / debug build (for `app/` changes) and `pnpm check && pnpm build` (for `web/` changes) pass locally.

## Reporting Bugs & Suggesting Features

- Open a [Bug Report](https://github.com/Adityacprtm/voco/issues/new?template=bug_report.yml) or [Feature Request](https://github.com/Adityacprtm/voco/issues/new?template=feature_request.yml).
- For security vulnerabilities, **do not** open a public issue — please follow [SECURITY.md](SECURITY.md).
