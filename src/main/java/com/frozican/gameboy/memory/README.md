# Memory

This package implements the Game Boy memory address space.

It should coordinate reads and writes and route them to the correct memory-mapped hardware, such as cartridge memory, work RAM, video RAM, and I/O registers. Keep device-specific behavior in the corresponding hardware package where practical.
