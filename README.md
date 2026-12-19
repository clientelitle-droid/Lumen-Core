# Lumen Core

**AOSP-based, modular and privacy-first Android platform.**

Lumen Core is an open-source project to design and progressively build an Android platform layer for phones and Android TV devices. The initial platform target is Android 15.

> **Project status:** architecture and specifications in progress. This repository does not yet contain a flashable operating system, device images, or a production installer.

## Principles

- No mandatory Google Mobile Services (GMS), advertising SDKs, or integrated tracking.
- Lumen-authored code is open source.
- Local accounts are the default; no cloud account is required.
- Essential shared services with optional, isolated modules.
- Low resource use, battery awareness, stability, and security.
- Automatic update checks by default, configurable by the user.
- Guided and advanced installer experiences.
- Phone and TV device profiles, with hardware-specific validation.
- SD card support for packages, images, backups, profiles, and logs, with internal-storage fallback.

## Architecture at a glance

Lumen Core builds on the standard Android architecture: Linux kernel, hardware abstraction layers (HAL), Binder/AIDL IPC, Android Framework, ART, Package Manager, application sandbox, and SELinux.

Lumen-specific services are layered above AOSP and remain isolated by process and permission boundaries. See [Architecture](docs/architecture.md).

## Lumen Package Container (LCP)

LCP is the proposed package format for Lumen applications, services, updates, and OS payloads. Version 1.0 is a specification draft, not a production installer. See [LCP 1.0](docs/lcp-format-1.0.md).

## Development roadmap

1. Foundation: architecture, security model, licensing, and LCP specification.
2. Read-only Installer prototype: device diagnostics, SD-card selection, package inspection, integrity checks, and compatibility reports.
3. Essential services: Identity, Security, Core Daemon, and IPC contracts.
4. Store: verified catalog and user-authorized application installation.
5. Optional compatibility adapters and test suite.
6. AOSP integration and device-specific engineering.

See [Roadmap](docs/roadmap.md).

## Important limitations

A normal Android APK cannot replace the operating system or freely write protected partitions. OS installation requires a supported device-specific path such as a signed OTA, recovery, or bootloader-approved flashing process. Android version alone does not establish compatibility: each device needs verified model, SoC, partition layout, bootloader state, vendor components, and installation method.

Lumen will not claim universal replacement of Google Play Services, bypass app licensing, or falsify platform-integrity signals. Some applications that require proprietary Google services may not work without a technically and legally compatible integration.

## License

Lumen-authored source code and documentation are intended to use the Apache License 2.0 unless a directory or file states otherwise. Third-party components and vendor firmware retain their own licenses. See [LICENSE](LICENSE) and the license inventory policy in the architecture document.

## Contributing

The project is in its specification phase. Please open an issue before contributing major architectural changes. Never commit signing keys, credentials, private certificates, or proprietary firmware.
