package com.frozican.gameboy.graphics;

/**
 * Hardware-facing contract for the DMG Pixel Processing Unit (PPU).
 *
 * The PPU advances in Game Boy T-cycles and produces a 160x144 framebuffer.
 * Implementations should own LCD/STAT registers, VRAM/OAM access rules,
 * scanline timing, tile/sprite rendering and LCD-related interrupt requests.
 *
 * The framebuffer uses 32-bit ARGB pixels. A DMG implementation should use
 * opaque grayscale shades; the exact shade palette can be selected by the
 * frontend or a future emulator configuration.
 */
public interface Ppu {

    int SCREEN_WIDTH = 160;
    int SCREEN_HEIGHT = 144;
    int FRAMEBUFFER_SIZE = SCREEN_WIDTH * SCREEN_HEIGHT;

    /** LCD mode reported by the STAT register. */
    enum Mode {
        HBLANK,
        VBLANK,
        OAM_SCAN,
        DRAWING
    }

    /**
     * Advances the PPU by the supplied number of T-cycles.
     *
     * @param tCycles number of elapsed T-cycles; must not be negative
     */
    void tick(int tCycles);

    /**
     * Copies the most recently rendered frame into the supplied array.
     * Pixels are row-major ARGB values, with the top-left pixel at index 0.
     *
     * @param destination array with at least FRAMEBUFFER_SIZE elements
     */
    void copyFrameBufferTo(int[] destination);

    /** Returns the number of completed frames since this PPU was created. */
    long getFrameNumber();

    /** Returns the current LCD mode. */
    Mode getMode();

    /** Returns whether the LCD is currently enabled. */
    boolean isLcdEnabled();
}
