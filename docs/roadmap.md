# Development roadmap

This roadmap is incremental. Completion of an earlier phase does not imply that a flashable operating system exists.

## Phase 0 — Foundation
- [x] Establish repository and project principles.
- [x] Record initial AOSP-based architecture.
- [x] Draft LCP 1.0 package specification.
- [x] Record security and licensing baseline.
- [ ] Review architecture and threat model.
- [ ] Define API/IPC versioning conventions.

## Phase 1 — Lumen Installer (read-only prototype)
- [ ] Kotlin Android application skeleton.
- [ ] Guided and advanced user flows.
- [ ] Read-only device and ABI diagnostics.
- [ ] Storage Access Framework integration for SD/internal storage.
- [ ] LCP manifest parser and schema validation.
- [ ] SHA-256 inventory validation.
- [ ] Test-key signature verification.
- [ ] Device compatibility report export.
- [ ] Unit tests and GitHub Actions APK build.

**Out of scope:** partition writes, bootloader unlocking, rooting, OS flashing, and privileged installs.

## Phase 2 — Essential service contracts
- [ ] Lumen Identity design and local profile model.
- [ ] Lumen Security trust and audit model.
- [ ] Core Daemon lifecycle/state contract.
- [ ] Binder/AIDL interface definitions.
- [ ] Process isolation and SELinux policy design.

## Phase 3 — Store
- [ ] Catalog metadata and provenance.
- [ ] Publisher trust and revocation.
- [ ] Permission and change summaries.
- [ ] User-authorized Android app installation.
- [ ] Update history and rollback policy where supported.

## Phase 4 — Optional compatibility modules
- [ ] Select one adapter domain at a time.
- [ ] Define compatibility tests and limitations.
- [ ] Keep optional adapters isolated and removable.
- [ ] Do not bypass app licensing or platform integrity.

## Phase 5 — AOSP integration
- [ ] Select a supported development target.
- [ ] Obtain and inventory required source/vendor components.
- [ ] Integrate services with minimal privileges.
- [ ] Build and test on suitable compute infrastructure.
- [ ] Validate boot, recovery, updates, security, and rollback.

## Phase 6 — Device expansion
- [ ] Add reviewed phone profiles.
- [ ] Add TV interface and remote-control profile.
- [ ] Add individual TV box profiles only after boot-chain and partition research.
- [ ] Publish reproducible test evidence and recovery instructions.
