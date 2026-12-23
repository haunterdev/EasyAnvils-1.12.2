package com.xy.easyanvils.mixin;

import com.xy.easyanvils.config.EasyAnvilsConfig;
import com.xy.easyanvils.util.FormattingHelper;

import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.ChatAllowedCharacters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Lets the server accept the 50-character anvil names the screen allows. Vanilla's "MC|ItemName"
 * handler ignores any name longer than 35 characters, so without this a long name typed in the
 * anvil never reached the item. 35 is the only such constant in processCustomPayload.
 *
 * The same handler strips section signs. An item that already has a formatted name sends that name back
 * as soon as it goes in the anvil, so stripping it would rename the item to the bare codes.
 */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer {

    // require = 0: a mod that already rewrote this check keeps its own limit instead of a crash.
    @ModifyConstant(method = "processCustomPayload", constant = @Constant(intValue = 35), require = 0)
    private int easyanvils$itemNameLength(int vanilla) {
        return EasyAnvilsConfig.longerItemNames ? 50 : vanilla;
    }

    @Redirect(
        method = "processCustomPayload",
        slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=MC|ItemName")),
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ChatAllowedCharacters;filterAllowedCharacters(Ljava/lang/String;)Ljava/lang/String;", ordinal = 0),
        require = 0
    )
    private String easyanvils$keepFormatting(String name) {
        return EasyAnvilsConfig.renamingSupportsFormatting
                ? FormattingHelper.filterText(name)
                : ChatAllowedCharacters.filterAllowedCharacters(name);
    }
}
