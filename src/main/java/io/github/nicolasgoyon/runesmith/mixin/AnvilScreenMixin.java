package io.github.nicolasgoyon.runesmith.mixin;

import io.github.nicolasgoyon.runesmith.anvil.AnvilRules;
import io.github.nicolasgoyon.runesmith.client.CostLabelLayout;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The anvil screen. With the anvil rules of Runesmith, the screen never shows "Too Expensive!": it shows the
 * cost, in red when the player does not have enough levels. When the full cost text covers the inventory label, the
 * screen shows a short text.
 */
@Mixin(AnvilScreen.class)
// Mixin calls the injected methods. The constructor is necessary for the compiler only.
@SuppressWarnings("UnusedMethod")
abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {
    /** Translation key of the short cost text. */
    private static final String SHORT_COST_KEY = "runesmith.anvil.costShort";

    private AnvilScreenMixin(AnvilMenu menu, Inventory inventory, Component title, ResourceLocation background) {
        super(menu, inventory, title, background);
    }

    @ModifyConstant(method = "renderLabels", constant = @Constant(intValue = 40))
    private int runesmith$noTooExpensive(int limit) {
        return AnvilRules.isEnabled() ? Integer.MAX_VALUE : limit;
    }

    @Redirect(
            method = "renderLabels",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)"
                            + "Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent runesmith$costText(String key, Object[] args) {
        MutableComponent full = Component.translatable(key, args);
        int labelRight = this.inventoryLabelX + this.font.width(this.playerInventoryTitle);
        if (CostLabelLayout.useFullText(this.imageWidth, labelRight, this.font.width(full))) {
            return full;
        }
        return Component.translatable(SHORT_COST_KEY, args);
    }
}
