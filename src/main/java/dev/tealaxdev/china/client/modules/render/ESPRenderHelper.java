package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.managers.BlockColorRegistry;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.settings.options.ESPModeChoice;
import dev.tealaxdev.china.client.utils.math.MathUtils;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
//#if MC_26_2
//#else
import net.minecraft.world.level.block.entity.BedBlockEntity;
//#endif
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.MapColor.Brightness;
import net.minecraft.world.phys.Vec3;
public class ESPRenderHelper implements ClientAccess {
   private static final long OWNER_NAME_RETRY_INTERVAL_MILLIS = 30000L;
   private final ESPModule module;
   // Read on the render thread, written by the HTTP lookup worker. A plain
   // HashMap races here (torn table / stale entries); compound check-then-act
   // below is synchronized on the same map instance.
   protected final Map<UUID, String> ownerNames = Collections.synchronizedMap(new HashMap<>());
   // Last dispatch time per UUID. A null entry in ownerNames marks "lookup in
   // flight"; without a timestamp a failed lookup would be cached forever and
   // the owner label would never appear again. Guarded by ownerNames' monitor.
   private final Map<UUID, Long> ownerNameLookupTimes = new HashMap<>();

   public boolean hasStorageTargets() {
      return this.module.chestsSetting.getValue()
         || this.module.barrelsSetting.getValue()
          || this.module.enderChestsSetting.getValue()
         || this.module.shulkersSetting.getValue()
         || this.module.bedsSetting.getValue()
         || this.module.signsSetting.getValue()
         || this.module.dispensersSetting.getValue()
         || this.module.hoppersSetting.getValue()
         || this.module.furnacesSetting.getValue()
          || this.module.potsSetting.getValue();
   }

   public ESPRenderHelper(ESPModule module) {
      this.module = module;
   }

   protected String getOwnerName(Entity entity) {
      UUID ownerUuid = null;
      if (entity instanceof ThrownEnderpearl pearl) {
         if (pearl.getOwner() != null) {
            return pearl.getOwner().getName().getString();
         }
      }
      if (entity instanceof TamableAnimal tamedAnimal) {
         if (tamedAnimal.getOwnerReference() != null) {
            ownerUuid = tamedAnimal.getOwnerReference().getUUID();
         }
      }
      if (ownerUuid != null) {
         ClientLevel ownerLevel = ClientAccess.mc().level;
         Player ownerPlayer = ownerLevel != null ? ownerLevel.getPlayerByUUID(ownerUuid) : null;
         if (ownerPlayer != null) {
            String ownerName = ownerPlayer.getGameProfile().name();
            synchronized (this.ownerNames) {
               this.ownerNames.putIfAbsent(ownerUuid, ownerName);
            }
            return ownerName;
         }
         synchronized (this.ownerNames) {
            if (this.ownerNames.containsKey(ownerUuid)) {
               String cachedOwnerName = this.ownerNames.get(ownerUuid);
               if (cachedOwnerName != null) {
                  return cachedOwnerName;
               }
               Long lastLookup = this.ownerNameLookupTimes.get(ownerUuid);
               if (lastLookup != null && System.currentTimeMillis() - lastLookup < OWNER_NAME_RETRY_INTERVAL_MILLIS) {
                  return null;
               }
            }
            // null is the "lookup requested" marker, same as the reference.
            this.ownerNames.put(ownerUuid, null);
            this.ownerNameLookupTimes.put(ownerUuid, System.currentTimeMillis());
         }
         UUID requestedUuid = ownerUuid;
         ClientAccess.executorService.submit(() -> this.fetchOwnerName(requestedUuid));
      }
      return null;
   }

   protected void drawLabel(
      WorldRenderEvent event, String text, Vec3 position, float scale, Color textColor, Color backgroundColor
   ) {
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer.getMainCamera().position();
      double distanceScale = MathUtils.getDistanceScale(cameraPosition, position, scale);
      if (backgroundColor != null) {
         RenderUtils.INSTANCE.drawWorldRect(
            event.getPoseStack(),
            position,
            0.0F,
            0.0F,
            FontRenderer.INSTANCE
               .getWidth(text),
            FontRenderer.INSTANCE
               .getHeight(),
            distanceScale,
            backgroundColor
         );
      }
      RenderUtils.INSTANCE.drawWorldText(
         event.getPoseStack(), text, position, 0.0F, 0.0F, distanceScale, textColor, true
      );
   }

   private void fetchOwnerName(UUID ownerUuid) {
      try (HttpClient httpClient = HttpClient.newHttpClient()) {
         HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
         requestBuilder = requestBuilder.uri(new URI(
            "https://sessionserver.mojang.com/session/minecraft/profile/" + ownerUuid.toString().replace("-", "")
         ));
         HttpRequest request = requestBuilder.timeout(Duration.of(3L, ChronoUnit.SECONDS)).GET().build();
         JsonObject profileJson = JsonParser.parseString(
            httpClient.sendAsync(request, BodyHandlers.ofString()).orTimeout(15L, TimeUnit.SECONDS).join().body()
         ).getAsJsonObject();
         if (profileJson.has("name")) {
            synchronized (this.ownerNames) {
               this.ownerNames.put(ownerUuid, profileJson.get("name").getAsString());
               this.ownerNameLookupTimes.remove(ownerUuid);
            }
         }
      } catch (Exception ignoredLookupFailure) {
         // The null marker stays: getOwnerName retries once the interval lapses.
      }
   }

