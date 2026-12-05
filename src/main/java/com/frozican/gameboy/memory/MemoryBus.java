package com.frozican.gameboy.memory;

import com.frozican.gameboy.timer.Timer;

/**
 * Simplified Game Boy address bus. Cartridge banking, PPU access restrictions
 * and DMA are intentionally left for later stages.
 */
public final class MemoryBus {
    public static final int ADDRESS_SPACE_SIZE = 0x10000;
    private final byte[] memory = new byte[ADDRESS_SPACE_SIZE];
    private Timer timer;

    public void attachTimer(Timer timer) { this.timer = timer; }

    public int read8(int address) {
        address &= 0xFFFF;
        if (address >= 0xE000 && address <= 0xFDFF) address -= 0x2000;
        if (address >= 0xFEA0 && address <= 0xFEFF) return 0xFF;
        if (timer != null && address >= 0xFF04 && address <= 0xFF07) return timer.readRegister(address);
        if (address == 0xFF0F) return (memory[address] & 0x1F) | 0xE0;
        if (address == 0xFFFF) return memory[address] & 0x1F;
        return memory[address] & 0xFF;
    }

    public void write8(int address, int value) {
        address &= 0xFFFF;
        value &= 0xFF;
        if (address >= 0xE000 && address <= 0xFDFF) address -= 0x2000;
        if (address >= 0xFEA0 && address <= 0xFEFF) return;
        if (timer != null && address >= 0xFF04 && address <= 0xFF07) {
            timer.writeRegister(address, value);
            return;
        }
        if (address == 0xFF0F || address == 0xFFFF) {
            memory[address] = (byte) (value & 0x1F);
            return;
        }
        // Cartridge ROM is read-only from the CPU's point of view.
        if (address < 0x8000) return;
        memory[address] = (byte) value;
    }

    public int read16(int address) {
        int low = read8(address);
        int high = read8(address + 1);
        return low | (high << 8);
    }

    public void write16(int address, int value) {
        write8(address, value);
        write8(address + 1, value >>> 8);
    }

    public void requestInterrupt(int interruptBit) {
        if (interruptBit < 0 || interruptBit > 4) throw new IllegalArgumentException("Invalid interrupt bit");
        writeInterruptFlags(readInterruptFlags() | (1 << interruptBit));
    }

    public int readInterruptFlags() { return memory[0xFF0F] & 0x1F; }
    public int readInterruptEnable() { return memory[0xFFFF] & 0x1F; }
    public void writeInterruptFlags(int value) { memory[0xFF0F] = (byte) (value & 0x1F); }
    public void writeInterruptEnable(int value) { memory[0xFFFF] = (byte) (value & 0x1F); }

    /** Test/bootstrapping helper that bypasses ROM write protection. */
    public void load(int startAddress, byte[] data) {
        if (startAddress < 0 || startAddress + data.length > ADDRESS_SPACE_SIZE) {
            throw new IllegalArgumentException("Data does not fit in the Game Boy address space");
        }
        System.arraycopy(data, 0, memory, startAddress, data.length);
    }
}
