package com.yourname.timeweather.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientWorld.class)
public interface ClientWorldAccessor {
    @Accessor("field_217429_h") // rainLevel
    void setRainLevel(float level);

    @Accessor("field_217430_i") // thunderLevel
    void setThunderLevel(float level);
}
