package io.github.nicolasgoyon.runesmith.client;

/**
 * Layout of the cost text of the anvil screen. The screen draws the cost text at the right side of the panel, on a
 * dark background, on the same line as the label of the player inventory. A cost with many digits makes the text
 * wide. This class selects the full text when the background stays at the right of the label, else the short text.
 *
 * <p>All values are in GUI pixels, from the left edge of the panel. The widths include the space after the last
 * letter, as {@code Font.width} gives them.
 */
public final class CostLabelLayout {
    /** Pixels between the right edge of the panel and the right edge of the cost background. */
    static final int RIGHT_MARGIN = 8;

    /** Pixels between the left edge of the cost background and the left edge of the text. */
    static final int TEXT_PADDING = 4;

    private CostLabelLayout() {}

    /**
     * Gives the left edge of the cost background, as the vanilla screen draws it.
     *
     * @param panelWidth the width of the panel ({@code imageWidth})
     * @param textWidth the width of the cost text
     * @return the left edge of the background
     */
    public static int backgroundLeft(int panelWidth, int textWidth) {
        return panelWidth - RIGHT_MARGIN - TEXT_PADDING - textWidth;
    }

    /**
     * Tells if a cost text fits at the right of the inventory label.
     *
     * @param panelWidth the width of the panel
     * @param labelRight the right edge of the inventory label ({@code inventoryLabelX} plus the label width)
     * @param textWidth the width of the cost text
     * @return true when the background does not cover the label
     */
    public static boolean fits(int panelWidth, int labelRight, int textWidth) {
        return backgroundLeft(panelWidth, textWidth) >= labelRight;
    }

    /**
     * Selects the cost text to draw.
     *
     * @param panelWidth the width of the panel
     * @param labelRight the right edge of the inventory label
     * @param fullWidth the width of the full text, for example "Enchantment Cost: 513"
     * @return true to draw the full text, false to draw the short text, for example "Cost: 513"
     */
    public static boolean useFullText(int panelWidth, int labelRight, int fullWidth) {
        return fits(panelWidth, labelRight, fullWidth);
    }
}
