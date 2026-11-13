 

















package grim.mixins;

import a.s7;
import grim.mixin.Mixin;
import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.fabric.impl.networking.AbstractNetworkAddon;
import net.fabricmc.fabric.impl.networking.client.ClientConfigurationNetworkAddon;
import net.fabricmc.fabric.impl.networking.client.ClientPlayNetworkAddon;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.server.ServerLinks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl")
public abstract class ClientCommonPacketListenerImplMixin {
    
    
    
    public void onCustomPayload(ClientboundCustomPayloadPacket clientboundCustomPayloadPacket, CallbackInfo callbackInfo) {
        CustomPacketPayload customPacketPayload = clientboundCustomPayloadPacket.payload();
        try {
            boolean bl;
            AbstractNetworkAddon abstractNetworkAddon = this.getAddon();
            if (abstractNetworkAddon instanceof ClientPlayNetworkAddon) {
                ClientPlayNetworkAddon clientPlayNetworkAddon = (ClientPlayNetworkAddon)abstractNetworkAddon;
                bl = clientPlayNetworkAddon.handle(customPacketPayload);
            } else {
                abstractNetworkAddon = this.getAddon();
                if (abstractNetworkAddon instanceof ClientConfigurationNetworkAddon) {
                    ClientConfigurationNetworkAddon clientConfigurationNetworkAddon = (ClientConfigurationNetworkAddon)abstractNetworkAddon;
                    bl = clientConfigurationNetworkAddon.handle(customPacketPayload);
                } else {
                    throw new IllegalStateException("Unknown network addon");
                }
            }
            if (bl) {
                callbackInfo.cancel();
            }
        }
        catch (RunningOnDifferentThreadException runningOnDifferentThreadException) {
            this.minecraft.packetProcessor().scheduleIfPossible((PacketListener)this, (Packet)clientboundCustomPayloadPacket);
            callbackInfo.cancel();
        }
    }

    
    
    public void handleCustomPayload(ClientboundCustomPayloadPacket clientboundCustomPayloadPacket) {
        CallbackInfo callbackInfo = new CallbackInfo("handleCustomPayload", true);
        this.onCustomPayload(clientboundCustomPayloadPacket, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        CustomPacketPayload customPacketPayload = clientboundCustomPayloadPacket.payload();
        if (customPacketPayload instanceof DiscardedPayload) {
            return;
        }
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundCustomPayloadPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        if (customPacketPayload instanceof BrandPayload) {
            BrandPayload brandPayload = (BrandPayload)customPacketPayload;
            this.serverBrand = brandPayload.brand();
            this.telemetryManager.onServerBrandReceived(brandPayload.brand());
        } else {
            this.handleCustomPayload(customPacketPayload);
        }
    }

    
    public void onPacketError(Packet packet, Exception exception) {
        CancellableEvent event = new CancellableEvent(true);
        if (s7.t((PacketListener)((PacketListener)this), (Packet)packet)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        LOGGER.error("Failed to handle packet {}, disconnecting", (Object)packet, (Object)exception);
        Optional<Path> optional = this.storeDisconnectionReport(packet, exception);
        Optional<URI> optional2 = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map(ServerLinks.Entry::link);
        this.connection.disconnect(new DisconnectionDetails((Component)Component.translatable((String)"disconnect.packetError"), optional, optional2));
    }

}
