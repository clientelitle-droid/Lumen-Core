# Device profile: Samsung Galaxy J1 Ace (SM-J110M)

**Profile status:** first official Lumen OS feasibility target; diagnostic-only until hardware and boot-chain research is complete.

## User-reported baseline

| Field | Reported value | Verification status |
|---|---|---|
| Manufacturer | Samsung | Reported |
| Model | SM-J110M | Reported |
| Android baseline | Android 5.1.1 | Reported |
| Android API | 22 | Consistent with Android 5.1.1; verify from Installer |
| RAM | 1 GB | Reported |
| Display | 4.3-inch AMOLED | Reported |
| Resolution | 480 × 800 | Reported |
| Removable storage | 32 GB microSD | Reported intended media capacity |

## Unknown fields — must be collected or researched

- Exact SoC, CPU architecture, ABI, board, platform, and device identifiers.
- Boot ROM and bootloader state; unlock support must not be assumed.
- Recovery version and verified recovery/restore procedure.
- Partition names, sizes, offsets, filesystem types, and image formats.
- Kernel source availability, version, configuration, and license.
- Vendor firmware, binary drivers, modem/radio dependencies, and redistribution rights.
- Display, touch, audio, camera, Wi-Fi, Bluetooth, cellular, GPS, USB, and power-management hardware support.
- Whether the existing boot chain can load a new kernel or a microkernel image.

## Initial development use

- First official target for Lumen Installer diagnostics.
- Verify API 22 compatibility, device property collection, SD-card access, LCP inspection, and diagnostic export.
- Use collected evidence to assess a microkernel boot strategy and required board-support package.

## Safety restrictions

- Diagnostic-only. Do not write partitions, unlock the bootloader, root the phone, replace recovery, or flash an OS image.
- Do not infer SoC, ABI, bootloader state, or partition layout from the model name alone.
- Do not use firmware or images intended for a different J1 Ace variant.
- Any future write-capable path requires exact model/variant verification, authenticated images, a tested recovery procedure, and reproducible boot evidence.

## Compatibility decision

**Current decision: first official feasibility target; Android APK diagnostics only. No Lumen OS image is approved for installation.**
