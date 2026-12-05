# Gameboy-Java

A Java-based Nintendo Game Boy (DMG) emulator project. The core is being built incrementally, with hardware components kept separate.

## Current implementation

- **CPU:** LR35902 register state and a growing instruction set (loads, arithmetic, branches, stack operations, CB-prefixed bit operations and interrupt control).
- **Memory bus (MMU):** 16-bit address space, basic RAM mapping, echo RAM, unusable memory handling, timer registers and interrupt registers.
- **Timer:** DIV, TIMA, TMA and TAC with divider-driven increments and delayed overflow reload.
- **Interrupts:** five interrupt sources, enable/request registers, priority selection and CPU interrupt entry.

This is a partial core, not yet a complete emulator. The PPU/LCD, audio, cartridge controllers, joypad, DMA, boot ROM and many CPU opcodes are still missing.

## Complete project structure

The tree below shows the repository layout, including documentation files in the individual folders. Directories that currently only contain a README are prepared for later implementation.

```text
Gameboy-Java/
├── README.md                         # Project overview, status, structure and build instructions
├── ARCHITECTURE.md                   # Core components, execution flow and current limitations
├── CONTRIBUTORS.md                  # Project contributors
├── pom.xml                           # Maven configuration, Java version and test dependencies
├── docs/
│   └── README.md                     # General project documentation
└── src/
    ├── README.md                     # Purpose of the source tree
    ├── main/
    │   ├── README.md                 # Production source code and resources
    │   ├── java/
    │   │   ├── README.md             # Java source root
    │   │   └── com/
    │   │       └── frozican/
    │   │           └── gameboy/
    │   │               ├── README.md         # Main emulator package
    │   │               ├── cpu/
    │   │               │   ├── Cpu.java              # LR35902 CPU and instruction execution
    │   │               │   ├── InterruptController.java # Interrupt priority, vectors and acknowledgement
    │   │               │   └── README.md             # CPU package notes
    │   │               ├── memory/
    │   │               │   ├── MemoryBus.java        # Address space, memory mapping and I/O registers
    │   │               │   └── README.md             # Memory/MMU package notes
    │   │               ├── timer/
    │   │               │   ├── Timer.java            # Divider, programmable timer and timer interrupt
    │   │               │   └── README.md             # Timer package notes
    │   │               ├── cartridge/
    │   │               │   └── README.md             # Planned ROM loading and cartridge/MBC handling
    │   │               ├── graphics/
    │   │               │   └── README.md             # Planned PPU, LCD and rendering logic
    │   │               ├── input/
    │   │               │   └── README.md             # Planned Game Boy joypad input
    │   │               └── emulator/
    │   │                   └── README.md             # Planned emulator startup and component coordination
    │   └── resources/
    │       └── README.md             # Runtime resources, configuration and assets
    └── test/
        ├── README.md                 # Automated test source tree
        └── java/
            └── com/
                └── frozican/
                    └── gameboy/
                        ├── CoreTest.java     # Initial CPU, MMU, timer and interrupt tests
                        └── README.md         # Test package notes
```

## What belongs where?

| Path | Responsibility |
|---|---|
| `docs/` | Explanations, design notes and development documentation |
| `src/main/java/.../cpu/` | CPU registers, flags, opcode decoding/execution and interrupt handling |
| `src/main/java/.../memory/` | 16-bit address bus, memory map and memory-mapped hardware registers |
| `src/main/java/.../timer/` | DIV/TIMA/TMA/TAC and timer-driven interrupt requests |
| `src/main/java/.../cartridge/` | ROM loading, cartridge metadata and memory bank controllers (planned) |
| `src/main/java/.../graphics/` | PPU, LCD registers, tiles, sprites and frame rendering (planned) |
| `src/main/java/.../input/` | Button state and joypad register (planned) |
| `src/main/java/.../emulator/` | Emulator lifecycle, main execution loop and component coordination (planned) |
| `src/main/resources/` | Runtime configuration and other application resources |
| `src/test/java/` | Automated tests for individual components and their interactions |

## Build and test

Requires **JDK 17+** and Maven.

Run the test suite:

```bash
mvn test
```

Create a packaged build:

```bash
mvn package
```

Open the project as a Maven project in IntelliJ IDEA, Eclipse or VS Code.

## Accuracy notes

The current MMU is a foundation, not a complete hardware-accurate bus. Timer timing follows a divider-edge model, but subtle hardware quirks and interactions will need dedicated tests as more components are added. The directory tree also includes planned subsystems; their README files describe intended responsibilities and do not mean those systems are already implemented.
