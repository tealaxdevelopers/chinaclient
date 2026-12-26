package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

/**
 * Selects which anti-cheat the module tunes itself for. Higher profiles add
 * extra delay and lower the raw strength so the action looks more natural.
 */
public enum BypassProfileChoice implements NamedEntry {
   VANILLA("Vanilla"),
   NCP("NCP"),
   GRIM_V2("GrimV2"),
   GRIM_V3("GrimV3");

   private final String displayName;

   BypassProfileChoice(String displayName) {
      this.displayName = displayName;
   }

   @Override
   public String getName() {
      return this.displayName;
   }

   public boolean isGrim() {
      return this == GRIM_V2 || this == GRIM_V3;
   }

   /** Extra delay in milliseconds added before an action. */
   public int extraDelayMillis() {
      return switch (this) {
         case VANILLA -> 0;
         case NCP -> 20;
         case GRIM_V2 -> 45;
         case GRIM_V3 -> 60;
      };
   }

   /** Extra delay in ticks added before an action. */
   public int extraDelayTicks() {
      return (this.extraDelayMillis() + 49) / 50;
   }

   /** Multiplier for raw movement or motion changes. */
   public double strengthFactor() {
      return switch (this) {
         case VANILLA -> 1.0D;
         case NCP -> 0.95D;
         case GRIM_V2 -> 0.85D;
         case GRIM_V3 -> 0.75D;
      };
   }

   /** Highest amount of packets a module may hold for this profile. */
   public int maxHeldPackets() {
      return switch (this) {
         case VANILLA -> Integer.MAX_VALUE;
         case NCP -> 200;
         case GRIM_V2 -> 120;
         case GRIM_V3 -> 80;
      };
   }
}
