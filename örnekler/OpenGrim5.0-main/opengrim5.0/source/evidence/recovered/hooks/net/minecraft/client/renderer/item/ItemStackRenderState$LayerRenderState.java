 

















package net.minecraft.client.renderer.item;

import a.Dr;
import a.RW;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.FabricLayerRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.impl.client.renderer.LayerRenderStateExtension;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class ItemStackRenderState$LayerRenderState
implements FabricLayerRenderState,
FabricRenderState,
LayerRenderStateExtension {
    private static final Vector3fc[] NO_EXTENTS = new Vector3fc[0];
    public static final Supplier<Vector3fc[]> NO_EXTENTS_SUPPLIER = () -> NO_EXTENTS;
    public static final int[] EMPTY_TINTS = new int[0];
    private final List<BakedQuad> quads;
    private boolean usesBlockLight;
    private Material.Baked particleMaterial;
    private ItemTransform itemTransform;
    private final Matrix4f localTransform;
    private ItemStackRenderState.FoilType foilType;
    private IntList tintLayers;
    private SpecialModelRenderer<Object> specialRenderer;
    private Object argumentForSpecialRendering;
    private Supplier<Vector3fc[]> extents;
    final  ItemStackRenderState this$0;
    private MutableMesh mutableMesh;
    private Map renderStateData;

    public ItemStackRenderState$LayerRenderState(ItemStackRenderState itemStackRenderState) {
        ItemStackRenderState itemStackRenderState2 = itemStackRenderState;
        Objects.requireNonNull(itemStackRenderState2);
        this.this$0 = itemStackRenderState2;
        this.quads = new ArrayList<BakedQuad>();
        this.itemTransform = ItemTransform.NO_TRANSFORM;
        this.localTransform = new Matrix4f();
        this.foilType = ItemStackRenderState.FoilType.NONE;
        this.extents = NO_EXTENTS_SUPPLIER;
    }

    public void clear() {
        this.quads.clear();
        this.foilType = ItemStackRenderState.FoilType.NONE;
        this.specialRenderer = null;
        this.argumentForSpecialRendering = null;
        if (this.tintLayers != null) {
            this.tintLayers.clear();
        }
        this.usesBlockLight = false;
        this.particleMaterial = null;
        this.itemTransform = ItemTransform.NO_TRANSFORM;
        this.localTransform.identity();
        this.extents = NO_EXTENTS_SUPPLIER;
        this.handler$zof001$fabric-renderer-api-v1$onReturnClear(null);
        this.handler$ban002$fabric-rendering-v1$clearExtraRenderData(null);
    }

    public Object getData(RenderStateDataKey renderStateDataKey) {
        return this.renderStateData == null ? null : this.renderStateData.get(renderStateDataKey);
    }

    private void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, int n2, int n3) {
        poseStack.pushPose();
        this.applyTransform(poseStack.last());
        if (this.specialRenderer != null) {
            PoseStack poseStack2 = poseStack;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            boolean bl = this.foilType != ItemStackRenderState.FoilType.NONE;
            b b2 = new b(false);
            if (this.specialRenderer instanceof ShieldSpecialRenderer) {
                ItemDisplayContext itemDisplayContext = this.this$0.displayContext;
                RW.o((ItemDisplayContext)itemDisplayContext);
                Dr.u((Object)this, (boolean)true);
            }
            this.specialRenderer.submit(this.argumentForSpecialRendering, poseStack2, submitNodeCollector2, n, n2, bl, n3);
            b b3 = new b(false);
            if (Dr.Y((Object)this)) {
                Dr.u((Object)this, (boolean)false);
                RW.k();
            }
        } else {
            int[] nArray = this.tintLayers != null ? this.tintLayers.toArray(EMPTY_TINTS) : EMPTY_TINTS;
            ItemStackRenderState.FoilType foilType = this.foilType;
            List<BakedQuad> list = this.quads;
            int[] nArray2 = nArray;
            int n4 = n3;
            int n5 = n2;
            int n6 = n;
            ItemDisplayContext itemDisplayContext = this.this$0.displayContext;
            PoseStack poseStack3 = poseStack;
            SubmitNodeCollector submitNodeCollector3 = submitNodeCollector;
            this.redirect$zof000$fabric-renderer-api-v1$submitItemProxy(submitNodeCollector3, poseStack3, itemDisplayContext, n6, n5, n4, nArray2, list, foilType);
        }
        poseStack.popPose();
    }

    public QuadEmitter emitter() {
        if (this.mutableMesh == null) {
            this.mutableMesh = Renderer.get().mutableMesh();
        }
        return this.mutableMesh.emitter();
    }

    public void setData(RenderStateDataKey renderStateDataKey, Object object) {
        if (this.renderStateData == null) {
            this.renderStateData = new Reference2ObjectOpenHashMap();
        }
        this.renderStateData.put(renderStateDataKey, object);
    }

    public IntList tintLayers() {
        if (this.tintLayers == null) {
            this.tintLayers = new IntArrayList();
        }
        return this.tintLayers;
    }

    public void setExtents(Supplier<Vector3fc[]> supplier) {
        this.extents = supplier;
    }

    public void setItemTransform(ItemTransform itemTransform) {
        this.itemTransform = itemTransform;
    }

    public void setFoilType(ItemStackRenderState.FoilType foilType) {
        this.foilType = foilType;
    }

    public void setLocalTransform(Matrix4fc matrix4fc) {
        this.localTransform.set(matrix4fc);
    }

    public List<BakedQuad> prepareQuadList() {
        return this.quads;
    }

    public <T> void setupSpecialModel(SpecialModelRenderer<T> specialModelRenderer, T t) {
        this.specialRenderer = ItemStackRenderState$LayerRenderState.eraseSpecialRenderer(specialModelRenderer);
        this.argumentForSpecialRendering = t;
    }

    public Object getDataOrDefault(RenderStateDataKey renderStateDataKey, Object object) {
        return this.renderStateData == null ? object : this.renderStateData.getOrDefault(renderStateDataKey, object);
    }

    public void clearExtraData() {
        if (this.renderStateData != null) {
            this.renderStateData.clear();
        }
    }

    private void applyTransform(PoseStack.Pose pose) {
        this.itemTransform.apply(this.this$0.displayContext.leftHand(), pose);
        pose.mulPose((Matrix4fc)this.localTransform);
    }

    public MutableMesh fabric_getMutableMesh() {
        return this.mutableMesh;
    }

    public void setUsesBlockLight(boolean bl) {
        this.usesBlockLight = bl;
    }

    private static SpecialModelRenderer<Object> eraseSpecialRenderer(SpecialModelRenderer<?> specialModelRenderer) {
        return specialModelRenderer;
    }

    public void setParticleMaterial(Material.Baked baked) {
        this.particleMaterial = baked;
    }

    
    private void redirect$zof000$fabric-renderer-api-v1$submitItemProxy(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, ItemDisplayContext itemDisplayContext, int n, int n2, int n3, int[] nArray, List list, ItemStackRenderState.FoilType foilType) {
        if (this.mutableMesh != null && this.mutableMesh.size() > 0) {
            submitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, n3, nArray, list, (MeshView)this.mutableMesh, foilType);
        } else {
            submitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, n3, nArray, list, foilType);
        }
    }

    
    private void handler$zof001$fabric-renderer-api-v1$onReturnClear(CallbackInfo callbackInfo) {
        if (this.mutableMesh != null) {
            this.mutableMesh.clear();
        }
    }

    
    private void handler$ban002$fabric-rendering-v1$clearExtraRenderData(CallbackInfo callbackInfo) {
        ((FabricRenderState)this).clearExtraData();
    }
}
