/*
 * ImmediatelyFast - https://github.com/RaphiMC/ImmediatelyFast
 * Copyright (C) 2023 RK_01/RaphiMC and contributors
 * Modified in December 2026: backported to Minecraft 1.16.1.
 * Licensed under the GNU LGPL, version 3 or later. See LICENSE.
 */
package net.raphimc.immediatelyfast.injection.mixins;

import net.minecraft.client.gui.hud.DebugHud;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.feature.BufferBuilderPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = DebugHud.class, priority = 9999)
public abstract class MixinDebugHud {

    @Inject(method = "getRightText", at = @At("RETURN"))
    private void appendAllocationInfo(CallbackInfoReturnable<List<String>> cir) {
        if (ImmediatelyFast.config.dont_add_info_into_debug_hud) return;

        cir.getReturnValue().add("");
        cir.getReturnValue().add("ImmediatelyFast");
        cir.getReturnValue().add("Buffer Pool: " + BufferBuilderPool.getAllocatedSize());
    }

}
