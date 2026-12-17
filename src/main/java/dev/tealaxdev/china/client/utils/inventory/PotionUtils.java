package dev.tealaxdev.china.client.utils.inventory;

import dev.tealaxdev.china.mixin.LivingEntityAccessor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

public final class PotionUtils {
   // Several effects share one particle color (e.g. Instant Health and
   // Saturation), so a color can map to more than one candidate effect. A
   // single-value map silently dropped every candidate but the last registered.
   private static final Map<Integer, Set<Holder<MobEffect>>> EFFECTS_BY_COLOR;
   public static final Potion MISSING_POTION;

   private PotionUtils() {
   }

   public static Potion getPotion(ItemStack stack) {
      DataComponentType<PotionContents> potionComponent = DataComponents.POTION_CONTENTS;
      PotionContents contents = stack.get(potionComponent);
      if (contents == null) {
         return MISSING_POTION;
      }

      Holder potionHolder = (Holder)contents.potion().orElse(null);
      return potionHolder == null ? MISSING_POTION : (Potion)potionHolder.value();
   }

   /**
    * Resolves the potion effects an entity may have from the swirl particles it
    * emits. Particle colors are the only effect information synced for other
    * players, so a color shared by several effects yields all of them as
    * candidates instead of an arbitrary one.
    *
    * @param entity living entity to inspect
    * @return every effect whose color matches a swirl particle, possibly empty
    */
   public static Set<Holder<MobEffect>> getEffectsByParticleColor(LivingEntity entity) {
      EntityDataAccessor swirlAccessor = LivingEntityAccessor.cnclient$potion_swirls();
      Set<Holder<MobEffect>> effects = new HashSet<>();
      Iterator particles = ((List)entity.getEntityData().get(swirlAccessor)).iterator();

      while (particles.hasNext()) {
         if (((ParticleOptions)particles.next()) instanceof ColorParticleOption colorParticle) {
            float alpha = 1.0F;
            float red = colorParticle.getRed();
            float green = colorParticle.getGreen();
            float blue = colorParticle.getBlue();
            int color = ARGB.colorFromFloat(alpha, red, green, blue);
            Set<Holder<MobEffect>> matchingEffects = EFFECTS_BY_COLOR.get(color);
            if (matchingEffects != null) {
               effects.addAll(matchingEffects);
            }
         }
      }

      return effects;
   }

   static {
      EFFECTS_BY_COLOR = new HashMap<>();
      MISSING_POTION = new Potion("empty");
      BuiltInRegistries.MOB_EFFECT.listElements().forEach(PotionUtils::registerEffectColor);
   }

   private static void registerEffectColor(Reference<MobEffect> reference) {
      int effectColor = reference.value().getColor();
      int color = ARGB.color(255, effectColor);
      EFFECTS_BY_COLOR.computeIfAbsent(color, unused -> new HashSet<>()).add(reference);
   }
}
