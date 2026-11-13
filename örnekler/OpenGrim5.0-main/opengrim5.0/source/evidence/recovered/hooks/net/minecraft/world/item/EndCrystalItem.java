 
















package net.minecraft.world.item;

import a.Li;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public class EndCrystalItem
extends Item {
    public EndCrystalItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        double d;
        double d2;
        BlockPos blockPos;
        Level level = useOnContext.getLevel();
        BlockState blockState = level.getBlockState(blockPos = useOnContext.getClickedPos());
        if (!blockState.is((Object)Blocks.OBSIDIAN) && !blockState.is((Object)Blocks.BEDROCK)) {
            return InteractionResult.FAIL;
        }
        BlockPos blockPos2 = blockPos.above();
        if (!level.isEmptyBlock(blockPos2)) {
            return InteractionResult.FAIL;
        }
        double d3 = blockPos2.getX();
        List list = level.getEntities(null, new AABB(d3, d2 = (double)blockPos2.getY(), d = (double)blockPos2.getZ(), d3 + 1.0, d2 + 2.0, d + 1.0));
        if (!list.isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            EndCrystal endCrystal = new EndCrystal(level, d3 + 0.5, d2, d + 0.5);
            endCrystal.setShowBottom(false);
            level.addFreshEntity((Entity)endCrystal);
            level.gameEvent((Entity)((Object)useOnContext.getPlayer()), (Holder)GameEvent.ENTITY_PLACE, blockPos2);
            EnderDragonFight enderDragonFight = serverLevel.getDragonFight();
            if (enderDragonFight != null) {
                enderDragonFight.tryRespawn();
            }
        }
        int n = 1;
        ItemStack itemStack = useOnContext.getItemInHand();
        Li.M(itemStack, n);
        return InteractionResult.SUCCESS;
    }
}
