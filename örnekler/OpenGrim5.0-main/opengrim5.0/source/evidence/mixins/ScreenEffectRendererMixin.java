 

















package grim.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import grim.modules.visuals.AntiBlind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.renderer.ScreenEffectRenderer")
public abstract class ScreenEffectRendererMixin {
    
    
    
    private static void onReturnGetInWallBlockState(CallbackInfoReturnable callbackInfoReturnable, BlockPos.MutableBlockPos mutableBlockPos) {
        pos = mutableBlockPos.immutable();
    }

    
    
    private static Material.Baked wrapGetParticleMaterialProxy(BlockStateModelSet blockStateModelSet, BlockState blockState, Operation operation, Player player) {
        Level level;
        if (pos != null && (level = player.level()) instanceof BlockAndTintGetter) {
            BlockAndTintGetter blockAndTintGetter = (BlockAndTintGetter)level;
            level = blockStateModelSet.getParticleMaterial(blockState, blockAndTintGetter, pos);
            pos = null;
            return level;
        }
        return (Material.Baked)operation.call(new Object[]{blockStateModelSet, blockState});
    }

    
    
    private static Material.Baked bridge19(BlockStateModelSet blockStateModelSet, BlockState blockState, Operation operation, LocalRef localRef) {
        return ScreenEffectRenderer.wrapGetParticleMaterialProxy(blockStateModelSet, blockState, operation, (Player)((Object)localRef.get()));
    }

    
    
    public void submit(boolean bl, boolean bl2, float f, SubmitNodeCollector submitNodeCollector, boolean bl3) {
        PoseStack poseStack = new PoseStack();
        Player player = this.minecraft.player;
        if (bl && !bl2) {
            BlockStateModelSet blockStateModelSet;
            BlockState blockState = ScreenEffectRenderer.getViewBlockingState(player);
            if (blockState != null) {
                blockStateModelSet = this.minecraft.getModelManager().getBlockStateModelSet();
                BlockState blockState2 = blockState;
                BlockStateModelSet blockStateModelSet2 = blockStateModelSet;
                Operation operation = objectArray -> {
                    WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.renderer.block.BlockStateModelSet, net.minecraft.world.level.block.state.BlockState]");
                    return ((BlockStateModelSet)objectArray[0]).getParticleMaterial((BlockState)objectArray[1]);
                };
                LocalRefImpl localRefImpl = new LocalRefImpl();
                localRefImpl.init((Object)player);
                player = (Player)((Object)localRefImpl.dispose());
                TextureAtlasSprite textureAtlasSprite = ScreenEffectRenderer.bridge19(blockStateModelSet2, blockState2, operation, (LocalRef)localRefImpl).sprite();
                ScreenEffectRenderer.submitBlockSprite(textureAtlasSprite, poseStack, submitNodeCollector, -15132391);
            }
            if (!this.minecraft.player.isSpectator()) {
                if (this.minecraft.player.isEyeInFluid(FluidTags.WATER)) {
                    ScreenEffectRenderer.submitWater(this.minecraft, poseStack, submitNodeCollector);
                }
                if (this.minecraft.player.isOnFire()) {
                    blockStateModelSet = this.sprites.get(ModelBakery.FIRE_1);
                    ScreenEffectRenderer.submitFire(poseStack, submitNodeCollector, (TextureAtlasSprite)blockStateModelSet);
                }
            }
        }
        if (!bl3) {
            this.renderItemActivationAnimation(poseStack, f, submitNodeCollector);
        }
    }

    
    private static void submitFire(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite textureAtlasSprite) {
        CancellableEvent event = new CancellableEvent(true);
        AntiBlind u_2 = (AntiBlind)GrimBridge.H(AntiBlind.class);
        if (u_2 != null && u_2.L() && u_2.J().P()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.fireScreenEffect((Identifier)textureAtlasSprite.atlasLocation()), (pose, vertexConsumer) -> {
            Matrix4f matrix4f = new Matrix4f();
            matrix4f.set((Matrix4fc)pose.pose());
            matrix4f.translate(0.24f, -0.3f, 0.0f);
            matrix4f.rotateY(-0.17453292f);
            ScreenEffectRenderer.buildFireQuad(textureAtlasSprite, vertexConsumer, matrix4f);
            matrix4f.set((Matrix4fc)pose.pose());
            matrix4f.translate(-0.24f, -0.3f, 0.0f);
            matrix4f.rotateY(0.17453292f);
            ScreenEffectRenderer.buildFireQuad(textureAtlasSprite, vertexConsumer, matrix4f);
        });
    }

    
    private static BlockState getViewBlockingState(Player player) {
        if (player.noPhysics) {
            return null;
        }
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 8; ++i) {
            mutableBlockPos.set(player.getX() + (double)(((float)((i >> 0) % 2) - 0.5f) * player.getBbWidth() * 0.8f), player.getEyeY() + (double)(((float)((i >> 1) % 2) - 0.5f) * 0.1f * player.getScale()), player.getZ() + (double)(((float)((i >> 2) % 2) - 0.5f) * player.getBbWidth() * 0.8f));
            BlockState blockState = player.level().getBlockState((BlockPos)mutableBlockPos);
            if (blockState.getRenderShape() == RenderShape.INVISIBLE || !blockState.isViewBlocking((BlockGetter)player.level(), (BlockPos)mutableBlockPos)) continue;
            ScreenEffectRenderer.onReturnGetInWallBlockState(null, mutableBlockPos);
            return blockState;
        }
        return null;
    }

    
    private static void submitWater(Minecraft minecraft, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        CancellableEvent event = new CancellableEvent(true);
        AntiBlind u_2 = (AntiBlind)GrimBridge.H(AntiBlind.class);
        if (u_2 != null && u_2.L() && u_2.T().P()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        LocalPlayer localPlayer = minecraft.player;
        BlockPos blockPos = BlockPos.containing((Position)localPlayer.getEyePosition());
        float f = Lightmap.getBrightness(localPlayer.level().dimensionType(), localPlayer.level().getMaxLocalRawBrightness(blockPos));
        int n = ARGB.colorFromFloat((float)0.1f, (float)f, (float)f, (float)f);
        float f2 = -localPlayer.getYRot() / 64.0f;
        float f3 = localPlayer.getXRot() / 64.0f;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect((Identifier)UNDERWATER_LOCATION), (pose, vertexConsumer) -> {
            float f3 = 4.0f;
            ScreenEffectRenderer.buildQuad(vertexConsumer, pose.pose(), -1.0f, -1.0f, 1.0f, 1.0f, -0.5f, f2 + 4.0f, f3 + 4.0f, f2, f3, n);
        });
    }

    
    private static void submitBlockSprite(TextureAtlasSprite textureAtlasSprite, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        CancellableEvent event = new CancellableEvent(true);
        AntiBlind u_2 = (AntiBlind)GrimBridge.H(AntiBlind.class);
        if (u_2 != null && u_2.L() && u_2.E().P()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect((Identifier)textureAtlasSprite.atlasLocation()), (pose, vertexConsumer) -> ScreenEffectRenderer.buildSpriteQuad(vertexConsumer, pose.pose(), textureAtlasSprite, -1.0f, -1.0f, 1.0f, 1.0f, -0.5f, n));
    }

}
