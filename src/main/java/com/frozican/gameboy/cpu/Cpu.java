package com.frozican.gameboy.cpu;

import com.frozican.gameboy.memory.MemoryBus;
import com.frozican.gameboy.timer.Timer;

/**
 * Early LR35902 CPU core. Implements the common load, arithmetic, branch,
 * stack, interrupt and CB-prefixed instruction families. Unimplemented
 * opcodes fail loudly rather than silently behaving like NOP.
 */
public final class Cpu {
    private final MemoryBus bus;
    private final Timer timer;
    private final InterruptController interrupts;

    private int a, f, b, c, d, e, h, l;
    private int sp = 0xFFFE;
    private int pc;
    private boolean ime;
    private int imeEnableDelay;
    private boolean halted;
    private long totalMachineCycles;

    private static final int Z = 0x80, N = 0x40, H = 0x20, CARRY = 0x10;

    public Cpu(MemoryBus bus, Timer timer, InterruptController interrupts) {
        this.bus = bus;
        this.timer = timer;
        this.interrupts = interrupts;
    }

    public void reset() {
        a = 0x01; f = 0xB0; b = 0; c = 0x13; d = 0; e = 0xD8;
        h = 0x01; l = 0x4D; sp = 0xFFFE; pc = 0x0100;
        ime = false; imeEnableDelay = 0; halted = false; totalMachineCycles = 0;
    }

    public int step() {
        int pending = interrupts.pending();
        if (halted) {
            if (pending == 0) { advance(1); return 1; }
            halted = false;
        }
        if (ime && pending != 0) return serviceInterrupt();

        int opcodeAddress = pc;
        int opcode = fetch8();
        int cycles = execute(opcode);
        if (imeEnableDelay > 0 && --imeEnableDelay == 0) ime = true;
        advance(cycles);
        if (cycles <= 0) throw new IllegalStateException("Invalid cycle count for opcode");
        return cycles;
    }

