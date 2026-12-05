package com.frozican.gameboy.timer;

import com.frozican.gameboy.memory.MemoryBus;

/**
 * Divider and programmable timer. The timer increments on a falling edge of
 * the selected divider-counter bit, matching the hardware timer's basic model.
 */
public final class Timer {
    private final MemoryBus bus;
    private int divider;
    private int tima;
    private int tma;
    private int tac;
    private int overflowDelay = -1;

    public Timer(MemoryBus bus) {
        this.bus = bus;
        bus.attachTimer(this);
    }

    public int readRegister(int address) {
        return switch (address) {
            case 0xFF04 -> (divider >>> 8) & 0xFF;
            case 0xFF05 -> tima;
            case 0xFF06 -> tma;
            case 0xFF07 -> tac | 0xF8;
            default -> throw new IllegalArgumentException("Not a timer register");
        };
    }

    public void writeRegister(int address, int value) {
        value &= 0xFF;
        switch (address) {
            case 0xFF04 -> {
                boolean oldSignal = timerSignal();
                divider = 0;
                incrementOnFallingEdge(oldSignal, timerSignal());
            }
            case 0xFF05 -> {
                tima = value;
                overflowDelay = -1;
            }
            case 0xFF06 -> tma = value;
            case 0xFF07 -> {
                boolean oldSignal = timerSignal();
                tac = value & 0x07;
                incrementOnFallingEdge(oldSignal, timerSignal());
            }
            default -> throw new IllegalArgumentException("Not a timer register");
        }
    }

    /** Advance by T-cycles (one normal-speed machine cycle is four T-cycles). */
    public void tick(int tCycles) {
        for (int i = 0; i < tCycles; i++) {
            if (overflowDelay >= 0) {
                overflowDelay--;
                if (overflowDelay == 0) {
                    tima = tma;
                    bus.requestInterrupt(2);
                    overflowDelay = -1;
                }
            }
            boolean oldSignal = timerSignal();
            divider = (divider + 1) & 0xFFFF;
            incrementOnFallingEdge(oldSignal, timerSignal());
        }
    }

    private boolean timerSignal() {
        if ((tac & 0x04) == 0) return false;
        int[] bits = {9, 3, 5, 7};
        return ((divider >>> bits[tac & 0x03]) & 1) != 0;
    }

    private void incrementOnFallingEdge(boolean oldSignal, boolean newSignal) {
        if (oldSignal && !newSignal && overflowDelay < 0) {
            if (tima == 0xFF) {
                tima = 0;
                overflowDelay = 4;
            } else {
                tima = (tima + 1) & 0xFF;
            }
        }
    }
}
