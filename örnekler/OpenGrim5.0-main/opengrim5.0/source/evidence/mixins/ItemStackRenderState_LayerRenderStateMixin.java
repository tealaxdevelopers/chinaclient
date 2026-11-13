 

















package grim.mixins;

import a.Dr;
import a.RW;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import java.util.List;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState")
public abstract class ItemStackRenderState_LayerRenderStateMixin {
    
    
    
    private void redirectSubmitItemProxy(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, ItemDisplayContext itemDisplayContext, int n, int n2, int n3, int[] nArray, List list, ItemStackRenderState.FoilType foilType) {
        if (this.mutableMesh != null && this.mutableMesh.size() > 0) {
            submitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, n3, nArray, list, (MeshView)this.mutableMesh, foilType);
        } else {
            submitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, n3, nArray, list, foilType);
        }
    }

    
    
    private void onReturnClear(CallbackInfo callbackInfo) {
        if (this.mutableMesh != null) {
            this.mutableMesh.clear();
        }
    }

    
    
    private void onClearExtraRenderData(CallbackInfo callbackInfo) {
        ((FabricRenderState)this).clearExtraData();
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
        this.onReturnClear(null);
        this.onClearExtraRenderData(null);
    }

    
    private void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, int n2, int n3) {
        poseStack.pushPose();
        this.applyTransform(poseStack.last());
        if (this.specialRenderer != null) {
            PoseStack poseStack2 = poseStack;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            boolean bl = this.foilType != ItemStackRenderState.FoilType.NONE;
            CancellableEvent event = new CancellableEvent(false);
            if (this.specialRenderer instanceof ShieldSpecialRenderer) {
                ItemDisplayContext itemDisplayContext = this.this$0.displayContext;
                RW.o((ItemDisplayContext)itemDisplayContext);
                Dr.u((Object)this, (boolean)true);
            }
            this.specialRenderer.submit(this.argumentForSpecialRendering, poseStack2, submitNodeCollector2, n, n2, bl, n3);
            CancellableEvent event2 = new CancellableEvent(false);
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
            this.redirectSubmitItemProxy(submitNodeCollector3, poseStack3, itemDisplayContext, n6, n5, n4, nArray2, list, foilType);
        }
        poseStack.popPose();
    }

}
