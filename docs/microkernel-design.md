# Lumen Microkernel — Initial Design

**Status:** conceptual design draft. This document defines boundaries and responsibilities; it does not select a CPU architecture, boot protocol, executable format, or implementation language.

## 1. Design goals

Lumen is intended to use an independent microkernel with a small trusted computing base. The first feasibility target is the Samsung Galaxy J1 Ace SM-J110M, while the Motorola Moto G15 remains a secondary device for Android Installer testing.

The design priorities are:

- Keep privileged code small and auditable.
- Isolate drivers, filesystems, networking, and policy services outside the kernel where practical.
- Use explicit capabilities rather than ambient global privileges.
- Prefer event-driven operation and on-demand services to permanent background activity.
- Keep device-independent Core contracts separate from per-device boot and driver support.
- Make failures observable and containable; a failed user-space service should not automatically crash the kernel.
- Do not claim performance or compatibility until measured on real hardware.

## 2. High-level structure

The proposed system is divided into these layers:

1. **Boot and platform handoff** — device-specific code establishes the minimum execution environment and passes verified hardware information to the kernel.
2. **Lumen Microkernel** — provides scheduling, address-space isolation, IPC, capability enforcement, interrupt dispatch, and minimal hardware primitives.
3. **User-space system servers** — provide memory policy, device management, storage, filesystems, networking, and other services.
4. **Lumen Core** — defines portable service lifecycle, identity, security policy, package, and update contracts.
5. **Lumen Runtime and Shell** — optional application environments and phone/TV interfaces.
6. **Device Support / BSP** — reviewed per-device boot integration, drivers, and firmware references.

The exact split between kernel mechanisms and user-space policy remains subject to the threat model and hardware feasibility study.

## 3. Kernel responsibilities

The initial kernel boundary should be limited to mechanisms that require privilege:

- Thread creation primitives, scheduling, and context switching.
- Address-space creation, mapping, and memory protection.
- Capability-based access checks for kernel objects and IPC endpoints.
- Synchronous and asynchronous IPC primitives.
- Interrupt and exception dispatch.
- Timers and minimal clock abstractions.
- Boot-time memory and platform initialization needed to start isolated services.

The kernel should not contain application UI, package policy, account policy, a general-purpose filesystem, or network protocol implementations.

## 4. Core subsystems

### 4.1 Lumen Boot

Responsibilities:
- Receive control from a supported device boot path.
- Establish only the minimum CPU, memory, and interrupt state required by the kernel.
- Validate and describe the handoff data supplied by the device-specific bootstrap.
- Start the first trusted user-space service in a controlled order.
- Record boot failures through a minimal diagnostic channel.

Open questions:
- Which boot protocol and image format can the J1 Ace support?
- Is a device-specific bootstrap required?
- What recovery path is available before any write-capable experiment?

No bootloader changes or flashing are authorized by this design draft.

### 4.2 Lumen Memory

Kernel mechanisms:
- Isolated virtual address spaces.
- Protected mappings and controlled memory sharing.
- Basic page allocation primitives.
- Memory ownership and capability checks.

User-space policy:
- System-wide memory pressure handling.
- Service memory budgets and restart policy.
- Cache reclamation and optional-service shutdown.

The kernel must not assume that the first device has enough RAM for heavyweight services. Exact budgets must be measured on hardware rather than guessed.

### 4.3 Lumen Scheduler

Responsibilities:
- Schedule runnable threads.
- Support blocking waits and wakeups.
- Handle timer and interrupt-driven scheduling events.
- Provide a small, documented priority model.

Initial policy direction:
- Favor responsiveness for interactive work without starving essential system services.
- Avoid busy polling.
- Allow services to block while idle.
- Measure context-switch overhead, wakeups, latency, and energy use before tuning policy.

The scheduling algorithm is not selected yet.

### 4.4 Lumen IPC

IPC is the primary communication path between isolated services.

