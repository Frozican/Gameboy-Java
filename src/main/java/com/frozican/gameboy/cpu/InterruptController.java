package com.frozican.gameboy.cpu;

import com.frozican.gameboy.memory.MemoryBus;

/** Interrupt register access and priority decoding for the five LR35902 interrupts. */
public final class InterruptController {
    public static final int VBLANK = 0;
    public static final int LCD_STAT = 1;
    public static final int TIMER = 2;
    public static final int SERIAL = 3;
    public static final int JOYPAD = 4;
    private static final int[] VECTORS = {0x40, 0x48, 0x50, 0x58, 0x60};
    private final MemoryBus bus;

    public InterruptController(MemoryBus bus) { this.bus = bus; }

    public int pending() { return bus.readInterruptEnable() & bus.readInterruptFlags() & 0x1F; }
    public int highestPriorityBit() {
        int pending = pending();
        return pending == 0 ? -1 : Integer.numberOfTrailingZeros(pending);
    }
    public int vectorFor(int bit) {
        if (bit < 0 || bit >= VECTORS.length) throw new IllegalArgumentException("Invalid interrupt bit");
        return VECTORS[bit];
    }
    public void acknowledge(int bit) {
        bus.writeInterruptFlags(bus.readInterruptFlags() & ~(1 << bit));
    }
}
