package io.github.nicolasgoyon.runesmith.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CostLabelLayoutTest {
    /** Width of the vanilla anvil panel. */
    private static final int PANEL_WIDTH = 176;

    /** X position of the inventory label of the vanilla container screens. */
    private static final int LABEL_X = 8;

    /** Largest cost: the menu sends the cost to the client as a short. */
    private static final int MAX_COST = 32_767;

    /**
     * Width of a text in the default font of the game, with the space after each letter. Most letters of the font
     * are 5 pixels wide, plus 1 pixel of space.
     */
    static int width(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += switch (text.charAt(i)) {
                case 'i', '!', '.', ',', ':', ';', '|', '\'' -> 2;
                case 'l', '`' -> 3;
                case ' ', 't', 'I', '[', ']', '(', ')', '{', '}', '"', '*' -> 4;
                case 'f', 'k', '<', '>' -> 5;
                case '@', '~' -> 7;
                default -> 6;
            };
        }
        return width;
    }

    private static String langValue(String language, String key) throws IOException {
        try (InputStream in = CostLabelLayoutTest.class.getResourceAsStream(
                "/assets/runesmith/lang/" + language + ".json")) {
            assertNotNull(in, language);
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Matcher matcher = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
            assertTrue(matcher.find(), key);
            return matcher.group(1);
        }
    }

    /** Gives the text that the screen draws, with the vanilla full text and the short text of the mod. */
    private static String drawnText(String language, String fullPattern, String label, String digits)
            throws IOException {
        String full = fullPattern.replace("%s", digits);
        int labelRight = LABEL_X + width(label);
        if (CostLabelLayout.useFullText(PANEL_WIDTH, labelRight, width(full))) {
            return full;
        }
        return langValue(language, "runesmith.anvil.costShort").replace("%s", digits);
    }

    // The full texts and the inventory labels are the vanilla texts of the game.
    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                "en_us|Enchantment Cost: %s|Inventory|1",
                "en_us|Enchantment Cost: %s|Inventory|2",
                "en_us|Enchantment Cost: %s|Inventory|3",
                "en_us|Enchantment Cost: %s|Inventory|4",
                "en_us|Enchantment Cost: %s|Inventory|5",
                "fr_fr|Coût : %s|Inventaire|1",
                "fr_fr|Coût : %s|Inventaire|2",
                "fr_fr|Coût : %s|Inventaire|3",
                "fr_fr|Coût : %s|Inventaire|4",
                "fr_fr|Coût : %s|Inventaire|5"
            })
    void costTextDoesNotCoverTheInventoryLabel(String language, String fullPattern, String label, int digits)
            throws IOException {
        String text = drawnText(language, fullPattern, label, "8".repeat(digits));
        int labelRight = LABEL_X + width(label);
        int left = CostLabelLayout.backgroundLeft(PANEL_WIDTH, width(text));
        assertTrue(left >= labelRight, text + ": background at " + left + ", label to " + labelRight);
    }

    @Test
    void largestCostFitsInEnglish() throws IOException {
        String text = drawnText("en_us", "Enchantment Cost: %s", "Inventory", Integer.toString(MAX_COST));
        assertTrue(CostLabelLayout.fits(PANEL_WIDTH, LABEL_X + width("Inventory"), width(text)), text);
    }

    @Test
    void twoDigitsKeepTheFullEnglishText() {
        assertTrue(CostLabelLayout.useFullText(
                PANEL_WIDTH, LABEL_X + width("Inventory"), width("Enchantment Cost: 39")));
    }

    @Test
    void threeDigitsUseTheShortEnglishText() {
        assertFalse(CostLabelLayout.useFullText(
                PANEL_WIDTH, LABEL_X + width("Inventory"), width("Enchantment Cost: 513")));
    }

    @Test
    void frenchKeepsTheFullTextForTheLargestCost() {
        assertTrue(CostLabelLayout.useFullText(
                PANEL_WIDTH, LABEL_X + width("Inventaire"), width("Coût : " + MAX_COST)));
    }

    @Test
    void backgroundMatchesTheVanillaPosition() {
        // The vanilla screen draws the text at imageWidth - 8 - width - 2 and the background 2 pixels to the left.
        int textWidth = width("Enchantment Cost: 513");
        assertEquals(PANEL_WIDTH - 8 - textWidth - 2 - 2, CostLabelLayout.backgroundLeft(PANEL_WIDTH, textWidth));
    }
}
