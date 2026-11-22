package dev.tealaxdev.china.mixin;

import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientboundSetTimePacket.class)
public interface ClientboundSetTimePacketAccessor {
   @Mutable
   @Accessor("gameTime")
   void setTime(long gameTime);

}
