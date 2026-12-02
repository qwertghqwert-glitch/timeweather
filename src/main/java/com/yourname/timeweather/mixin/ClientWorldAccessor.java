package com.yourname.timeweather.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientWorld.class)
public interface ClientWorldAccessor {
    @Accessor("rainLevel")
    void setRainLevel(float level);

    @Accessor("thunderLevel")
    void setThunderLevel(float level);

    @Accessor("dayTime")
    void setDayTime(long time);
}
