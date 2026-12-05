# Input

This package defines the Game Boy joypad boundary.

## Public API

- `Button` — the eight physical Game Boy buttons: directions, A/B, Select and Start.
- `Joypad` — hardware-facing interface for button state and the JOYP register at `0xFF00`.

## Contract

The frontend (keyboard, game controller, etc.) reports physical state through
`Joypad.setButtonPressed(Button, boolean)`. It should not manipulate JOYP
register bits directly.

The implementation owns selection bits and active-low button lines. When a
pressed button causes a selected JOYP line to transition from high to low, the
implementation must request the Game Boy joypad interrupt (IF bit 4) through
the memory bus.

The interface is defined; the concrete joypad and its MemoryBus integration
are not implemented yet.
