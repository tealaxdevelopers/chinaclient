 
















package net.minecraft.client.renderer;

import a._P;
import a.u_;
import b.b;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class ScreenEffectRenderer {
    private static final Identifier UNDERWATER_LOCATION = Identifier.withDefaultNamespace((String)"textures/misc/underwater.png");
    private final Minecraft minecraft;
    private final SpriteGetter sprites;
    public static final int ITEM_ACTIVATION_ANIMATION_LENGTH = 40;
    private ItemStack itemActivationItem;
    private int itemActivationTicks;
    private float itemActivationOffX;
    private float itemActivationOffY;
    private static BlockPos pos;

    public ScreenEffectRenderer(Minecraft minecraft, SpriteGetter spriteGetter) {
        this.minecraft = minecraft;
        this.sprites = spriteGetter;
    }

    public void tick() {
        if (this.itemActivationTicks > 0) {
            --this.itemActivationTicks;
            if (this.itemActivationTicks == 0) {
                this.itemActivationItem = null;
            }
        }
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
                TextureAtlasSprite textureAtlasSprite = ScreenEffectRenderer.wrapOperation$znn000$fabric-renderer-api-v1$getParticleMaterialProxy$mixinextras$bridge$19(blockStateModelSet2, blockState2, operation, (LocalRef)localRefImpl).sprite();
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

    public void resetItemActivation() {
        this.itemActivationItem = null;
    }

    public void displayItemActivation(ItemStack itemStack, RandomSource randomSource) {
        this.itemActivationItem = itemStack;
        this.itemActivationTicks = 40;
        this.itemActivationOffX = randomSource.nextFloat() * 2.0f - 1.0f;
        this.itemActivationOffY = randomSource.nextFloat() * 2.0f - 1.0f;
    }

    
    private static void handler$znn000$fabric-renderer-api-v1$onReturnGetInWallBlockState(CallbackInfoReturnable callbackInfoReturnable, BlockPos.MutableBlockPos mutableBlockPos) {
        pos = mutableBlockPos.immutable();
    }

    
    private static Material.Baked wrapOperation$znn000$fabric-renderer-api-v1$getParticleMaterialProxy(BlockStateModelSet blockStateModelSet, BlockState blockState, Operation operation, Player player) {
        Level level;
        if (pos != null && (level = player.level()) instanceof BlockAndTintGetter) {
            BlockAndTintGetter blockAndTintGetter = (BlockAndTintGetter)level;
            level = blockStateModelSet.getParticleMaterial(blockState, blockAndTintGetter, pos);
            pos = null;
            return level;
        }
        return (Material.Baked)operation.call(new Object[]{blockStateModelSet, blockState});
    }

    private void renderItemActivationAnimation(PoseStack poseStack, float f, SubmitNodeCollector submitNodeCollector) {
        if (this.itemActivationItem == null || this.itemActivationTicks <= 0) {
            return;
        }
        int n = 40 - this.itemActivationTicks;
        float f2 = ((float)n + f) / 40.0f;
        float f3 = f2 * f2;
        float f4 = f2 * f3;
        float f5 = 10.25f * f4 * f3 - 24.95f * f3 * f3 + 25.5f * f4 - 13.8f * f3 + 4.0f * f2;
        float f6 = f5 * (float)Math.PI;
        WindowRenderState windowRenderState = this.minecraft.gameRenderer.gameRenderState().windowRenderState;
        float f7 = (float)windowRenderState.width / (float)windowRenderState.height;
        float f8 = this.itemActivationOffX * 0.3f * f7;
        float f9 = this.itemActivationOffY * 0.3f;
        poseStack.pushPose();
        poseStack.translate(f8 * Mth.abs((float)Mth.sin((double)(f6 * 2.0f))), f9 * Mth.abs((float)Mth.sin((double)(f6 * 2.0f))), -10.0f + 9.0f * Mth.sin((double)f6));
        float f10 = 0.8f;
        poseStack.scale(0.8f, 0.8f, 0.8f);
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(900.0f * Mth.abs((float)Mth.sin((double)f6))));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(6.0f * Mth.cos((double)(f2 * 8.0f))));
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(6.0f * Mth.cos((double)(f2 * 8.0f))));
        this.minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
        ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
        this.minecraft.getItemModelResolver().updateForTopItem(itemStackRenderState, this.itemActivationItem, ItemDisplayContext.FIXED, (Level)this.minecraft.level, null, 0);
        itemStackRenderState.submit(poseStack, submitNodeCollector, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static Material.Baked wrapOperation$znn000$fabric-renderer-api-v1$getParticleMaterialProxy$mixinextras$bridge$19(BlockStateModelSet blockStateModelSet, BlockState blockState, Operation operation, LocalRef localRef) {
        return ScreenEffectRenderer.wrapOperation$znn000$fabric-renderer-api-v1$getParticleMaterialProxy(blockStateModelSet, blockState, operation, (Player)((Object)localRef.get()));
    }

    private static void submitFire(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite textureAtlasSprite) {
        b b2 = new b(true);
        u_ u_2 = (u_)_P.H(u_.class);
        if (u_2 != null && u_2.L() && u_2.J().P()) {
            b2.c(true);
        }
        if (b2.a()) {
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

    private static void buildQuad(VertexConsumer vertexConsumer, Matrix4f matrix4f, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, int n) {
        vertexConsumer.addVertex((Matrix4fc)matrix4f, f, f2, f5).setUv(f6, f7).setColor(n);
        vertexConsumer.addVertex((Matrix4fc)matrix4f, f3, f2, f5).setUv(f8, f7).setColor(n);
        vertexConsumer.addVertex((Matrix4fc)matrix4f, f3, f4, f5).setUv(f8, f9).setColor(n);
        vertexConsumer.addVertex((Matrix4fc)matrix4f, f, f4, f5).setUv(f6, f9).setColor(n);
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
            ScreenEffectRenderer.handler$znn000$fabric-renderer-api-v1$onReturnGetInWallBlockState(null, mutableBlockPos);
            return blockState;
        }
        return null;
    }

    private static void buildFireQuad(TextureAtlasSprite textureAtlasSprite, VertexConsumer vertexConsumer, Matrix4f matrix4f) {
        float f = 1.0f;
        ScreenEffectRenderer.buildSpriteQuad(vertexConsumer, matrix4f, textureAtlasSprite, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, -436207617);
    }

    private static void submitWater(Minecraft minecraft, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        b b2 = new b(true);
        u_ u_2 = (u_)_P.H(u_.class);
        if (u_2 != null && u_2.L() && u_2.T().P()) {
            b2.c(true);
        }
        if (b2.a()) {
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

    private static void buildSpriteQuad(VertexConsumer vertexConsumer, Matrix4f matrix4f, TextureAtlasSprite textureAtlasSprite, float f, float f2, float f3, float f4, float f5, int n) {
        ScreenEffectRenderer.buildQuad(vertexConsumer, matrix4f, f, f2, f3, f4, f5, textureAtlasSprite.getU1(), textureAtlasSprite.getV1(), textureAtlasSprite.getU0(), textureAtlasSprite.getV0(), n);
    }

    private static void submitBlockSprite(TextureAtlasSprite textureAtlasSprite, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        b b2 = new b(true);
        u_ u_2 = (u_)_P.H(u_.class);
        if (u_2 != null && u_2.L() && u_2.E().P()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect((Identifier)textureAtlasSprite.atlasLocation()), (pose, vertexConsumer) -> ScreenEffectRenderer.buildSpriteQuad(vertexConsumer, pose.pose(), textureAtlasSprite, -1.0f, -1.0f, 1.0f, 1.0f, -0.5f, n));
    }
}