   protected boolean shouldRenderBlockEntity(BlockEntity blockEntity) {
      if (blockEntity == null) {
         return false;
      }
      return blockEntity instanceof ChestBlockEntity && this.module.chestsSetting.getValue()
         || blockEntity instanceof BarrelBlockEntity && this.module.barrelsSetting.getValue()
         //#if MC_26_2
         || blockEntity.getBlockState().getBlock() instanceof net.minecraft.world.level.block.BedBlock && this.module.bedsSetting.getValue()
         //#else
         || blockEntity instanceof BedBlockEntity && this.module.bedsSetting.getValue()
         //#endif
         || blockEntity instanceof EnderChestBlockEntity && this.module.enderChestsSetting.getValue()
         || blockEntity instanceof ShulkerBoxBlockEntity && this.module.shulkersSetting.getValue()
         || blockEntity instanceof AbstractFurnaceBlockEntity && this.module.furnacesSetting.getValue()
         || blockEntity instanceof DispenserBlockEntity && this.module.dispensersSetting.getValue()
         || blockEntity instanceof HopperBlockEntity && this.module.hoppersSetting.getValue()
         || blockEntity instanceof SignBlockEntity && this.module.signsSetting.getValue()
         || blockEntity instanceof DecoratedPotBlockEntity && this.module.potsSetting.getValue();
   }

   protected Color getBaseEntityColor(Entity entity) {
      if (entity instanceof Player) {
         if (this.module.socialSetting.getValue()) {
            if (ClientContext.socialRegistry.isFriendEntity(entity)) {
               return ClientContext.socialRegistry.getFriendColor();
            }
            if (ClientContext.socialRegistry.isEnemyEntity(entity)) {
               return ClientContext.socialRegistry.getEnemyColor();
            }
         }
         return this.module.playerColorSetting.getValue();
      }
      if (entity instanceof ThrownExperienceBottle) return this.module.experienceColorSetting.getValue();
      if (entity instanceof ItemEntity) return this.module.itemColorSetting.getValue();
      if (EntityUtils.isHostile(entity)) return this.module.hostileColorSetting.getValue();
      if (EntityUtils.isPassive(entity)) return this.module.animalColorSetting.getValue();
      return Color.white;
   }

   protected Color getEntityColor(Entity entity, boolean fill) {
      if (entity instanceof ThrownEnderpearl) {
         return (fill ? this.module.pearlFillSetting : this.module.pearlOutlineSetting).getValue();
      }
      int color = ARGB.color((fill ? this.module.entityFillSetting : this.module.entityOutlineSetting).getValue(), this.getBaseEntityColor(entity).getRGB());
      float age = Mth.clamp((entity.tickCount + RenderUtils.getPartialTick()) / 12.0F, 0.0F, 1.0F);
      float opacity = age * age * (3.0F - 2.0F * age);
      int alpha = entity instanceof ThrownExperienceBottle ? ARGB.alpha(color) : (int)(opacity * ARGB.alpha(color));
      return new Color(ARGB.color(alpha, color), true);
   }

   protected boolean shouldRenderEntity(Entity entity) {
      if (entity == null || entity.getBoundingBox() == null) {
         return false;
      }
      if (!RotationManager.isVisible(entity.getBoundingBox().inflate(0.1))) {
         return false;
      }
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer.getMainCamera().position();
      if (entity instanceof ItemEntity) {
         double itemDistance = entity.position().distanceTo(cameraPosition);
         Integer configuredRange = this.module.rangeSetting.getValue();
         if (itemDistance > configuredRange.intValue()) {
            return false;
         }
      }
      if (entity instanceof Player && this.module.playersSetting.getValue()
         && entity != ClientAccess.mc().player) {
         return true;
      }
      if (entity instanceof ItemEntity && this.module.itemDrawSetting.getValue()
         && this.module.modeSetting.getValue() != ESPModeChoice.TEXT) {
         return true;
      }
      if (entity instanceof ThrownExperienceBottle && this.module.experienceSetting.getValue()) {
         return true;
      }
      if (EntityUtils.isPassive(entity) && this.module.animalsSetting.getValue()) {
         return true;
      }
      if (EntityUtils.isHostile(entity) && this.module.hostilesSetting.getValue()) {
         return true;
      }
      return entity instanceof ThrownEnderpearl && this.module.entityModeSetting.getValue() == ESPModule.EntityMode.BOX
         && this.module.pearlsSetting.getValue();
   }

   protected Color getBlockEntityColor(BlockEntity blockEntity) {
      ClientLevel levelSnapshot = ClientAccess.mc().level;
      BlockPos blockPosition = blockEntity.getBlockPos();
      BlockState blockState = levelSnapshot.getBlockState(blockPosition);
      BlockColorRegistry blockColorManager = ClientContext.blockColorRegistry;
      Color customBlockColor = blockColorManager.getColor(blockState.getBlock());
      if (customBlockColor != null) {
         return customBlockColor;
      }
      ClientLevel mapLevel = ClientAccess.mc().level;
      BlockPos mapPosition = blockEntity.getBlockPos();
      MapColor stateMapColor = blockState.getMapColor(mapLevel, mapPosition);
      int mapArgb = stateMapColor.calculateARGBColor(Brightness.HIGH);
      if (blockEntity instanceof ShulkerBoxBlockEntity) {
         return new Color(163, 64, 163);
      }
      if (blockEntity instanceof EnderChestBlockEntity) {
         return new Color(64, 0, 64);
      }
      //#if MC_26_2
      if (blockEntity.getBlockState().getBlock() instanceof net.minecraft.world.level.block.BedBlock bed) {
         MapColor dyeMapColor = bed.getColor().getMapColor();
         mapArgb = dyeMapColor.calculateARGBColor(Brightness.HIGH);
      }
      //#else
      if (blockEntity instanceof BedBlockEntity bed) {
         MapColor dyeMapColor = bed.getColor().getMapColor();
         mapArgb = dyeMapColor.calculateARGBColor(Brightness.HIGH);
      }
      //#endif
      return new Color(mapArgb, false).brighter();
   }


}
