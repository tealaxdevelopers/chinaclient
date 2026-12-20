package dev.tealaxdev.china.pb;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Control channel between cnclient and its PingBypass server mode.
 */
public record PbPayload(PbPayload.Kind kind, String value) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PbPayload> ID =
      new CustomPacketPayload.Type<>(net.minecraft.resources.Identifier.fromNamespaceAndPath("cnclient", "pingbypass"));
   public static final StreamCodec<FriendlyByteBuf, PbPayload> CODEC =
      CustomPacketPayload.codec(PbPayload::write, PbPayload::new);

   public PbPayload {
      // The codec writes the value unconditionally; a null from a caller must
      // not turn into an NPE on the netty thread.
      value = value == null ? "" : value;
   }

   public PbPayload(Kind kind) {
      this(kind, "");
   }

   private PbPayload(FriendlyByteBuf buffer) {
      this(readKind(buffer), buffer.readUtf(32767));
   }

   private static Kind readKind(FriendlyByteBuf buffer) {
      Kind[] kinds = Kind.values();
      int ordinal = buffer.readVarInt();
      if (ordinal < 0 || ordinal >= kinds.length) {
         throw new IllegalArgumentException("Unknown PingBypass payload kind: " + ordinal);
      }
      return kinds[ordinal];
   }

   private void write(FriendlyByteBuf buffer) {
      buffer.writeVarInt(this.kind.ordinal());
      buffer.writeUtf(this.value, 32767);
   }

   @Override
   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   public enum Kind {
      PASSWORD,
      ENABLE,
      SETTING,
      FRIEND,
      PING,
      STAY
   }
}
