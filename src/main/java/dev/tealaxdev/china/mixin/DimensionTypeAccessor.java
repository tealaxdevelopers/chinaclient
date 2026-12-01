package dev.tealaxdev.china.mixin;

//#if MC_1_21_8
import java.util.OptionalLong;
//#endif
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DimensionType.class)
public interface DimensionTypeAccessor {
//#if MC_1_21_8
   @Accessor("fixedTime")
   @Mutable
   void cnclient$setFixedTime(OptionalLong fixedTime);
//#else
   @Accessor("hasFixedTime")
   @Mutable
   void cnclient$setFixedTime(boolean hasFixedTime);
//#endif
}
