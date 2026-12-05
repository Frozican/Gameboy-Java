# Gameboy-Java

A Java-based Nintendo Game Boy (DMG) emulator project. The core is being built incrementally, with hardware components kept separate.

## Current implementation

- **CPU:** LR35902 register state and a growing instruction set (loads, arithmetic, branches, stack operations, CB-prefixed bit operations and interrupt control).
- **Memory bus (MMU):** 16-bit address space, basic RAM mapping, echo RAM, unusable memory handling, timer registers and interrupt registers.
- **Timer:** DIV, TIMA, TMA and TAC with divider-driven increments and delayed overflow reload.
- **Interrupts:** five interrupt sources, enable/request registers, priority selection and CPU interrupt entry.

This is a partial core, not yet a complete emulator. The PPU/LCD, audio, cartridge controllers, joypad, DMA, boot ROM and many CPU opcodes are still missing.

## Project structure

```text
src/main/java/com/frozican/gameboy/
├── cpu/       CPU and interrupt logic
├── memory/    Memory bus and address mapping
├── timer/     Divider and programmable timer
├── cartridge/ ROM and cartridge hardware (planned)
├── graphics/  PPU/LCD rendering (planned)
├── input/     Joypad input (planned)
└── emulator/  Main emulator lifecycle (planned)
```

## Build and test

Requires **JDK 17+** and Maven.

```bash
mvn test
```

Open the project as a Maven project in IntelliJ IDEA, Eclipse or VS Code. The current tests cover basic CPU execution, memory mapping, timer behavior and interrupt priority.

## Accuracy notes

The current MMU is a foundation, not a complete hardware-accurate bus. Timer timing follows a divider-edge model, but subtle hardware quirks and interactions will need dedicated tests as more components are added.
