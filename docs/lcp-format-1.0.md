# Lumen Package Container (LCP) 1.0 — draft

**Status:** proposed format; not yet implemented or approved for production use.

## 1. Purpose and package types

LCP is a ZIP-based container using the `.lcp` extension. It describes four package classes:

- `LCP-APP`: ordinary Android application payload.
- `LCP-SERVICE`: a Lumen service module, installable only by an authorized platform integration.
- `LCP-UPDATE`: signed update metadata/payload for a supported installed component.
- `LCP-OS`: operating-system payload for a device-specific trusted update or recovery path.

A normal APK must never treat an LCP-OS payload as permission to write protected partitions.

## 2. Container layout

Minimum layout:

```
package.lcp
  manifest.json
  inventory.json
  signatures/
    publisher.sig
  payload/
    ...
```

The container must not contain path traversal entries, absolute paths, ambiguous duplicate paths, untrusted symbolic links, or executable installation scripts. All payload files must be listed in the inventory. Unknown critical fields cause rejection; unknown non-critical fields may be ignored only when explicitly marked as such by a future schema revision.

## 3. Manifest fields

The manifest is UTF-8 JSON. Version 1.0 requires:

| Field | Type | Meaning |
|---|---|---|
| format | string | Exact value `LCP` |
| format_version | string | Exact supported version, initially `1.0` |
| package_id | string | Stable reverse-DNS identifier |
| name | string | Human-readable package name |
| version | string | Package version |
| type | string | One of the four package types |
| min_platform | string | Minimum supported Lumen platform |
| architectures | array | Supported ABI identifiers |
| dependencies | array | Declared package dependencies |
| permissions | array | Requested capabilities/permissions |
| publisher | object | Publisher key identifier and display name |
| signature_required | boolean | Must be true for installable packages |

Example:

```json
{
  "format": "LCP",
  "format_version": "1.0",
  "package_id": "org.example.sample",
  "name": "Sample package",
  "version": "1.0.0",
  "type": "LCP-APP",
  "min_platform": "1.0",
  "architectures": ["arm64-v8a"],
  "dependencies": [],
  "permissions": [],
  "publisher": {
    "key_id": "sha256:REPLACE_WITH_PUBLIC_KEY_FINGERPRINT",
    "name": "Example Publisher"
  },
  "signature_required": true
}
```

This example is illustrative and is not a trusted publisher identity.

## 4. Inventory and integrity

`inventory.json` lists every payload path, byte length, and SHA-256 digest. The inventory itself is covered by the publisher signature. Hashes detect content changes; they do not authenticate the publisher. A valid signature authenticates the signing key and signed metadata; it does not prove that software is safe.

The current prototype expects this draft inventory shape:

```json
{
  "files": [
    {
      "path": "payload/app.apk",
      "size": 123456,
      "sha256": "64-character lowercase hexadecimal SHA-256 digest"
    }
  ]
}
```

Every regular file below `payload/` must appear exactly once in `files`; paths, byte lengths, and digests must match. The schema remains provisional until canonicalization and signature coverage are frozen.

Use a deterministic canonical representation for signed metadata. The implementation must specify canonical JSON and signature algorithm details before production. Do not accept ambiguous JSON duplicate keys.

## 5. Trust policy

- **Strict mode (default):** accept only recognized trusted publishers whose keys are valid and not revoked.
- **Advanced test mode:** allow inspection and explicitly authorized testing of unknown publishers, limited to non-privileged app packages.
- Always reject invalid signatures, hash mismatches, malformed manifests, unsafe archive paths, unlisted payload files, and unsupported critical features.
- Never grant privileged system installation solely because advanced mode is enabled.
- Publisher key rotation and revocation must be supported before production release.

Development/test keys must be separate from release keys. Private keys must not be stored in this repository, a client APK, or ordinary CI variables.

## 6. Installation behavior

- `LCP-APP`: extract safely to a private staging area, validate, then use Android PackageInstaller with user authorization.
- `LCP-SERVICE`: install only through a controlled Lumen system integration with a reviewed permission and SELinux policy.
- `LCP-UPDATE`: apply only to a supported component after signature, version, compatibility, and rollback checks.
- `LCP-OS`: pass only to a device-specific trusted updater/recovery mechanism. No generic flashing behavior.

## 7. Validation order

1. Enforce compressed and uncompressed size limits and entry-count limits.
2. Reject unsafe, absolute, traversal, duplicate, and unsupported archive entries.
3. Parse strict UTF-8 JSON and validate schema/types/lengths.
4. Check platform, ABI, package type, dependencies, and device profile.
5. Verify inventory completeness and SHA-256 for every listed payload.
6. Verify publisher signature and trust/revocation state.
7. Apply mode-specific policy and request user authorization.
8. Stage and install only through the allowed mechanism.

No package may execute code merely by being opened or inspected.

## 8. Open questions before a production 1.0

- Select and freeze a canonical JSON scheme and signature algorithm.
- Define key rotation, revocation, timestamping, and offline trust updates.
- Define semantic version comparison and dependency resolution.
- Define archive size, compression-ratio, and entry-count limits.
- Define device-profile schema and anti-rollback metadata.
- Review threat model and obtain independent security review.

Until these are resolved and tested, LCP remains a draft specification.
