# Device profile: Motorola Moto G15 (XT2521-2)

**Profile status:** secondary APK/testing reference only; not the first official Lumen OS target and not approved for OS flashing.

## Known baseline

| Field | Observed value |
|---|---|
| Manufacturer | Motorola |
| Model | XT2521-2 |
| Device codename | lamu |
| SoC/platform | MediaTek MT6768 |
| Android baseline | Android 15 |
| Bootloader | Locked |
| Initial architecture target | ARM64 |

Values should be re-confirmed from a fresh diagnostic export before any compatibility decision.

## Supported development use

- Install and test ordinary Lumen Android APK prototypes.
- Collect read-only device, ABI, storage, memory, and battery diagnostics exposed by Android.
- Test the Installer UI, package inspection, and diagnostic export as a secondary device.

## Explicit restrictions

- The Samsung Galaxy J1 Ace SM-J110M is the first official device target.
- Do not attempt to flash a Lumen system image on this device while the bootloader is locked.
- Do not attempt partition writes, recovery replacement, boot-image patching, or bootloader bypass.
- Do not treat a successful APK build as evidence that a device-specific OS image can boot.
- A future OS profile requires documented bootloader support, verified partition map, vendor firmware provenance, device tree/kernel or microkernel port, recovery path, and reproducible boot tests.

## Compatibility decision

**Current decision: secondary APK-level testing only.**