    private int execute(int op) {
        // LD rr,d16
        if ((op & 0xCF) == 0x01) { setPair((op >>> 4) & 3, fetch16()); return 3; }
        // INC rr / DEC rr / ADD HL,rr
        if ((op & 0xCF) == 0x03) { int p=(op>>>4)&3; setPair(p, pair(p)+1); return 2; }
        if ((op & 0xCF) == 0x0B) { int p=(op>>>4)&3; setPair(p, pair(p)-1); return 2; }
        if ((op & 0xCF) == 0x09) { addHl(pair((op>>>4)&3)); return 2; }

        // INC r / DEC r / LD r,d8
        if ((op & 0xC7) == 0x04) { int r=(op>>>3)&7; int v=inc8(readR(r)); writeR(r,v); return r==6?3:1; }
        if ((op & 0xC7) == 0x05) { int r=(op>>>3)&7; int v=dec8(readR(r)); writeR(r,v); return r==6?3:1; }
        if ((op & 0xC7) == 0x06) { int r=(op>>>3)&7; writeR(r,fetch8()); return r==6?3:2; }

        // LD (BC/DE/HL+/-),A and reverse
        switch (op) {
            case 0x00: return 1; // NOP
            case 0x02: bus.write8(pair(0),a); return 2;
            case 0x12: bus.write8(pair(1),a); return 2;
            case 0x22: bus.write8(pair(2),a); setPair(2,pair(2)+1); return 2;
            case 0x32: bus.write8(pair(2),a); setPair(2,pair(2)-1); return 2;
            case 0x0A: a=bus.read8(pair(0)); return 2;
            case 0x1A: a=bus.read8(pair(1)); return 2;
            case 0x2A: a=bus.read8(pair(2)); setPair(2,pair(2)+1); return 2;
            case 0x3A: a=bus.read8(pair(2)); setPair(2,pair(2)-1); return 2;
            case 0x07: a=rotateLeftCircular(a,false); return 1;
            case 0x0F: a=rotateRightCircular(a,false); return 1;
            case 0x17: a=rotateLeftThroughCarry(a,false); return 1;
            case 0x1F: a=rotateRightThroughCarry(a,false); return 1;
            case 0x08: { int addr=fetch16(); bus.write16(addr,sp); return 5; }
            case 0x10: fetch8(); halted=true; return 1; // STOP (placeholder for speed switching)
            case 0x18: pc=(pc+(byte)fetch8())&0xFFFF; return 3;
            case 0x20: return jrCondition((f&Z)==0);
            case 0x28: return jrCondition((f&Z)!=0);
            case 0x30: return jrCondition((f&CARRY)==0);
            case 0x38: return jrCondition((f&CARRY)!=0);
            case 0x27: daa(); return 1;
            case 0x2F: a ^= 0xFF; f=(f& (Z|CARRY))|N|H; return 1;
            case 0x37: f=(f&Z)|CARRY; return 1;
            case 0x3F: f=(f&Z)|((f&CARRY)==0?CARRY:0); return 1;
            case 0xC3: pc=fetch16(); return 4;
            case 0xC2: return jpCondition((f&Z)==0);
            case 0xCA: return jpCondition((f&Z)!=0);
            case 0xD2: return jpCondition((f&CARRY)==0);
            case 0xDA: return jpCondition((f&CARRY)!=0);
            case 0xE9: pc=pair(2); return 1;
            case 0xCD: { int addr=fetch16(); push(pc); pc=addr; return 6; }
            case 0xC4: return callCondition((f&Z)==0);
            case 0xCC: return callCondition((f&Z)!=0);
            case 0xD4: return callCondition((f&CARRY)==0);
            case 0xDC: return callCondition((f&CARRY)!=0);
            case 0xC9: pc=pop(); return 4;
            case 0xD9: pc=pop(); ime=true; imeEnableDelay=0; return 4;
            case 0xC0: return retCondition((f&Z)==0);
            case 0xC8: return retCondition((f&Z)!=0);
            case 0xD0: return retCondition((f&CARRY)==0);
            case 0xD8: return retCondition((f&CARRY)!=0);
            case 0xF3: ime=false; imeEnableDelay=0; return 1;
            case 0xFB: imeEnableDelay=2; return 1;
            case 0x76: halted=true; return 1;
            case 0xF9: sp=pair(2); return 2;
            case 0xF8: { int n=(byte)fetch8(); setPair(2,addSpOffset(n)); return 3; }
            case 0xE8: { int n=(byte)fetch8(); sp=addSpOffset(n); return 4; }
            case 0xEA: bus.write8(fetch16(),a); return 4;
            case 0xFA: a=bus.read8(fetch16()); return 4;
            case 0xE0: bus.write8(0xFF00|fetch8(),a); return 3;
            case 0xF0: a=bus.read8(0xFF00|fetch8()); return 3;
            case 0xE2: bus.write8(0xFF00|c,a); return 2;
            case 0xF2: a=bus.read8(0xFF00|c); return 2;
            case 0xC5: push(pair(0)); return 4;
            case 0xD5: push(pair(1)); return 4;
            case 0xE5: push(pair(2)); return 4;
            case 0xF5: push((a<<8)|f); return 4;
            case 0xC1: setPair(0,pop()); return 3;
            case 0xD1: setPair(1,pop()); return 3;
            case 0xE1: setPair(2,pop()); return 3;
            case 0xF1: { int v=pop(); a=v>>>8; f=v&0xF0; return 3; }
            case 0xC6: add(fetch8()); return 2;
            case 0xCE: adc(fetch8()); return 2;
            case 0xD6: sub(fetch8()); return 2;
            case 0xDE: sbc(fetch8()); return 2;
            case 0xE6: and(fetch8()); return 2;
            case 0xEE: xor(fetch8()); return 2;
            case 0xF6: or(fetch8()); return 2;
            case 0xFE: cp(fetch8()); return 2;
            case 0xCB: return executeCb(fetch8());
            default:
                if (op >= 0x40 && op <= 0x7F) {
                    int dst=(op>>>3)&7, src=op&7;
                    if (op==0x76) { halted=true; return 1; }
                    writeR(dst,readR(src)); return (dst==6||src==6)?2:1;
                }
                if (op >= 0x80 && op <= 0xBF) {
                    int src=op&7, value=readR(src);
                    switch ((op>>>3)&7) {
                        case 0 -> add(value); case 1 -> adc(value); case 2 -> sub(value);
                        case 3 -> sbc(value); case 4 -> and(value); case 5 -> xor(value);
                        case 6 -> or(value); case 7 -> cp(value);
                    }
                    return src==6?2:1;
                }
                if ((op&0xC7)==0xC7) { push(pc); pc=op&0x38; return 4; }
                throw new UnsupportedOperationException(String.format("Opcode 0x%02X at 0x%04X is not implemented",op,(pc-1)&0xFFFF));
        }
    }

