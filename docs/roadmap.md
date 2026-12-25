# Lumen OS development roadmap

This roadmap distinguishes Android diagnostic tools from operating-system and kernel work. A successful Installer APK does not imply a bootable OS.

## Phase 0 — Project foundation
- [x] Establish open-source, privacy-first project principles.
- [x] Draft LCP 1.0 package specification.
- [x] Record package integrity and security baseline.
- [x] Establish GitHub as the primary build workflow.
- [x] Set the Samsung Galaxy J1 Ace SM-J110M as the first official device target.
- [ ] Freeze microkernel goals, threat model, capability model, and IPC principles.
- [ ] Compare candidate microkernel architectures and document the trade-offs.
- [ ] Define stable Core service contracts and versioning.
- [ ] Define the portable user-space ABI without freezing it prematurely.

## Phase 1 — Lumen Installer (read-only Android prototype)
- [ ] Build and test on Android 5.1.1/API 22.
- [ ] Read-only device and ABI diagnostics.
- [ ] SD-card selection and directory inspection.
- [ ] LCP manifest/schema validation.
- [ ] Archive safety and SHA-256 inventory verification.
- [ ] Publisher signature verification after trust format is finalized.
- [ ] Compare device report with reviewed device profiles.
- [ ] Export a diagnostic and compatibility report.
- [ ] GitHub Actions unit tests and APK artifact.
- [ ] Confirm APK installation and operation on the physical J1 Ace.

**Out of scope:** partition writes, bootloader unlocking, rooting, recovery replacement, OS flashing, and privileged installation.

## Phase 2 — J1 Ace hardware feasibility
- [ ] Capture complete read-only diagnostics from the actual SM-J110M.
- [ ] Confirm SoC, CPU architecture, board identifiers, storage, and peripherals.
- [ ] Research boot ROM, bootloader state, recovery, and partition map.
- [ ] Identify kernel source availability and licensing.
- [ ] Inventory vendor firmware and driver dependencies.
- [ ] Determine whether a microkernel can boot directly or requires an initial device-specific bootstrap/compatibility strategy.
- [ ] Document a safe recovery method before any write-capable experiment.

## Phase 3 — Lumen Microkernel prototype
- [ ] Select architecture after the feasibility study.
- [ ] Implement minimal boot, memory isolation, scheduler, IPC, and capability enforcement.
- [ ] Add host/emulator tests before device bring-up.
- [ ] Define user-space driver/server contracts.
- [ ] Add serial/debug diagnostics and fault isolation.
- [ ] Measure kernel footprint and service overhead.

## Phase 4 — Portable Lumen Core
- [ ] Core service lifecycle and health contract.
- [ ] Local Identity and credential model.
- [ ] Security, trust, and audit model.
- [ ] Package manager and signed update metadata.
- [ ] Filesystem, storage, networking, and device-service contracts.
- [ ] Optional services start on demand and remain removable.
- [ ] No mandatory Google service or account dependency.

## Phase 5 — Device Support and Installer evolution
- [ ] Create reviewed BSP/device profiles.
- [ ] Add hardware-specific drivers and firmware with license tracking.
- [ ] Validate microSD package staging and recovery resources.
- [ ] Implement a write-capable updater only after boot, signature, compatibility, and recovery paths are proven for one exact model.
- [ ] Keep all unsupported devices in diagnostic-only mode.

## Phase 6 — Interfaces and application compatibility
- [ ] Lightweight phone shell.
- [ ] Separate TV/remote-control interaction profile.
- [ ] Optional application/runtime compatibility layer.
- [ ] Optional third-party service adapters, isolated and nonessential.
- [ ] No claim of universal GMS or Android app compatibility.

## Phase 7 — Device expansion
- [ ] Add devices only after hardware inventory and boot-chain review.
- [ ] Reuse portable Core contracts; do not reuse incompatible firmware or images.
- [ ] Validate each model independently.
- [ ] Publish reproducible test evidence, known limitations, and recovery instructions.
