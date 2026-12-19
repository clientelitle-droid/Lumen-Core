# Lumen Core architecture

**Status:** design baseline, subject to implementation review.

## 1. Platform foundation

Lumen Core targets AOSP Android 15 initially. It retains the established Android foundation:

- Linux kernel and device-specific vendor components.
- Hardware Abstraction Layers (HAL).
- Binder and AIDL for inter-process communication.
- Android Framework and ART runtime.
- Package Manager and application sandbox.
- SELinux in enforcing mode and platform security controls.

Lumen is a modular platform layer, not a replacement kernel. A later Android release or another kernel is a separate engineering decision.

## 2. Design principles

1. Local-first identity; no mandatory cloud registration.
2. No integrated advertising or cross-app tracking.
3. Least privilege and process isolation.
4. Essential services remain small; optional features can be disabled.
5. Low memory, CPU, storage, and battery overhead.
6. Phone and TV are separate interaction/device profiles over shared contracts.
7. AOSP and third-party license obligations remain visible.

## 3. Service topology

| Component | Responsibility | Initial status |
|---|---|---|
| Lumen Core Daemon | Lifecycle coordination and health/state reporting for Lumen services | Proposed |
| Lumen Identity | Local user/profile identity and credential lifecycle | Proposed |
| Lumen Security | Trust policy, package verification, audit events, permission mediation | Proposed |
| Lumen Update Manager | Signed metadata, update checks, compatibility and install orchestration | Proposed |
| Lumen Push | Optional shared notification transport | Optional |
| Lumen Location | Optional location-provider abstraction | Optional |
| Lumen Compatibility | Isolated adapters for selected external APIs | Optional |
| Lumen Store | Catalog, provenance, signatures, permissions, user-authorized installation | Proposed |
| Lumen Installer | Guided/advanced diagnostics and package inspection | First app prototype |

Do not combine every privileged operation into one process. Each service must have a documented IPC contract, dedicated identity where practical, minimal permissions, and SELinux policy appropriate to its role.

## 4. Compatibility strategy

Compatibility is adapter-based, independently enabled, and clearly disclosed. Candidate adapter domains include location, messaging/push, account hand-off, maps intents, and application service interfaces.

Lumen does not promise universal Google Play Services compatibility. Apps depending on proprietary GMS, Firebase behavior, Play Integrity, paid-app licensing, or other proprietary endpoints may fail without a legally and technically compatible implementation. Lumen must not falsify integrity results or bypass licensing and access controls.

## 5. Security baseline

- SELinux stays enforcing in production builds.
- Preserve Android app sandbox and Binder permission boundaries.
- Verify package signatures and content hashes before installation.
- Separate development, release, root-of-trust, and device-local keys.
- Never place private signing keys, passwords, tokens, or certificates in source control or APK assets.
- Reject malformed archives, path traversal, duplicate ambiguous paths, untrusted symlinks, and unlisted payload files.
- Advanced testing mode may inspect or install a non-privileged test app from an unknown publisher only after explicit warning and authorization. Invalid signatures, modified content, malformed packages, and malicious structures are always rejected.
- No automatic privileged installation from unknown publishers.

## 6. Updates

The default behavior is automatic update checking, configurable by the user. Prefer Wi-Fi and check battery/storage before large downloads or installation. Verify metadata signatures, package signatures, hashes, version constraints, and device compatibility.

Installation must use the device-supported mechanism. Rollback and seamless updates are available only when the target device and partition scheme support them; they are not universal assumptions. The user can defer disruptive restarts.

## 7. Installer and storage

The first Installer prototype is read-only. It may inspect device properties exposed to an ordinary app, select storage through Android's Storage Access Framework, parse LCP manifests, validate hashes/signatures, and export diagnostics. It must not write partitions or claim to flash an OS.

SD card is preferred for images, packages, backups, profiles, logs, and downloads. Internal storage is the fallback. Core boot and essential services must never depend on an SD card being present.

Suggested directory layout (created only after the user grants access):

```
LumenCore/
  installers/
  packages/
  images/
  recovery/
  backups/
  profiles/
  logs/
  downloads/
```

## 8. Device profiles

Every target needs a reviewed profile containing at least:

- Exact manufacturer and model identifier.
- SoC, ABI, board/platform identifiers.
- Android base version and vendor build.
- Bootloader state and supported flashing/update paths.
- Partition map and image format requirements.
- Required vendor firmware/blobs and their licenses.
- Display/input profile (touch, remote, keyboard, TV orientation).
- Known risks, recovery procedure, and test evidence.

Android version or marketing name alone is insufficient to declare compatibility. TV boxes require the same diligence as phones; many use vendor-specific boot chains and partitions.

## 9. Build strategy

Develop small Kotlin/Android modules and specification tests first. Full AOSP builds require substantial CPU, RAM, disk, and long build times; a free hosted CI runner may not be sufficient. GitHub Actions can initially run documentation, schema, unit, and small APK checks. A successful APK build is not an OS image build.

## 10. Licensing and provenance

Lumen-authored code is intended to use Apache-2.0. Maintain a third-party inventory with component, version, source, license, modifications, and redistribution obligations. AOSP components, vendor blobs, firmware, codecs, and bundled apps may have distinct licenses. Never label proprietary vendor components as open source.
