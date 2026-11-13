 
















package net.minecraft.client.renderer.block;

import a.Ro;
import a.Yf;
import b.b;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.impl.client.rendering.fluid.FluidRenderingImpl;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class FluidRenderer {
    private static final float MAX_FLUID_HEIGHT = 0.8888889f;
    public final FluidStateModelSet fluidModels;

    public FluidRenderer(FluidStateModelSet fluidStateModelSet) {
        this.fluidModels = fluidStateModelSet;
    }

    private void vertex(VertexConsumer vertexConsumer, float f, float f2, float f3, int n, float f4, float f5, int n2) {
        vertexConsumer.addVertex(f, f2, f3, n, f4, f5, OverlayTexture.NO_OVERLAY, n2, 0.0f, 1.0f, 0.0f);
    }

    public static boolean shouldRenderFace(FluidState fluidState, BlockState blockState, Direction direction, FluidState fluidState2) {
        return !FluidRenderer.isNeighborSameFluid(fluidState, fluidState2) && !FluidRenderer.isFaceOccludedBySelf(blockState, direction);
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos) {
        BlockState blockState = blockAndTintGetter.getBlockState(blockPos);
        return this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, blockState.getFluidState());
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (fluid.isSame(fluidState.getType())) {
            BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.above());
            if (fluid.isSame(blockState2.getFluidState().getType())) {
                return 1.0f;
            }
            return fluidState.getOwnHeight();
        }
        if (!blockState.isSolid()) {
            return 0.0f;
        }
        return -1.0f;
    }

    private int getLightCoords(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        return LightCoordsUtil.max(LightCoordsUtil.getLightCoords((BlockAndLightGetter)blockAndTintGetter, blockPos), LightCoordsUtil.getLightCoords((BlockAndLightGetter)blockAndTintGetter, blockPos.above()));
    }

    public void tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, Output output, BlockState blockState, FluidState fluidState) {
        int n;
        Object object;
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        float f7;
        float f8;
        float f9;
        float f10;
        float f11;
        float f12;
        float f13;
        float f14;
        b b2 = new b(true);
        Yf yf = new Yf(Ro.G((FluidState)fluidState));
        yf.R();
        if (yf.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        CallbackInfo callbackInfo = new CallbackInfo("tesselate", true);
        this.handler$zok000$fabric-rendering-fluids-v1$onHeadRender(blockAndTintGetter, blockPos, output, blockState, fluidState, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.DOWN));
        FluidState fluidState2 = blockState2.getFluidState();
        BlockState blockState3 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.UP));
        FluidState fluidState3 = blockState3.getFluidState();
        BlockState blockState4 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.NORTH));
        FluidState fluidState4 = blockState4.getFluidState();
        BlockState blockState5 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.SOUTH));
        FluidState fluidState5 = blockState5.getFluidState();
        BlockState blockState6 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.WEST));
        FluidState fluidState6 = blockState6.getFluidState();
        BlockState blockState7 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.EAST));
        FluidState fluidState7 = blockState7.getFluidState();
        boolean bl = !FluidRenderer.isNeighborSameFluid(fluidState, fluidState3);
        boolean bl2 = FluidRenderer.shouldRenderFace(fluidState, blockState, Direction.DOWN, fluidState2) && !FluidRenderer.isFaceOccludedByNeighbor(Direction.DOWN, 0.8888889f, blockState2);
        int n2 = FluidRenderer.shouldRenderFace(fluidState, blockState, Direction.NORTH, fluidState4);
        int n3 = FluidRenderer.shouldRenderFace(fluidState, blockState, Direction.SOUTH, fluidState5);
        int n5 = FluidRenderer.shouldRenderFace(fluidState, blockState, Direction.WEST, fluidState6);
        int n6 = FluidRenderer.shouldRenderFace(fluidState, blockState, Direction.EAST, fluidState7);
        if (!bl && !bl2 && n6 == 0 && n5 == 0 && n2 == 0 && n3 == 0) {
            return;
        }
        FluidModel fluidModel = this.fluidModels.get(fluidState);
        VertexConsumer vertexConsumer = output.getBuilder(fluidModel.layer());
        int n7 = fluidModel.tintSource() != null ? fluidModel.tintSource().colorInWorld(blockState, blockAndTintGetter, blockPos) : -1;
        CardinalLighting cardinalLighting = blockAndTintGetter.cardinalLighting();
        Fluid fluid = fluidState.getType();
        float f15 = this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, fluidState);
        if (f15 >= 1.0f) {
            f14 = 1.0f;
            f13 = 1.0f;
            f12 = 1.0f;
            f11 = 1.0f;
        } else {
            f10 = this.getHeight(blockAndTintGetter, fluid, blockPos.north(), blockState4, fluidState4);
            f9 = this.getHeight(blockAndTintGetter, fluid, blockPos.south(), blockState5, fluidState5);
            f8 = this.getHeight(blockAndTintGetter, fluid, blockPos.east(), blockState7, fluidState7);
            f7 = this.getHeight(blockAndTintGetter, fluid, blockPos.west(), blockState6, fluidState6);
            f14 = this.calculateAverageHeight(blockAndTintGetter, fluid, f15, f10, f8, blockPos.relative(Direction.NORTH).relative(Direction.EAST));
            f13 = this.calculateAverageHeight(blockAndTintGetter, fluid, f15, f10, f7, blockPos.relative(Direction.NORTH).relative(Direction.WEST));
            f12 = this.calculateAverageHeight(blockAndTintGetter, fluid, f15, f9, f8, blockPos.relative(Direction.SOUTH).relative(Direction.EAST));
            f11 = this.calculateAverageHeight(blockAndTintGetter, fluid, f15, f9, f7, blockPos.relative(Direction.SOUTH).relative(Direction.WEST));
        }
        f10 = blockPos.getX() & 0xF;
        f9 = blockPos.getY() & 0xF;
        f8 = blockPos.getZ() & 0xF;
        f7 = 0.001f;
        float f16 = f6 = bl2 ? 0.001f : 0.0f;
        if (bl && !FluidRenderer.isFaceOccludedByNeighbor(Direction.UP, Math.min(Math.min(f13, f11), Math.min(f12, f14)), blockState3)) {
            float f17;
            float f18;
            float f19;
            f13 -= 0.001f;
            f11 -= 0.001f;
            f12 -= 0.001f;
            f14 -= 0.001f;
            Vec3 vec3 = fluidState.getFlow((BlockGetter)blockAndTintGetter, blockPos);
            if (vec3.x == 0.0 && vec3.z == 0.0) {
                TextureAtlasSprite textureAtlasSprite = fluidModel.stillMaterial().sprite();
                f19 = textureAtlasSprite.getU0();
                f5 = textureAtlasSprite.getV0();
                f4 = f19;
                f18 = textureAtlasSprite.getV1();
                f3 = textureAtlasSprite.getU1();
                f17 = f18;
                f2 = f3;
                f = f5;
            } else {
                float f20 = (float)Mth.atan2((double)vec3.z, (double)vec3.x) - 1.5707964f;
                float f21 = Mth.sin((double)f20) * 0.25f;
                float f22 = Mth.cos((double)f20) * 0.25f;
                float f23 = 0.5f;
                object = fluidModel.flowingMaterial().sprite();
                f19 = object.getU(0.5f + (-f22 - f21));
                f5 = object.getV(0.5f + (-f22 + f21));
                f4 = object.getU(0.5f + (-f22 + f21));
                f18 = object.getV(0.5f + (f22 + f21));
                f3 = object.getU(0.5f + (f22 + f21));
                f17 = object.getV(0.5f + (f22 - f21));
                f2 = object.getU(0.5f + (f22 - f21));
                f = object.getV(0.5f + (-f22 - f21));
            }
            n = this.getLightCoords(blockAndTintGetter, blockPos);
            int n8 = ARGB.scaleRGB((int)n7, (float)cardinalLighting.up());
            this.addFace(vertexConsumer, f10 + 0.0f, f9 + f13, f8 + 0.0f, f19, f5, f10 + 0.0f, f9 + f11, f8 + 1.0f, f4, f18, f10 + 1.0f, f9 + f12, f8 + 1.0f, f3, f17, f10 + 1.0f, f9 + f14, f8 + 0.0f, f2, f, n8, n, fluidState.shouldRenderBackwardUpFace((BlockGetter)blockAndTintGetter, blockPos.above()));
        }
        if (bl2) {
            TextureAtlasSprite textureAtlasSprite = fluidModel.stillMaterial().sprite();
            f4 = textureAtlasSprite.getU0();
            f3 = textureAtlasSprite.getU1();
            f2 = textureAtlasSprite.getV0();
            f5 = textureAtlasSprite.getV1();
            int n9 = this.getLightCoords(blockAndTintGetter, blockPos.below());
            int n10 = ARGB.scaleRGB((int)n7, (float)cardinalLighting.down());
            this.addFace(vertexConsumer, f10, f9 + f6, f8, f4, f2, f10 + 1.0f, f9 + f6, f8, f3, f2, f10 + 1.0f, f9 + f6, f8 + 1.0f, f3, f5, f10, f9 + f6, f8 + 1.0f, f4, f5, n10, n9, false);
        }
        int n11 = this.getLightCoords(blockAndTintGetter, blockPos);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            float f24;
            float f25;
            float f26;
            BlockState blockState8 = switch (1.$SwitchMap$net$minecraft$core$Direction[direction.ordinal()]) {
                case 1 -> {
                    f2 = f13;
                    f5 = f14;
                    f26 = f10;
                    f = f10 + 1.0f;
                    f25 = f8 + 0.001f;
                    f24 = f8 + 0.001f;
                    n = n2;
                    yield blockState4;
                }
                case 2 -> {
                    f2 = f12;
                    f5 = f11;
                    f26 = f10 + 1.0f;
                    f = f10;
                    f25 = f8 + 1.0f - 0.001f;
                    f24 = f8 + 1.0f - 0.001f;
                    n = n3;
                    yield blockState5;
                }
                case 3 -> {
                    f2 = f11;
                    f5 = f13;
                    f26 = f10 + 0.001f;
                    f = f10 + 0.001f;
                    f25 = f8 + 1.0f;
                    f24 = f8;
                    n = n5;
                    yield blockState6;
                }
                case 4 -> {
                    f2 = f14;
                    f5 = f12;
                    f26 = f10 + 1.0f - 0.001f;
                    f = f10 + 1.0f - 0.001f;
                    f25 = f8;
                    f24 = f8 + 1.0f;
                    n = n6;
                    yield blockState7;
                }
                default -> throw new UnsupportedOperationException();
            };
            if (n == 0 || FluidRenderer.isFaceOccludedByNeighbor(direction, Math.max(f2, f5), blockState8)) continue;
            TextureAtlasSprite textureAtlasSprite = fluidModel.flowingMaterial().sprite();
            boolean bl3 = false;
            if (fluidModel.overlayMaterial() != null && (this.modifyExpressionValue$zok000$fabric-rendering-fluids-v1$modifyNonOverlayCheck((object = blockState8.getBlock()) instanceof HalfTransparentBlock, (Block)object) || object instanceof LeavesBlock)) {
                textureAtlasSprite = fluidModel.overlayMaterial().sprite();
                bl3 = true;
            }
            float f27 = textureAtlasSprite.getU(0.0f);
            float f28 = textureAtlasSprite.getU(0.5f);
            float f29 = textureAtlasSprite.getV((1.0f - f2) * 0.5f);
            float f30 = textureAtlasSprite.getV((1.0f - f5) * 0.5f);
            float f31 = textureAtlasSprite.getV(0.5f);
            float f32 = direction.getAxis() == Direction.Axis.Z ? cardinalLighting.north() : cardinalLighting.west();
            int n12 = ARGB.scaleRGB((int)n7, (float)(cardinalLighting.up() * f32));
            this.addFace(vertexConsumer, f26, f9 + f2, f25, f27, f29, f, f9 + f5, f24, f28, f30, f, f9 + f6, f24, f28, f31, f26, f9 + f6, f25, f27, f31, n12, n11, !bl3);
        }
    }

    private void addFace(VertexConsumer vertexConsumer, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16, float f17, float f18, float f19, float f20, int n, int n2, boolean bl) {
        this.vertex(vertexConsumer, f, f2, f3, n, f4, f5, n2);
        this.vertex(vertexConsumer, f6, f7, f8, n, f9, f10, n2);
        this.vertex(vertexConsumer, f11, f12, f13, n, f14, f15, n2);
        this.vertex(vertexConsumer, f16, f17, f18, n, f19, f20, n2);
        if (bl) {
            this.vertex(vertexConsumer, f, f2, f3, n, f4, f5, n2);
            this.vertex(vertexConsumer, f16, f17, f18, n, f19, f20, n2);
            this.vertex(vertexConsumer, f11, f12, f13, n, f14, f15, n2);
            this.vertex(vertexConsumer, f6, f7, f8, n, f9, f10, n2);
        }
    }

    
    public void handler$zok000$fabric-rendering-fluids-v1$onHeadRender(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, Output output, BlockState blockState, FluidState fluidState, CallbackInfo callbackInfo) {
        if (FluidRenderingImpl.IS_RENDERING_VANILLA_DEFAULT.isBound()) {
            return;
        }
        FluidRenderHandler fluidRenderHandler = FluidRenderingRegistry.get((Fluid)fluidState.getType());
        if (fluidRenderHandler != null) {
            fluidRenderHandler.renderFluid(this, blockPos, blockAndTintGetter, output, blockState, fluidState);
            callbackInfo.cancel();
        }
    }

    private static boolean isFaceOccludedByNeighbor(Direction direction, float f, BlockState blockState) {
        return FluidRenderer.isFaceOccludedByState(direction, f, blockState);
    }

    private void addWeightedHeight(float[] fArray, float f) {
        if (f >= 0.8f) {
            fArray[0] = fArray[0] + f * 10.0f;
            fArray[1] = fArray[1] + 10.0f;
        } else if (f >= 0.0f) {
            fArray[0] = fArray[0] + f;
            fArray[1] = fArray[1] + 1.0f;
        }
    }

    private static boolean isNeighborSameFluid(FluidState fluidState, FluidState fluidState2) {
        return fluidState2.getType().isSame(fluidState.getType());
    }

    private static boolean isFaceOccludedByState(Direction direction, float f, BlockState blockState) {
        VoxelShape voxelShape = blockState.getFaceOcclusionShape(direction.getOpposite());
        if (voxelShape == Shapes.empty()) {
            return false;
        }
        if (voxelShape == Shapes.block()) {
            boolean bl = f == 1.0f;
            return direction != Direction.UP || bl;
        }
        VoxelShape voxelShape2 = Shapes.box((double)0.0, (double)0.0, (double)0.0, (double)1.0, (double)f, (double)1.0);
        return Shapes.blockOccludes((VoxelShape)voxelShape2, (VoxelShape)voxelShape, (Direction)direction);
    }

    private float calculateAverageHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, float f, float f2, float f3, BlockPos blockPos) {
        if (f3 >= 1.0f || f2 >= 1.0f) {
            return 1.0f;
        }
        float[] fArray = new float[2];
        if (f3 > 0.0f || f2 > 0.0f) {
            float f4 = this.getHeight(blockAndTintGetter, fluid, blockPos);
            if (f4 >= 1.0f) {
                return 1.0f;
            }
            this.addWeightedHeight(fArray, f4);
        }
        this.addWeightedHeight(fArray, f);
        this.addWeightedHeight(fArray, f3);
        this.addWeightedHeight(fArray, f2);
        return fArray[0] / fArray[1];
    }

    private static boolean isFaceOccludedBySelf(BlockState blockState, Direction direction) {
        return FluidRenderer.isFaceOccludedByState(direction.getOpposite(), 1.0f, blockState);
    }

    
    private boolean modifyExpressionValue$zok000$fabric-rendering-fluids-v1$modifyNonOverlayCheck(boolean bl, Block block) {
        return FluidRenderingRegistry.isBlockTransparent((Block)block);
    }
}
