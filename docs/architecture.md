# Lumen OS architecture

**Status:** agreed design direction; implementation and hardware feasibility remain unproven.

## 1. Architectural direction

Lumen is intended to become an independent operating system built around a **Lumen microkernel**, not merely a branded Android/AOSP layer. The microkernel is a long-term engineering target. This repository currently contains an Android Installer prototype and specifications only; it does not contain a bootable kernel or operating system.

The initial Android 15/AOSP decision is retained as historical context and as a possible source of application/API compatibility knowledge, not as a requirement that the Lumen kernel be Linux or that Google services be present. Android application compatibility is optional and must be isolated from the core OS.

The first official device target is Samsung Galaxy J1 Ace SM-J110M. Its reported stock baseline is Android 5.1.1/API 22, 1 GB RAM, 4.3-inch 480 × 800 AMOLED display, and 32 GB microSD. These are starting observations, not a verified board-support package. The exact SoC, CPU architecture, board identifiers, boot chain, partition map, firmware, kernel sources, and driver availability must be established from device diagnostics and primary technical evidence.

## 2. Microkernel principles

The trusted kernel should remain deliberately small. Candidate responsibilities:

- Thread scheduling and context switching.
- Virtual address spaces and memory protection.
- Capability-based access control.
- Inter-process communication (IPC).
- Interrupt and exception dispatch.
- Minimal boot and hardware primitives.

The following should run as isolated user-space servers or drivers wherever practical:

- Filesystems and storage services.
- SD/MMC, USB, display, touch, audio, camera, and radio drivers.
- Networking and protocol stacks.
- Device discovery and power management.
- Local identity, package management, updates, notifications, and user interface.

No specific microkernel implementation, CPU ABI, or driver framework is declared production-ready yet. Those choices require a documented comparison, threat model, and hardware feasibility study before the kernel ABI is frozen.

## 3. Portable system layers

| Layer | Responsibility | Portability rule |
|---|---|---|
| Lumen Microkernel | Scheduling, memory isolation, capabilities, IPC, interrupts | Hardware-dependent kernel port; stable documented user ABI |
| Lumen Core | Service lifecycle, identity, security policy, package/update contracts | Device-independent wherever possible |
| Lumen Runtime | Application/runtime APIs and optional compatibility environments | Optional; must not be required for boot |
| Device Support / BSP | Drivers, firmware references, boot integration, hardware configuration | Explicit per-model and per-board packages |
| Lumen Shell | Phone, tablet, and TV interaction surfaces | UI profile over shared system services |
| Lumen Installer | Read-only device detection, SD inspection, package verification, diagnostics | Android 5.1/API 22-compatible diagnostic app first |

A new device should reuse the portable Core and compatible service contracts, while receiving a separate reviewed BSP/device profile. A device profile is not proof that a device can boot Lumen.

## 4. Independence from Google

The operating system must not require Google accounts, Google Play Services, Firebase, Google push, or proprietary Google APIs for boot, local accounts, core settings, package installation, or updates.

Lumen will provide its own local identity, package trust, update metadata, notification transport, and service APIs. Optional third-party compatibility adapters may be considered individually, but must be removable, disclosed, and unable to become mandatory dependencies of the core.

No promise of universal Android/GMS application compatibility is made. Apps that require proprietary Google services, Play Integrity, Firebase behavior, or proprietary licensing endpoints may not work. Lumen must not falsify integrity results or bypass licensing/access controls.

## 5. Resource goals

The first hardware target has only 1 GB RAM, so resource use is a design constraint rather than a later optimization:

- Keep the kernel resident footprint and privileged code small.
- Avoid permanent background daemons unless essential.
- Start optional services on demand and stop them when idle.
- Prefer event-driven IPC over polling.
- Keep the base image modular and omit unused drivers and apps.
- Avoid bundled ads, telemetry, and cross-app tracking.
- Measure boot time, idle RAM, storage footprint, wakeups, CPU use, and battery impact on real hardware.

No numerical performance target should be advertised until a reproducible baseline is measured on the J1 Ace.

