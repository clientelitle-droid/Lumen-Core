# Lumen Core

**A portable, privacy-first operating-system project with a Lumen microkernel as its long-term kernel direction.**

Lumen is being designed as an independent platform for phones and TV-class devices. Its goals are a small trusted kernel, isolated user-space services, no mandatory Google services, local-first operation, and hardware-specific adaptation without tying the platform to one manufacturer.

> **Project status:** architecture and specifications in progress. This repository does not yet contain a bootable Lumen operating system, a production installer, or device-ready system images.

## First official device

The first official compatibility target is the **Samsung Galaxy J1 Ace SM-J110M**:

- Android 5.1.1 / API 22 as the currently reported stock baseline.
- 1 GB RAM.
- 4.3-inch AMOLED display, 480 × 800.
- 32 GB microSD reported as the intended installation-media capacity.

SoC/board identifiers, ABI, boot chain, partition map, kernel sources, vendor components, and recovery path must be collected and verified by the read-only Installer before any OS compatibility claim. The Motorola Moto G15 is a secondary APK/testing device, not the first official target.

## Principles

- No mandatory Google Mobile Services, Google account, advertising SDKs, or integrated tracking.
- Lumen-authored code is open source.
- Local accounts are the default; no cloud account is required.
- A small kernel with isolated user-space services and drivers.
- Low memory, CPU, storage, and battery overhead.
- Portable core contracts with explicit hardware profiles and board-support packages.
- Automatic update checks by default, configurable by the user.
- SD-card support for packages, images, backups, profiles, and logs.
- Phone and TV interfaces share core contracts but use separate device profiles.

## Architecture

The long-term kernel direction is a **Lumen microkernel**. The kernel should contain only essential mechanisms such as scheduling, address-space isolation, capability enforcement, interrupt handling, and inter-process communication. Filesystems, device drivers, networking, storage, display, and most platform services should live outside the privileged kernel wherever practical.

A device-independent Lumen Core sits above the microkernel. Hardware-specific support is supplied through reviewed device profiles and board-support packages. Android application compatibility, if pursued, will be an optional compatibility layer; it is not a requirement for the kernel to function and does not imply Google Play Services compatibility.

The first-device bring-up is a separate engineering challenge: the J1 Ace's exact boot chain, CPU architecture, kernel support, vendor drivers, firmware, and partition layout must be verified. The Installer's Android APK is only a read-only diagnostic utility; it is not the microkernel and cannot flash an operating system.

See [Architecture](docs/architecture.md).

## Lumen Installer and microSD

Lumen Installer is a lightweight Kotlin Android application. Its first supported diagnostic baseline is Android 5.1.1/API 22. It will identify the device, inspect storage selected by the user, validate LCP packages, verify hashes and signatures when the trust format is finalized, and export a compatibility report.

The microSD is the preferred transport for Lumen packages, device profiles, firmware references, recovery resources, and OS images. Essential boot and runtime components must never depend on the card remaining inserted.

## Lumen Package Container (LCP)

LCP is the proposed signed package format for applications, services, updates, hardware profiles, and OS payloads. Version 1.0 remains a draft. No LCP-OS payload may be flashed by a generic Android APK.

See [LCP 1.0](docs/lcp-format-1.0.md).

## Roadmap

1. Correct and validate the read-only Installer on API 22.
2. Build the J1 Ace device inventory and feasibility report.
3. Freeze the microkernel architecture, ABI, IPC, capability, and driver model.
4. Prototype the kernel and portable Core independently of Android/GMS.
5. Build device-specific board support and prove boot/recovery paths.
6. Add optional compatibility layers and expand to other phones and TV devices.

See [Roadmap](docs/roadmap.md).

## Safety and compatibility

A normal Android APK cannot replace the operating system or freely write protected partitions. OS installation requires a verified device-specific boot/recovery path. Android version or marketing name alone does not establish compatibility.

Lumen will not claim universal replacement of Google Play Services, bypass app licensing, or falsify platform-integrity signals. Apps that require proprietary Google services may not work unless a technically and legally compatible optional implementation exists.

## License

Lumen-authored source code and documentation are intended to use the Apache License 2.0 unless a directory or file states otherwise. Third-party components, vendor firmware, and proprietary blobs retain their own licenses. Never commit signing keys, credentials, private certificates, or proprietary firmware.

## Contributing

The project is in its specification and prototype phase. Major architectural changes should be documented before implementation. GitHub Actions is the primary build and verification path.
