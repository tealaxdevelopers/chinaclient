 
















package net.minecraft.client.renderer.blockentity;

import a.CJo;
import a.FJ;
import a.UZ;
import a.V3;
import a.YB;
import a._P;
import b.b;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
import net.fabricmc.fabric.impl.resource.FabricResourceReloader;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DryFoliageColorReloadListener;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.client.resources.WaypointStyleManager;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BlockEntityRenderDispatcher
implements ResourceManagerReloadListener,
FabricResourceReloader {
    private Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> renderers = ImmutableMap.of();
    private final Font font;
    private final Supplier<EntityModelSet> entityModelSet;
    private Vec3 cameraPos;
    private final BlockModelResolver blockModelResolver;
    private final ItemModelResolver itemModelResolver;
    private final EntityRenderDispatcher entityRenderer;
    private final SpriteGetter sprites;
    private final PlayerSkinRenderCache playerSkinRenderCache;
    private Identifier fabric$id;

    public BlockEntityRenderDispatcher(Font font, Supplier<EntityModelSet> supplier, BlockModelResolver blockModelResolver, ItemModelResolver itemModelResolver, EntityRenderDispatcher entityRenderDispatcher, SpriteGetter spriteGetter, PlayerSkinRenderCache playerSkinRenderCache) {
        this.blockModelResolver = blockModelResolver;
        this.itemModelResolver = itemModelResolver;
        this.entityRenderer = entityRenderDispatcher;
        this.font = font;
        this.entityModelSet = supplier;
        this.sprites = spriteGetter;
        this.playerSkinRenderCache = playerSkinRenderCache;
    }

    public void prepare(Vec3 vec3) {
        this.cameraPos = vec3;
    }

    public <S extends BlockEntityRenderState> void submit(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        b b2 = new b(true);
        YB yB = new YB(FJ.I((BlockState)V3.p.level.getBlockState(s.blockPos)));
        yB.R();
        if (yB.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        BlockEntityRenderer<S, S> blockEntityRenderer = this.getRenderer((BlockEntity)s);
        if (blockEntityRenderer == null) {
            return;
        }
        try {
            float f;
            Object local14_8 = null;
            CameraRenderState cameraRenderState2 = cameraRenderState;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            PoseStack poseStack2 = poseStack;
            S s2 = s;
            BlockEntityRenderer<S, S> blockEntityRenderer2 = blockEntityRenderer;
            UZ uZ = (UZ)_P.H(UZ.class);
            if (uZ != null && uZ.L() && (f = uZ.V(FJ.I((BlockState)V3.p.level.getBlockState(s2.blockPos)))) < 1.0f) {
                submitNodeCollector2 = new CJo(submitNodeCollector2, f);
            }
            Object[] objectArray = new Object[]{blockEntityRenderer2, s2, poseStack2, submitNodeCollector2, cameraRenderState2};
            ((BlockEntityRenderer)objectArray[0]).submit((BlockEntityRenderState)objectArray[1], (PoseStack)objectArray[2], (SubmitNodeCollector)objectArray[3], (CameraRenderState)objectArray[4]);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Rendering Block Entity");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block Entity Details");
            s.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    public void onResourceManagerReload(ResourceManager resourceManager) {
        BlockEntityRendererProvider.Context context = new BlockEntityRendererProvider.Context(this, this.blockModelResolver, this.itemModelResolver, this.entityRenderer, this.entityModelSet.get(), this.font, this.sprites, this.playerSkinRenderCache);
        this.renderers = BlockEntityRenderers.createEntityRenderers((BlockEntityRendererProvider.Context)context);
    }

    public <E extends BlockEntity, S extends BlockEntityRenderState> S tryExtractRenderState(E e, float f, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, boolean bl) {
        BlockEntityRenderer<E, S> blockEntityRenderer = this.getRenderer(e);
        if (blockEntityRenderer == null) {
            return null;
        }
        if (!e.hasLevel() || !e.getType().isValid(e.getBlockState())) {
            return null;
        }
        if (bl != blockEntityRenderer.shouldRenderOffScreen()) {
            return null;
        }
        if (!blockEntityRenderer.shouldRender(e, this.cameraPos)) {
            return null;
        }
        Vec3 vec3 = this.cameraPos;
        S s = blockEntityRenderer.createRenderState();
        blockEntityRenderer.extractRenderState(e, s, f, vec3, crumblingOverlay);
        return s;
    }

    public <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> getRenderer(S s) {
        return this.renderers.get(s.blockEntityType);
    }

    public <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> getRenderer(E e) {
        return this.renderers.get(e.getType());
    }

    public Identifier fabric$getId() {
        if (this.fabric$id == null) {
            BlockEntityRenderDispatcher blockEntityRenderDispatcher = this;
            this.fabric$id = blockEntityRenderDispatcher instanceof AtlasManager ? ResourceReloaderKeys.Client.ATLAS : (blockEntityRenderDispatcher instanceof ModelManager ? ResourceReloaderKeys.Client.MODELS : (blockEntityRenderDispatcher instanceof BlockEntityRenderDispatcher ? ResourceReloaderKeys.Client.BLOCK_ENTITY_RENDER_DISPATCHER : (blockEntityRenderDispatcher instanceof CloudRenderer ? ResourceReloaderKeys.Client.CLOUD_RENDERER : (blockEntityRenderDispatcher instanceof DryFoliageColorReloadListener ? ResourceReloaderKeys.Client.DRY_FOLIAGE_COLOR : (blockEntityRenderDispatcher instanceof EquipmentAssetManager ? ResourceReloaderKeys.Client.EQUIPMENT_ASSETS : (blockEntityRenderDispatcher instanceof EntityRenderDispatcher ? ResourceReloaderKeys.Client.ENTITY_RENDER_DISPATCHER : (blockEntityRenderDispatcher instanceof FontManager ? ResourceReloaderKeys.Client.FONTS : (blockEntityRenderDispatcher instanceof FoliageColorReloadListener ? ResourceReloaderKeys.Client.FOLIAGE_COLOR : (blockEntityRenderDispatcher instanceof GrassColorReloadListener ? ResourceReloaderKeys.Client.GRASS_COLOR : (blockEntityRenderDispatcher instanceof LanguageManager ? ResourceReloaderKeys.Client.LANGUAGES : (blockEntityRenderDispatcher instanceof ParticleResources ? ResourceReloaderKeys.Client.PARTICLES : (blockEntityRenderDispatcher instanceof ShaderManager ? ResourceReloaderKeys.Client.SHADERS : (blockEntityRenderDispatcher instanceof SplashManager ? ResourceReloaderKeys.Client.SPLASH_TEXTS : (blockEntityRenderDispatcher instanceof SoundManager ? ResourceReloaderKeys.Client.SOUNDS : (blockEntityRenderDispatcher instanceof TextureManager ? ResourceReloaderKeys.Client.TEXTURES : (blockEntityRenderDispatcher instanceof WaypointStyleManager ? ResourceReloaderKeys.Client.WAYPOINT_STYLE : Identifier.withDefaultNamespace((String)("private/" + blockEntityRenderDispatcher.getClass().getSimpleName().toLowerCase(Locale.ROOT)))))))))))))))))));
        }
        return this.fabric$id;
    }
}