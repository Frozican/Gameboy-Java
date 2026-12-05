# Gameboy-Java

A Java-based Game Boy emulator project.

This repository is organized so that emulation logic, hardware components, resources, tests, and documentation stay separate. The structure is a starting point: individual emulator components can be implemented incrementally without mixing unrelated responsibilities.

## Project structure

```text
Gameboy-Java/
├── docs/                         # Architecture notes and project documentation
├── src/
│   ├── main/
│   │   ├── java/com/frozican/gameboy/
│   │   │   ├── cartridge/         # ROM loading and cartridge hardware
│   │   │   ├── cpu/               # CPU registers, instructions, and execution
│   │   │   ├── emulator/          # Main emulator lifecycle and coordination
│   │   │   ├── graphics/          # PPU, tiles, sprites, and frame output
│   │   │   ├── input/             # Game Boy button state and input mapping
│   │   │   ├── memory/            # Address space, RAM, and memory mapping
│   │   │   └── timer/             # Hardware timer and divider
│   │   └── resources/             # Application resources and configuration
│   └── test/
│       └── java/com/frozican/gameboy/ # Automated tests
└── CONTRIBUTORS.md               # Project contributors
```

## Getting started

- Use a recent JDK (Java 17 or newer is a good baseline).
- Open the repository as a Java project in your IDE.
- Implement and test hardware components separately before connecting them through the emulator core.

A build system and launch interface can be added once their requirements are defined.

## Documentation

Each directory contains a short `README.md` describing its responsibility and what belongs there.
