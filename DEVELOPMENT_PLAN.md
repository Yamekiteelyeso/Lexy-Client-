# Lexy Client development plan

## Stage 1 — Foundation
- Fabric 1.20.1 / Java 17 project, clean client entrypoint and independent settings file.
- Original Lexy red/blue visual identity and a working Right Shift menu.
- No copied client code, artwork, interface layout or branding.

## Stage 2 — HUD editor
- Reusable widget registry, drag-and-drop positioning, scale, opacity, colors, visibility and profiles.
- FPS, CPS, ping, coordinates, direction, keystrokes, armor, durability and potion widgets.

## Stage 3 — PvP information
- Combat timers, combo and kill/death statistics, target information, item counts, cooldowns and warnings.
- Informational only: no automated combat or changes to reach, aim, knockback or movement.

## Stage 4 — Visuals and cosmetics
- Viewmodel, crosshair, particles, camera, elytra presentation and client-only cosmetics.

## Stage 5 — Performance and compatibility
- Frame-time and memory diagnostics, conservative optimization controls and version-isolated adapters.
- Test each supported Minecraft version independently.

## Acceptance criteria
- No decorative-only controls: each visible control must perform a real action.
- No module marked complete without an in-game test.
- Configuration must tolerate missing and older values and save safely.
- Never claim measured performance gains without benchmarks.
- Exclude KillAura, Reach, AutoClicker, AimAssist, Velocity, AntiKnockback, Fly and other unfair combat automation.
