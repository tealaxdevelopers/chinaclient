 

















package grim.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

@Mixin(target = "net.minecraft.client.renderer.entity.layers.WingsLayer")
public abstract class WingsLayerMixin<S extends HumanoidRenderState, M extends EntityModel<S>>
extends RenderLayer<S, M> {
    
    
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, S s, float f, float f2) {
        ItemStack itemStack = ((HumanoidRenderState)s).chestEquipment;
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) {
            return;
        }
        Identifier identifier = WingsLayer.getPlayerElytraTexture(s);
        ElytraModel elytraModel = ((HumanoidRenderState)s).isBaby ? this.elytraBabyModel : this.elytraModel;
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.0f, 0.125f);
        int n2 = 0;
        int n3 = ((HumanoidRenderState)s).outlineColor;
        Identifier identifier2 = identifier;
        int n4 = n;
        SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
        PoseStack poseStack2 = poseStack;
        ItemStack itemStack2 = itemStack;
        S s2 = s;
        ElytraModel elytraModel2 = elytraModel;
        ResourceKey resourceKey = (ResourceKey)equippable.assetId().get();
        EquipmentClientInfo.LayerType layerType = EquipmentClientInfo.LayerType.WINGS;
        EquipmentLayerRenderer equipmentLayerRenderer = this.equipmentRenderer;
        HookBridge.W(equipmentLayerRenderer, layerType, (ResourceKey<EquipmentAsset>)resourceKey, (Model<? super HumanoidRenderState>)elytraModel2, s2, itemStack2, poseStack2, submitNodeCollector2, n4, identifier2, n3, n2);
        poseStack.popPose();
    }

}
