package com.frozican.gameboy.input;

/**
 * The eight physical buttons on the original Game Boy.
 *
 * Button order is intentionally independent from the JOYP register bit order;
 * the joypad implementation is responsible for translating between them.
 */
public enum Button {
    RIGHT,
    LEFT,
    UP,
    DOWN,
    A,
    B,
    SELECT,
    START
}
