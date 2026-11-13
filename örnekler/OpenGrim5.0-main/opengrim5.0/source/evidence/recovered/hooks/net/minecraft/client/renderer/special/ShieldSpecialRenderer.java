 
















package net.minecraft.client.renderer.special;

import a.RW;
import a.U0;
import a._P;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import java.util.Objects;
import java.util.function.Consumer;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class ShieldSpecialRenderer
implements SpecialModelRenderer<DataComponentMap> {
    public static final Transformation DEFAULT_TRANSFORMATION = new Transformation(null, null, (Vector3fc)new Vector3f(1.0f, -1.0f, -1.0f), null);
    private final SpriteGetter sprites;
    private final ShieldModel model;

    public ShieldSpecialRenderer(SpriteGetter spriteGetter, ShieldModel shieldModel) {
        this.sprites = spriteGetter;
        this.model = shieldModel;
    }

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
        b b2 = new b(false);
        U0 u0 = (U0)_P.H(U0.class);
        if (u0 != null && u0.L()) {
            RW.l((ShieldModel)this.model, (PoseStack)poseStack, (SubmitNodeCollector)submitNodeCollector, (int)n, (int)n2, (U0)u0);
        }
        if (b2.a()) {
            return;
        }
    }

    public void getExtents(Consumer<Vector3fc> consumer) {
        PoseStack poseStack = new PoseStack();
        this.model.root().getExtentsForGui(poseStack, consumer);
    }

    public DataComponentMap extractArgument(ItemStack itemStack) {
        return itemStack.immutableComponents();
    }
}