## 6. Security model

- Use least privilege and capability-based access for kernel objects and services.
- Isolate drivers and high-risk parsers from the kernel where practical.
- Authenticate boot stages and system updates where the hardware root of trust permits.
- Verify package signatures, metadata, and content hashes before installation.
- Separate development, release, recovery, and device-local keys.
- Never commit private signing keys, credentials, or proprietary firmware.
- Reject malformed archives, path traversal, duplicate ambiguous paths, untrusted links, and unlisted payload files.
- Advanced test mode may inspect unknown publishers, but must not bypass invalid signatures, modified content, or structural validation.
- Keep a documented recovery path before any write-capable installer is implemented.

Security properties that depend on unavailable bootloader or hardware features must be marked unsupported rather than simulated.

## 7. Lumen Installer and microSD

The first Installer is a read-only Android application. Its initial compatibility requirement is API 22 (Android 5.1.1), so it can run on the first target device. It may:

- Read model, product, board, hardware, Android version, API level, ABI, and other properties exposed to an ordinary app.
- Let the user select a microSD directory through the Storage Access Framework.
- Inspect LCP manifests and archive structure without executing package content.
- Verify inventory SHA-256 hashes.
- Verify publisher signatures once canonicalization, algorithms, and trust/revocation rules are finalized.
- Compare the device report with a signed/reviewed device profile.
- Export a diagnostic report.

The Installer must not write partitions, unlock bootloaders, root the phone, replace recovery, or claim to install Lumen OS. A normal Android APK cannot perform these operations safely or generically.

The microSD is the preferred transport for packages, images, device profiles, firmware references, recovery resources, backups, and diagnostic logs. The running OS and essential boot path must never depend on the card being present. Internal storage is a fallback for devices without usable removable storage.

Suggested user-selected directory layout:

```
Lumen/
  packages/
  profiles/
  images/
  firmware/
  recovery/
  backups/
  logs/
  reports/
```

## 8. Device profiles and portability

Every supported device needs a reviewed profile containing:

- Exact manufacturer, model, product, board, and device identifiers.
- SoC, CPU architecture/ABI, memory, and storage.
- Display, touch, audio, camera, radio, and power components.
- Boot ROM/bootloader behavior and supported boot paths.
- Partition map, image formats, and verified image sizes.
- Kernel/driver source availability and firmware/blob provenance.
- Required licenses and redistribution constraints.
- Recovery procedure, known risks, and test evidence.

The Installer's observed device properties should be treated as evidence, not as a complete hardware inventory. Unknown fields remain explicitly unknown until measured or verified. Never select an image based only on a marketing name or Android version.

The J1 Ace is the first official feasibility target. The Moto G15 is a secondary APK/testing device. Future phones and TV boxes must receive their own profiles and boot-chain research.

## 9. LCP package model

LCP is a proposed ZIP-based package format. Its current 1.0 specification is a draft. It may eventually describe application, service, update, device-profile/BSP, recovery, and OS payloads.

A generic Installer must never flash an OS payload. OS and BSP packages may only be applied by a verified device-specific boot/recovery updater with explicit compatibility, signature, anti-rollback, and recovery checks. Hashes prove content integrity only; signatures establish publisher-key authenticity, not software safety.

Canonical metadata, signature algorithm, key rotation/revocation, and anti-rollback policy must be frozen before production use.

## 10. Development and build strategy

- GitHub is the primary source-control and build workflow.
- Keep the Installer build separate from kernel/OS image builds.
- GitHub Actions can test documentation, schemas, unit tests, and small APKs.
- A successful APK build is not proof of microkernel compilation, bootability, or hardware compatibility.
- Full OS/kernel builds may require dedicated build infrastructure and real-device testing.

## 11. Licensing and provenance

Lumen-authored code is intended to use Apache-2.0. Maintain a third-party inventory for every imported component, source, version, license, modification, and redistribution obligation. Vendor firmware and binary drivers may be proprietary; never describe them as open source or redistribute them without permission.