Required properties:
- Explicit endpoint or channel capabilities.
- Caller identity derived from kernel-controlled task/thread objects, not user-supplied claims.
- Bounded message sizes and resource accounting.
- Blocking and event-driven notification options.
- Defined timeout, cancellation, and peer-death behavior.
- Controlled shared-memory transfer for large payloads.

The wire format and API must be versioned. No service may gain authority merely because it can address another service.

### 4.5 Lumen Security

The security model should be capability-based and least-privilege by default.

Initial principles:
- New tasks receive only the capabilities needed to start.
- Device access is granted through explicit service-owned capabilities.
- Capabilities may be transferred only through authorized IPC operations.
- Revocation and service restart behavior must be defined.
- Parsing untrusted packages and media should occur outside the kernel.
- Development keys and release trust roots must be separate.

A signature proves that content was signed by a trusted key; it does not prove that the content is safe.

### 4.6 Lumen Drivers

Drivers should run as isolated user-space services whenever hardware and performance permit.

Likely service boundaries include:
- Storage and SD/MMC.
- USB.
- Display and touch.
- Audio.
- Camera.
- Radio and connectivity.
- Power and battery.

A driver may require a small privileged kernel interface for interrupts, DMA setup, or memory mapping. Such interfaces must be narrow, capability-checked, and documented. Hardware-specific drivers belong in the device BSP, not in the portable Core.

## 5. Failure containment and recovery

- A user-space service crash should be detectable by a supervisor.
- Restart is allowed only when the service state and dependencies make it safe.
- Critical service failure must produce a diagnostic state rather than an uncontrolled restart loop.
- The kernel should expose minimal fault information without leaking secrets.
- Recovery and update services must not overwrite a known-good image until signature, compatibility, and rollback procedures are proven.

The exact supervisor design and recovery strategy remain open.

## 6. Resource discipline

The J1 Ace is reported to have 1 GB RAM. This is a design constraint, not a verified runtime budget.

Lumen should:
- Start only essential services during boot.
- Launch optional services on demand and stop them when idle.
- Avoid periodic polling where event notification is possible.
- Bound queues, message sizes, caches, and service memory.
- Keep logs local and bounded.
- Measure idle RAM, boot time, CPU use, wakeups, storage footprint, and battery impact on real hardware.

No numerical performance target is approved yet.

## 7. Portability model

The portable Core communicates through stable, versioned service contracts. Each device receives a separate BSP containing only reviewed hardware-specific components and boot integration.

A device profile must not be treated as proof of bootability. Support requires evidence for:
- Exact model, SoC, CPU architecture, and ABI.
- Boot chain and image-loading path.
- Memory map, interrupts, timers, and storage.
- Display, touch, power, and required peripherals.
- Driver source availability and licensing.
- Verified recovery procedure.

The Moto G15 Installer test does not establish that Lumen can boot on that device.

## 8. Development sequence

1. Complete read-only hardware inventory for the J1 Ace.
2. Establish the SoC, CPU architecture, boot chain, memory map, and available kernel/driver sources from reliable evidence.
3. Write the threat model and define capability, IPC, and service lifecycle contracts.
4. Compare candidate microkernel designs against the verified hardware and resource constraints.
5. Build host-side tests and an emulator/virtual prototype before attempting device boot.
6. Implement the smallest bootable kernel prototype for one confirmed target.
7. Add isolated services incrementally and measure resource use.
8. Define a tested recovery path before any device write operation.

## 9. Decisions intentionally left open

The following must not be guessed or frozen yet:
- CPU architecture and ABI.
- Boot protocol, bootstrap strategy, and executable format.
- Kernel implementation language and toolchain.
- Scheduler algorithm.
- IPC API and message encoding.
- Capability representation and revocation model.
- Memory allocator and paging policy.
- Driver framework and DMA model.
- Candidate microkernel implementation or whether any existing code can be reused.
- Exact RAM, CPU, boot-time, and storage budgets.

These decisions require the J1 Ace hardware feasibility report, a threat model, and documented trade-off analysis.
