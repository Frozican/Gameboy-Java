package com.frozican.gameboy;

import com.frozican.gameboy.cpu.Cpu;
import com.frozican.gameboy.cpu.InterruptController;
import com.frozican.gameboy.memory.MemoryBus;
import com.frozican.gameboy.timer.Timer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoreTest {
    private record Setup(MemoryBus bus, Timer timer, InterruptController interrupts, Cpu cpu) {}
    private Setup setup() {
        MemoryBus bus = new MemoryBus();
        Timer timer = new Timer(bus);
        InterruptController interrupts = new InterruptController(bus);
        Cpu cpu = new Cpu(bus, timer, interrupts);
        cpu.reset();
        cpu.setPC(0xC000);
        return new Setup(bus,timer,interrupts,cpu);
    }

    @Test void cpuExecutesLoadsAndArithmetic() {
        Setup s=setup();
        s.bus.load(0xC000,new byte[]{0x3E,0x0F,(byte)0xC6,0x01,0x06,0x22});
        s.cpu.step(); s.cpu.step(); s.cpu.step();
        assertEquals(0x10,s.cpu.getA());
        assertEquals(0x22,s.cpu.getB());
    }

    @Test void timerIncrementsAtSelectedFrequency() {
        Setup s=setup();
        s.bus.write8(0xFF07,0x05); // enabled, divider bit 3: falling edge every 16 T-cycles
        s.timer.tick(16);
        assertEquals(1,s.bus.read8(0xFF05));
    }

    @Test void timerOverflowRequestsInterruptAfterReloadDelay() {
        Setup s=setup();
        s.bus.write8(0xFF06,0x42);
        s.bus.write8(0xFF05,0xFF);
        s.bus.write8(0xFF07,0x05);
        s.timer.tick(16);
        assertEquals(0,s.bus.read8(0xFF05));
        s.timer.tick(4);
        assertEquals(0x42,s.bus.read8(0xFF05));
        assertEquals(1<<InterruptController.TIMER,s.bus.readInterruptFlags() & (1<<InterruptController.TIMER));
    }

    @Test void interruptControllerUsesHardwarePriority() {
        Setup s=setup();
        s.bus.writeInterruptEnable(0x1F);
        s.bus.writeInterruptFlags(0b10101);
        assertEquals(0, s.interrupts.highestPriorityBit());
        assertEquals(0x40, s.interrupts.vectorFor(0));
    }

    @Test void memoryBusMirrorsWorkRamAndProtectsUnusableArea() {
        Setup s=setup();
        s.bus.write8(0xC123,0xA5);
        assertEquals(0xA5,s.bus.read8(0xE123));
        s.bus.write8(0xFEA0,0x55);
        assertEquals(0xFF,s.bus.read8(0xFEA0));
    }
}