    private int executeCb(int op) {
        int r=op&7, group=op>>>6, bit=(op>>>3)&7, value=readR(r), result=value;
        if (group==0) {
            boolean carry;
            switch (bit) {
                case 0 -> { carry=(value&0x80)!=0; result=((value<<1)|(value>>>7))&0xFF; }
                case 1 -> { carry=(value&1)!=0; result=(value>>>1)|((value&1)<<7); }
                case 2 -> { carry=(value&0x80)!=0; result=((value<<1)|((f&CARRY)!=0?1:0))&0xFF; }
                case 3 -> { carry=(value&1)!=0; result=(value>>>1)|((f&CARRY)!=0?0x80:0); }
                case 4 -> { carry=(value&0x80)!=0; result=(value<<1)&0xFF; }
                case 5 -> { carry=(value&1)!=0; result=(value>>>1)|(value&0x80); }
                case 6 -> { carry=false; result=((value<<4)|(value>>>4))&0xFF; }
                default -> { carry=(value&1)!=0; result=value>>>1; }
            }
            f=(result==0?Z:0)|(carry?CARRY:0);
            writeR(r,result);
        } else if (group==1) {
            boolean zero=(value&(1<<bit))==0;
            f=(f&CARRY)|H|(zero?Z:0);
        } else if (group==2) writeR(r,value&~(1<<bit));
        else writeR(r,value|(1<<bit));
        return r==6?(group==1?3:4):2;
    }

