/*
 * ImmediatelyFast - https://github.com/RaphiMC/ImmediatelyFast
 * Copyright (C) 2023 RK_01/RaphiMC and contributors
 * Modified in December 2026: backported to Minecraft 1.16.1.
 * Licensed under the GNU LGPL, version 3 or later. See LICENSE.
 */
package net.raphimc.immediatelyfast.injection.mixins;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/** Only applied when experimental_disable_error_checking is enabled. */
@Mixin(value = GL11.class, remap = false)
public abstract class MixinGL11 {

    /**
     * @author RK_01
     * @reason Disable error checking
     */
    @Overwrite
    public static int glGetError() {
        return GL11.GL_NO_ERROR;
    }

}
