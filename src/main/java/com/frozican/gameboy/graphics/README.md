# Graphics

This package defines the boundary for the Game Boy DMG graphics hardware.

## Public API

- `Ppu` — PPU timing, LCD state, current LCD mode and rendered framebuffer.
- `Ppu.Mode` — HBlank, VBlank, OAM scan and drawing modes.

## Contract

The PPU advances in T-cycles through `tick(int tCycles)`. Its output is a
160x144 row-major framebuffer of opaque 32-bit ARGB pixels. Frontends can copy
the latest frame with `copyFrameBufferTo(int[])`; they should not render tiles
or sprites themselves.

A concrete implementation will own LCD/STAT registers, VRAM/OAM behavior,
scanline timing, tile and sprite rendering, and VBlank/STAT interrupt requests.
It must integrate with `MemoryBus` rather than keeping a separate, conflicting
copy of hardware memory.

The API is defined; the PPU implementation and MemoryBus register mapping are
not implemented yet.
