# Core architecture

The current core is split into three small hardware layers:

- `MemoryBus` owns the 16-bit address space and routes reads/writes to mapped hardware registers.
- `Timer` advances in T-cycles. The CPU currently advances it by four T-cycles per machine cycle.
- `InterruptController` reads IE/IF, chooses the lowest-numbered pending interrupt and provides its vector.
- `Cpu` fetches and executes instructions, tracks register/flag state, and enters enabled interrupts between instructions.

## Input and graphics API contracts

The public contracts for the next hardware components are now defined:

- `input.Button` and `input.Joypad` describe the eight physical buttons and the JOYP register interface at `0xFF00`. Frontends report button state through the interface; the implementation is responsible for active-low lines and joypad interrupt edges.
- `graphics.Ppu` describes a T-cycle-driven DMG PPU, its LCD mode and a 160x144 row-major ARGB framebuffer. Rendering and LCD timing belong to the PPU, not the frontend.

These are API definitions only. Concrete implementations and their MemoryBus register mappings are still pending. The intended clock unit is the Game Boy T-cycle; the CPU currently advances the timer by four T-cycles per machine cycle at normal speed. When the PPU is connected, the emulator coordinator should advance timer and PPU from the same elapsed-cycle count.

## Current CPU coverage

The first instruction set includes common 8-bit and 16-bit loads, register and memory increments/decrements, arithmetic/logical operations, conditional and unconditional jumps, calls/returns, stack operations, restarts, basic flag operations, and a useful subset of CB-prefixed rotate/shift/bit instructions.

Unsupported opcodes throw `UnsupportedOperationException`. This is deliberate: it prevents an incomplete instruction from being mistaken for a correctly emulated NOP.

## Deliberate limitations

This is not yet a complete DMG implementation. The PPU, APU, joypad, cartridge/MBC handling, DMA, boot ROM, OAM/VRAM access restrictions, HALT bug, STOP wake behavior, and several CPU opcodes are not present. Timer edge behavior is modeled, but obscure timing races still need hardware test ROMs and targeted tests.

## Timing convention

CPU instruction timings are returned in machine cycles (M-cycles). The timer receives four T-cycles for every M-cycle at normal speed. Components added later should use one shared clock convention to avoid drifting hardware.
