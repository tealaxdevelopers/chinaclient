package dev.tealaxdev.china.mixin;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
//#if MC_1_21_8
//#else
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientLevel.class)
public interface ClientLevelAccessor {
   //#if MC_1_21_8
   //#else
   @Accessor("environmentAttributes")
   @Mutable
   void cnclient$setEnvironmentAttributes(EnvironmentAttributeSystem attributes);

   @Invoker("addEnvironmentAttributeLayers")
   EnvironmentAttributeSystem.Builder cnclient$addEnvironmentAttributeLayers(EnvironmentAttributeSystem.Builder builder);

   //#endif
   @Accessor("blockStatePredictionHandler")
   BlockStatePredictionHandler getPendingUpdateManager();
}
