 

















package grim.mixins;

import a.RW;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import grim.modules.visuals.ShieldStatus;
import java.util.Objects;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

@Mixin(target = "net.minecraft.client.renderer.special.ShieldSpecialRenderer")
public abstract class ShieldSpecialRendererMixin {
    
    
    public void submit(DataComponentMap dataComponentMap, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, int n2, boolean bl, int n3) {
        BannerPatternLayers bannerPatternLayers = dataComponentMap != null ? (BannerPatternLayers)dataComponentMap.getOrDefault(DataComponents.BANNER_PATTERNS, (Object)BannerPatternLayers.EMPTY) : BannerPatternLayers.EMPTY;
        DyeColor dyeColor = dataComponentMap != null ? (DyeColor)dataComponentMap.get(DataComponents.BASE_COLOR) : null;
        boolean bl2 = !bannerPatternLayers.layers().isEmpty() || dyeColor != null;
        SpriteId spriteId = bl2 ? Sheets.SHIELD_BASE : Sheets.SHIELD_BASE_NO_PATTERN;
        submitNodeCollector.submitModel((Model)this.model, (Object)Unit.INSTANCE, poseStack, n, n2, -1, spriteId, this.sprites, n3, null);
        if (bl2) {
            BannerRenderer.submitPatterns((SpriteGetter)this.sprites, (PoseStack)poseStack, (SubmitNodeCollector)submitNodeCollector, (int)n, (int)n2, (Model)this.model, (Object)Unit.INSTANCE, (boolean)false, (DyeColor)Objects.requireNonNullElse(dyeColor, DyeColor.WHITE), (BannerPatternLayers)bannerPatternLayers, null);
        }
        if (bl) {
            submitNodeCollector.order(bannerPatternLayers.layers().size() + 1).submitModel((Model)this.model, (Object)Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), n, n2, -1, this.sprites.get(spriteId), 0, null);
        }
        CancellableEvent event = new CancellableEvent(false);
        ShieldStatus u0 = (ShieldStatus)GrimBridge.H(ShieldStatus.class);
        if (u0 != null && u0.L()) {
            RW.l((ShieldModel)this.model, (PoseStack)poseStack, (SubmitNodeCollector)submitNodeCollector, (int)n, (int)n2, (ShieldStatus)u0);
        }
        if (event.isCancelled()) {
            return;
        }
    }

}
