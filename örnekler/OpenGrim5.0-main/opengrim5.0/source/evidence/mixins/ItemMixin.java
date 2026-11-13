 

















package grim.mixins;

import a.P2;
import grim.mixin.Mixin;
import net.fabricmc.fabric.impl.item.FabricItemInternals;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.world.item.Item")
public abstract class ItemMixin {
    
    
    
    private void onConstruct(Properties properties, CallbackInfo callbackInfo) {
        FabricItemInternals.onBuild((Properties)properties, (Item)this);
    }

    
    
    private void recovered$init(Properties properties) {
        String string;
        this.builtInRegistryHolder = BuiltInRegistries.ITEM.createIntrusiveHolder((Object)this);
        this.descriptionId = properties.effectiveDescriptionId();
        DataComponentInitializers.Initializer initializer = properties.finalizeInitializer((Component)Component.translatable((String)this.descriptionId), properties.effectiveModel());
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(properties.itemIdOrThrow(), initializer);
        this.craftingRemainingItem = properties.craftingRemainingItem;
        this.requiredFeatures = properties.requiredFeatures;
        if (SharedConstants.IS_RUNNING_IN_IDE && !(string = this.getClass().getSimpleName()).endsWith("Item")) {
            LOGGER.error("Item classes should end with Item and {} doesn't.", (Object)string);
        }
        this.onConstruct(properties, null);
    }

    
    protected static BlockHitResult getPlayerPOVHitResult(Level level, Player player, ClipContext.Fluid fluid) {
        Vec3 vec3 = player.getEyePosition();
        Player player2 = player;
        Player player3 = player;
        Vec3 vec32 = vec3.add(player.calculateViewVector(P2.C((Player)player2), P2.g((Player)player3)).scale(player.blockInteractionRange()));
        return level.clip(new ClipContext(vec3, vec32, ClipContext.Block.OUTLINE, fluid, (Entity)((Object)player)));
    }

}
