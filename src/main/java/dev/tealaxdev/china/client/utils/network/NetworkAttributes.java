package dev.tealaxdev.china.client.utils.network;

import io.netty.util.AttributeKey;

/**
 * Channel attributes shared by the packet pipeline.
 */
public final class NetworkAttributes {
   /**
    * Set on the channel right before a write that must not be delayed by
    * {@link PingSpoofDelayHandler}. The handler consumes the flag on the
    * event loop, so the bypass can never leak into a later write.
    */
   public static final AttributeKey<Boolean> BYPASS_DELAY =
      AttributeKey.valueOf("cnclient_bypass_delay");

   private NetworkAttributes() {
   }
}
