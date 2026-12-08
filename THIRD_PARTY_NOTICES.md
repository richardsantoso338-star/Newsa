# Third-Party Notices & Attributions

Pixel Worlds & VFX subsystems in this Android application incorporate structural and behavioural ports (written natively in Kotlin and Jetpack Compose Canvas) inspired by the following open-source repositories and asset attributions:

## 1. Pixel VFX Codex (`888wing/pixel-vfx-codex`)
- **License:** MIT License
- **Attribution:** Copyright (c) 888wing / Pixel VFX Codex contributors
- **Scope in app:** Seeded PRNG, object-pooled pixel particles, timing beats (pose/charge/shape/motion/impact/aftermath/recovery), ordered Bayer dithering, VFX Kit compositional modules, Armory jagged tiered paths, and Crowd wave formation mechanics (`ArmoryPaths`, `CrowdModule`, `VfxKit`, `PxfxTiming`, `BayerDither`).
- **Upstream nested notices preserved:**
  - `00GameDevs` (MIT License)
  - `pixel-plays` by Amir Mushich (MIT License)

## 2. Jeff FX Forge (`jeffstudio-dev/Jeff-FX-forge`)
- **License:** MIT License (code/tool patterns), CC0 1.0 (reference hero shader inspiration)
- **Attribution:** Copyright (c) Jeff Studio / Jeff FX Forge contributors
- **Scope in app:** Procedural effect preset export schema (`JeffFxPreset`), Aseprite JSON array metadata exporter (`AsepriteSheet`), and seeded pixel palette synthesis.
- **Upstream nested notices preserved:**
  - `pixelfx`
  - `Sprite Fusion`
  - `Hollow Crown`

## 3. Animated-DesignsP1 (`shivas1432/Animated-DesignsP1`)
- **License:** MIT License
- **Attribution:** Copyright (c) shivas1432 / Animated-DesignsP1 contributors
- **Scope in app:** Native Jetpack Compose behavioural interaction utilities (`InteractionPatterns`: scroll reveal stagger, whole-pixel press offset, deterministic glitch jitter, staged loading cells, snapped slider steps, and toggle position curves). No HTML, CSS, or JavaScript is bundled.