    private int serviceInterrupt() {
        int bit=interrupts.highestPriorityBit();
        ime=false; imeEnableDelay=0; halted=false;
        interrupts.acknowledge(bit);
        push(pc); pc=interrupts.vectorFor(bit);
        advance(5);
        return 5;
    }
    private void advance(int machineCycles) { totalMachineCycles+=machineCycles; timer.tick(machineCycles*4); }
    private int fetch8() { int v=bus.read8(pc); pc=(pc+1)&0xFFFF; return v; }
    private int fetch16() { int lo=fetch8(); return lo|(fetch8()<<8); }
    private int pair(int p) { return switch(p){case 0->(b<<8)|c;case 1->(d<<8)|e;case 2->(h<<8)|l;default->sp;}; }
    private void setPair(int p,int v) { v&=0xFFFF; switch(p){case 0->{b=v>>>8;c=v&255;}case 1->{d=v>>>8;e=v&255;}case 2->{h=v>>>8;l=v&255;}default->sp=v;} }
    private int readR(int r) { return switch(r){case 0->b;case 1->c;case 2->d;case 3->e;case 4->h;case 5->l;case 6->bus.read8(pair(2));default->a;}; }
    private void writeR(int r,int v) { v&=255; switch(r){case 0->b=v;case 1->c=v;case 2->d=v;case 3->e=v;case 4->h=v;case 5->l=v;case 6->bus.write8(pair(2),v);default->a=v;} }
    private void push(int v) { sp=(sp-1)&0xFFFF;bus.write8(sp,v>>>8);sp=(sp-1)&0xFFFF;bus.write8(sp,v); }
    private int pop() { int lo=bus.read8(sp);sp=(sp+1)&0xFFFF;int hi=bus.read8(sp);sp=(sp+1)&0xFFFF;return lo|(hi<<8); }
    private int jrCondition(boolean condition) { int offset=(byte)fetch8(); if(condition){pc=(pc+offset)&0xFFFF;return 3;}return 2; }
    private int jpCondition(boolean condition) { int addr=fetch16();if(condition){pc=addr;return 4;}return 3; }
    private int callCondition(boolean condition) { int addr=fetch16();if(condition){push(pc);pc=addr;return 6;}return 3; }
    private int retCondition(boolean condition) { if(condition){pc=pop();return 5;}return 2; }
    private int inc8(int v) { int r=(v+1)&255;f=(f&CARRY)|(r==0?Z:0)|((v&15)==15?H:0);return r; }
    private int dec8(int v) { int r=(v-1)&255;f=(f&CARRY)|N|(r==0?Z:0)|((v&15)==0?H:0);return r; }
    private void add(int v) { int result=a+v;f=((result&255)==0?Z:0)|(((a&15)+(v&15)>15)?H:0)|(result>255?CARRY:0);a=result&255; }
    private void adc(int v) { int carry=(f&CARRY)!=0?1:0;int result=a+v+carry;f=((result&255)==0?Z:0)|(((a&15)+(v&15)+carry>15)?H:0)|(result>255?CARRY:0);a=result&255; }
    private void sub(int v) { int result=a-v;f=N|((result&255)==0?Z:0)|((a&15)<(v&15)?H:0)|(a<v?CARRY:0);a=result&255; }
    private void sbc(int v) { int carry=(f&CARRY)!=0?1:0;int result=a-v-carry;f=N|((result&255)==0?Z:0)|((a&15)<((v&15)+carry)?H:0)|(a<v+carry?CARRY:0);a=result&255; }
    private void and(int v) { a&=v;f=(a==0?Z:0)|H; }
    private void xor(int v) { a^=v;f=a==0?Z:0; }
    private void or(int v) { a|=v;f=a==0?Z:0; }
    private void cp(int v) { int old=a;sub(v);a=old; }
    private void addHl(int v) { int old=pair(2),result=old+v;f=(f&Z)|(((old&0xFFF)+(v&0xFFF)>0xFFF)?H:0)|(result>0xFFFF?CARRY:0);setPair(2,result); }
    private int addSpOffset(int n) { int unsigned=n&255;f=(((sp&15)+(unsigned&15)>15)?H:0)|(((sp&255)+unsigned>255)?CARRY:0);return (sp+n)&0xFFFF; }
    private int rotateLeftCircular(int v,boolean zeroFlag) { int carry=(v>>>7)&1;int r=((v<<1)|carry)&255;f=(zeroFlag&&r==0?Z:0)|(carry!=0?CARRY:0);return r; }
    private int rotateRightCircular(int v,boolean zeroFlag) { int carry=v&1;int r=(v>>>1)|(carry<<7);f=(zeroFlag&&r==0?Z:0)|(carry!=0?CARRY:0);return r; }
    private int rotateLeftThroughCarry(int v,boolean zeroFlag) { int carry=(v>>>7)&1;int r=((v<<1)|((f&CARRY)!=0?1:0))&255;f=(zeroFlag&&r==0?Z:0)|(carry!=0?CARRY:0);return r; }
    private int rotateRightThroughCarry(int v,boolean zeroFlag) { int carry=v&1;int r=(v>>>1)|((f&CARRY)!=0?0x80:0);f=(zeroFlag&&r==0?Z:0)|(carry!=0?CARRY:0);return r; }
    private void daa() {
        int correction=0;boolean carry=(f&CARRY)!=0;
        if((f&N)==0){if((f&H)!=0||(a&15)>9)correction|=6;if(carry||a>0x99){correction|=0x60;carry=true;}a=(a+correction)&255;}
        else {if((f&H)!=0)correction|=6;if(carry)correction|=0x60;a=(a-correction)&255;}
        f=(f&N)|(a==0?Z:0)|(carry?CARRY:0);
    }

    public int getA(){return a;} public int getF(){return f;} public int getB(){return b;} public int getC(){return c;}
    public int getD(){return d;} public int getE(){return e;} public int getH(){return h;} public int getL(){return l;}
    public int getSP(){return sp;} public int getPC(){return pc;} public boolean isIme(){return ime;}
    public boolean isHalted(){return halted;} public long getTotalMachineCycles(){return totalMachineCycles;}
    public void setPC(int value){pc=value&0xFFFF;} public void setSP(int value){sp=value&0xFFFF;}
    public void setA(int value){a=value&255;} public void setHL(int value){setPair(2,value);}
}
