package io.github.nicolasgoyon.runesmith.gametest;

import io.github.nicolasgoyon.runesmith.Runesmith;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;

/** In-game tests for the start of the mod. */
public final class StartupGameTests {
    private StartupGameTests() {
    }

    /** The server loads the mod. */
    @GameTest(template = "empty", timeoutTicks = 20)
    public static void modIsLoaded(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded(Runesmith.MOD_ID), "The mod must be loaded");
        helper.succeed();
    }
}
