package com.xy.easyanvils.mixin;

import com.xy.easyanvils.config.EasyAnvilsConfig;
import com.xy.easyanvils.util.FormattingHelper;

import net.minecraft.inventory.ContainerRepair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Turns the ampersand codes in a typed anvil name into formatting before anything reads the name, so
 * renamingSupportsFormatting works whoever computes the result: Easy Anvils' own cost rules, vanilla
 * (customAnvilCosts off) or another anvil mod.
 */
@Mixin(ContainerRepair.class)
public abstract class MixinContainerRepairName {

    @ModifyVariable(method = "updateItemName", at = @At("HEAD"), argsOnly = true)
    private String easyanvils$formatName(String name) {
        return EasyAnvilsConfig.renamingSupportsFormatting ? FormattingHelper.toFormattingCodes(name) : name;
    }
}
