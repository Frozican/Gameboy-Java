# Core architecture

The current core is split into three small hardware layers:

- `MemoryBus` owns the 16-bit address space and routes reads/writes to mapped hardware registers.
- `Timer` advances in T-cycles. The CPU currently advances it by four T-cycles per machine cycle.
- `InterruptController` reads IE/IF, chooses the lowest-numbered pending interrupt and provides its vector.
- `Cpu` fetches and executes instructions, tracks register/flag state, and enters enabled interrupts between instructions.

## Current CPU coverage

The first instruction set includes common 8-bit and 16-bit loads, register and memory increments/decrements, arithmetic/logical operations, conditional and unconditional jumps, calls/returns, stack operations, restarts, basic flag operations, and a useful subset of CB-prefixed rotate/shift/bit instructions.

Unsupported opcodes throw `UnsupportedOperationException`. This is deliberate: it prevents an incomplete instruction from being mistaken for a correctly emulated NOP.

## Deliberate limitations

This is not yet a complete DMG implementation. The PPU, APU, joypad, cartridge/MBC handling, DMA, boot ROM, OAM/VRAM access restrictions, HALT bug, STOP wake behavior, and several CPU opcodes are not present. Timer edge behavior is modeled, but obscure timing races still need hardware test ROMs and targeted tests.

## Timing convention

CPU instruction timings are returned in machine cycles (M-cycles). The timer receives four T-cycles for every M-cycle at normal speed. Components added later should use one shared clock convention to avoid drifting hardware.
