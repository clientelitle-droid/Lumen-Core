# Lumen Resource Observer

**Status:** initial module design; implementation not yet started.

## Purpose

Provide a small, read-only diagnostic service for Lumen Core that reports resource and device health without root access, background polling by default, advertising, analytics, or cloud dependency.

## Initial scope

- Memory: total and available memory as exposed by Android.
- Storage: total and available app-visible/internal storage; removable storage presence where permitted.
- Battery: charge level, charging state, and health fields exposed by Android.
- Thermal: thermal status where supported by the platform API.
- Runtime: Android release/API level, ABI list, manufacturer/model, and uptime.
- Export: local text/JSON diagnostic report initiated by the user.

## Resource policy

- Query on demand; no permanent foreground service in the first version.
- No periodic polling unless a future user-visible feature explicitly requires it.
- Avoid wake locks and network access.
- Keep history off by default; do not collect app contents, messages, contacts, location, or account identifiers.
- Clearly label unavailable or permission-restricted metrics instead of guessing.

## Architecture

Start as a small Kotlin library with a platform adapter. Keep data collection separate from presentation and export. The Installer may consume the same read-only diagnostic model without duplicating device queries.

## Test strategy

- Unit-test formatting, unavailable values, and boundary conditions.
- Instrumentation-test Android API adapters on the Moto G15 laboratory phone.
- Verify behavior on phone and Android TV profiles.
- Measure query latency and memory overhead before enabling any scheduled sampling.

## Safety boundary

This module is observational only. It does not alter CPU governors, thermal limits, system properties, partitions, boot configuration, or protected settings.
