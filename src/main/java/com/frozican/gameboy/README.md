# Game Boy emulator packages

This is the root package for the emulator.

Each subpackage owns one area of the emulated hardware or application flow. Keep dependencies between components explicit and avoid putting all emulator logic into a single class.

- `cartridge/` — game ROMs and cartridge hardware
- `cpu/` — processor state and instruction execution
- `emulator/` — startup, stepping, and coordination
- `graphics/` — display-related hardware
- `input/` — button state and input handling
- `memory/` — address space and memory devices
- `timer/` — timer hardware
