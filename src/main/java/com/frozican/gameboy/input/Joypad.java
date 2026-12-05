package com.frozican.gameboy.input;

/**
 * Hardware-facing contract for the Game Boy joypad (JOYP, address 0xFF00).
 *
 * Implementations own button state, selection bits and falling-edge interrupt
 * detection. A newly pressed button that makes a selected JOYP line go from
 * high to low must request the joypad interrupt through the memory bus.
 *
 * UI keyboard/controller bindings should call setButtonPressed; they must not
 * write directly to the emulated JOYP register.
 */
public interface Joypad {

    /**
     * Updates the physical state of one button.
     *
     * @param button button to update
     * @param pressed true while the button is held down, false after release
     */
    void setButtonPressed(Button button, boolean pressed);

    /**
     * Returns whether a physical button is currently held down.
     */
    boolean isButtonPressed(Button button);

    /**
     * Reads the JOYP register (0xFF00), including its hardware-defined upper
     * bits and the currently selected button/direction lines.
     *
     * @return an unsigned 8-bit register value
     */
    int readRegister();

    /**
     * Writes the JOYP register. Only the selection bits (bits 4 and 5) are
     * writable; button-line bits are determined by the current button state.
     *
     * @param value value to write; only the low eight bits are considered
     */
    void writeRegister(int value);
}
