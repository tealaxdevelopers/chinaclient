 
















package net.minecraft.client.multiplayer;

import a.s7;
import b.b;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.api.networking.v1.context.PacketContextProvider;
import net.fabricmc.fabric.impl.networking.AbstractNetworkAddon;
import net.fabricmc.fabric.impl.networking.PacketListenerExtensions;
import net.fabricmc.fabric.impl.networking.client.ClientConfigurationNetworkAddon;
import net.fabricmc.fabric.impl.networking.client.ClientPlayNetworkAddon;
import net.fabricmc.fabric.mixin.networking.client.accessor.ClientCommonPacketListenerImplAccessor;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.client.gui.screens.dialog.DialogScreens;
import net.minecraft.client.gui.screens.dialog.WaitingForResponseScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public abstract class ClientCommonPacketListenerImpl
implements ClientCommonPacketListener,
PacketContextProvider,
ClientCommonPacketListenerImplAccessor,
PacketListenerExtensions {
    private static final Component GENERIC_DISCONNECT_MESSAGE = Component.translatable((String)"disconnect.lost");
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final Minecraft minecraft;
    protected final Connection connection;
    protected final ServerData serverData;
    protected String serverBrand;
    protected final WorldSessionTelemetryManager telemetryManager;
    protected final Screen postDisconnectScreen;
    protected boolean isTransferring;
    private final List<DeferredPacket> deferredPackets = new ArrayList<DeferredPacket>();
    protected final Map<Identifier, byte[]> serverCookies;
    protected Map<String, String> customReportDetails;
    private ServerLinks serverLinks;
    protected final Map<UUID, PlayerInfo> seenPlayers;
    protected boolean seenInsecureChatWarning;

    protected ClientCommonPacketListenerImpl(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie) {
        this.minecraft = minecraft;
        this.connection = connection;
        this.serverData = commonListenerCookie.serverData();
        this.serverBrand = commonListenerCookie.serverBrand();
        this.telemetryManager = commonListenerCookie.telemetryManager();
        this.postDisconnectScreen = commonListenerCookie.postDisconnectScreen();
        this.serverCookies = commonListenerCookie.serverCookies();
        this.customReportDetails = commonListenerCookie.customReportDetails();
        this.serverLinks = commonListenerCookie.serverLinks();
        this.seenPlayers = new HashMap<UUID, PlayerInfo>(commonListenerCookie.seenPlayers());
        this.seenInsecureChatWarning = commonListenerCookie.seenInsecureChatWarning();
    }

    public Connection getConnection() {
        return this.connection;
    }

    public void send(Packet<?> packet) {
        this.connection.send(packet);
    }

    
    public void handler$zkm000$fabric-networking-api-v1$onCustomPayload(ClientboundCustomPayloadPacket clientboundCustomPayloadPacket, CallbackInfo callbackInfo) {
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

    public void fillListenerSpecificCrashDetails(CrashReport crashReport, CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Is Local", () -> String.valueOf(this.connection.isMemoryConnection()));
        crashReportCategory.setDetail("Server type", () -> this.serverData != null ? this.serverData.type().toString() : "<none>");
        crashReportCategory.setDetail("Server brand", () -> this.serverBrand);
        if (!this.customReportDetails.isEmpty()) {
            CrashReportCategory crashReportCategory2 = crashReport.addCategory("Custom Server Details");
            this.customReportDetails.forEach((arg_0, arg_1) -> ((CrashReportCategory)crashReportCategory2).setDetail(arg_0, arg_1));
        }
    }

    public ServerLinks serverLinks() {
        return this.serverLinks;
    }

    public void showDialog(Holder<Dialog> holder, Screen screen) {
        this.showDialog(holder, this.createDialogAccess(), screen);
    }

    protected void showDialog(Holder<Dialog> holder, DialogConnectionAccess dialogConnectionAccess, Screen screen) {
        Screen screen2;
        DialogScreen dialogScreen;
        if (screen instanceof DialogScreen.WarningScreen) {
            Screen screen3;
            DialogScreen dialogScreen2;
            DialogScreen.WarningScreen warningScreen = (DialogScreen.WarningScreen)screen;
            Screen screen4 = warningScreen.returnScreen();
            if (screen4 instanceof DialogScreen) {
                dialogScreen2 = (DialogScreen)screen4;
                screen3 = dialogScreen2.previousScreen();
            } else {
                screen3 = screen4;
            }
            Screen screen5 = screen3;
            dialogScreen2 = DialogScreens.createFromData((Dialog)((Dialog)holder.value()), (Screen)screen5, (DialogConnectionAccess)dialogConnectionAccess);
            if (dialogScreen2 != null) {
                warningScreen.updateReturnScreen((Screen)dialogScreen2);
            } else {
                LOGGER.warn("Failed to show dialog for data {}", holder);
            }
            return;
        }
        if (screen instanceof DialogScreen) {
            dialogScreen = (DialogScreen)screen;
            screen2 = dialogScreen.previousScreen();
        } else if (screen instanceof WaitingForResponseScreen) {
            WaitingForResponseScreen waitingForResponseScreen = (WaitingForResponseScreen)screen;
            screen2 = waitingForResponseScreen.previousScreen();
        } else {
            screen2 = screen;
        }
        dialogScreen = DialogScreens.createFromData((Dialog)((Dialog)holder.value()), (Screen)screen2, (DialogConnectionAccess)dialogConnectionAccess);
        if (dialogScreen != null) {
            this.minecraft.gui.setScreen((Screen)dialogScreen);
        } else {
            LOGGER.warn("Failed to show dialog for data {}", holder);
        }
    }

    public PacketContext getPacketContext() {
        return this.connection.getPacketContext();
    }

    public void handlePing(ClientboundPingPacket clientboundPingPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundPingPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.send((Packet<?>)new ServerboundPongPacket(clientboundPingPacket.getId()));
    }

    private void sendWhen(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier booleanSupplier, Duration duration) {
        if (booleanSupplier.getAsBoolean()) {
            this.send(packet);
        } else {
            this.deferredPackets.add(new DeferredPacket(packet, booleanSupplier, Util.getMillis() + duration.toMillis()));
        }
    }

    protected abstract DialogConnectionAccess createDialogAccess();

    protected void sendDeferredPackets() {
        Iterator<DeferredPacket> iterator = this.deferredPackets.iterator();
        while (iterator.hasNext()) {
            DeferredPacket deferredPacket = iterator.next();
            if (deferredPacket.sendCondition().getAsBoolean()) {
                this.send(deferredPacket.packet);
                iterator.remove();
                continue;
            }
            if (deferredPacket.expirationTime() > Util.getMillis()) continue;
            iterator.remove();
        }
    }

    public void handleClearDialog(ClientboundClearDialogPacket clientboundClearDialogPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundClearDialogPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.clearDialog();
    }

    public void handleStoreCookie(ClientboundStoreCookiePacket clientboundStoreCookiePacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundStoreCookiePacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.serverCookies.put(clientboundStoreCookiePacket.key(), clientboundStoreCookiePacket.payload());
    }

    public void handleResourcePackPop(ClientboundResourcePackPopPacket clientboundResourcePackPopPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundResourcePackPopPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        clientboundResourcePackPopPacket.id().ifPresentOrElse(uUID -> this.minecraft.getDownloadedPackSource().popPack(uUID), () -> this.minecraft.getDownloadedPackSource().popAll());
    }

    public void handleResourcePackPush(ClientboundResourcePackPushPacket clientboundResourcePackPushPacket) {
        ServerData.ServerPackStatus serverPackStatus;
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundResourcePackPushPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        UUID uUID = clientboundResourcePackPushPacket.id();
        URL uRL = ClientCommonPacketListenerImpl.parseResourcePackUrl(clientboundResourcePackPushPacket.url());
        if (uRL == null) {
            this.connection.send((Packet<?>)new ServerboundResourcePackPacket(uUID, ServerboundResourcePackPacket.Action.INVALID_URL));
            return;
        }
        String string = clientboundResourcePackPushPacket.hash();
        boolean bl = clientboundResourcePackPushPacket.required();
        ServerData.ServerPackStatus serverPackStatus2 = serverPackStatus = this.serverData != null ? this.serverData.getResourcePackStatus() : ServerData.ServerPackStatus.PROMPT;
        if (serverPackStatus == ServerData.ServerPackStatus.PROMPT || bl && serverPackStatus == ServerData.ServerPackStatus.DISABLED) {
            this.minecraft.gui.setScreen(this.addOrUpdatePackPrompt(uUID, uRL, string, bl, clientboundResourcePackPushPacket.prompt().orElse(null)));
        } else {
            this.minecraft.getDownloadedPackSource().pushPack(uUID, uRL, string);
        }
    }

    public void handleTransfer(ClientboundTransferPacket clientboundTransferPacket) {
        this.isTransferring = true;
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundTransferPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        if (this.serverData == null) {
            throw new IllegalStateException("Cannot transfer to server from singleplayer");
        }
        this.connection.disconnect(Component.translatable((String)"disconnect.transfer"));
        this.connection.setReadOnly();
        this.connection.handleDisconnection();
        ServerAddress serverAddress = new ServerAddress(clientboundTransferPacket.host(), clientboundTransferPacket.port());
        ConnectScreen.startConnecting((Screen)Objects.requireNonNullElseGet(this.postDisconnectScreen, TitleScreen::new), (Minecraft)this.minecraft, (ServerAddress)serverAddress, (ServerData)this.serverData, (boolean)false, (TransferState)new TransferState(this.serverCookies, this.seenPlayers, this.seenInsecureChatWarning));
    }

    public void handleCustomReportDetails(ClientboundCustomReportDetailsPacket clientboundCustomReportDetailsPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundCustomReportDetailsPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.customReportDetails = clientboundCustomReportDetailsPacket.details();
    }

    private Optional<Path> storeDisconnectionReport(Packet packet, Throwable throwable) {
        CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Packet handling error");
        PacketUtils.fillCrashReport((CrashReport)crashReport, (PacketListener)this, (Packet)packet);
        Path path = this.minecraft.gameDirectory.toPath().resolve("debug");
        Path path2 = path.resolve("disconnect-" + Util.getFilenameFormattedDateTime() + "-client.txt");
        Optional optional = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT);
        List list = optional.map(entry -> List.of("Server bug reporting link: " + String.valueOf(entry.link()))).orElse(List.of());
        if (crashReport.saveToFile(path2, ReportType.NETWORK_PROTOCOL_ERROR, list)) {
            return Optional.of(path2);
        }
        return Optional.empty();
    }

    public void clearDialog() {
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof DialogScreen.WarningScreen) {
            DialogScreen.WarningScreen warningScreen = (DialogScreen.WarningScreen)screen;
            if ((screen = warningScreen.returnScreen()) instanceof DialogScreen) {
                DialogScreen dialogScreen = (DialogScreen)screen;
                warningScreen.updateReturnScreen(dialogScreen.previousScreen());
            }
        } else {
            screen = this.minecraft.gui.screen();
            if (screen instanceof DialogScreen) {
                DialogScreen dialogScreen = (DialogScreen)screen;
                this.minecraft.gui.setScreen(dialogScreen.previousScreen());
            }
        }
    }

    public void handleServerLinks(ClientboundServerLinksPacket clientboundServerLinksPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundServerLinksPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        List list = clientboundServerLinksPacket.links();
        ImmutableList.Builder builder = ImmutableList.builderWithExpectedSize((int)list.size());
        for (ServerLinks.UntrustedEntry untrustedEntry : list) {
            try {
                URI uRI = Util.parseAndValidateUntrustedUri((String)untrustedEntry.link());
                builder.add((Object)new ServerLinks.Entry(untrustedEntry.type(), uRI));
            }
            catch (Exception exception) {
                LOGGER.warn("Received invalid link for type {}:{}", new Object[]{untrustedEntry.type(), untrustedEntry.link(), exception});
            }
        }
        this.serverLinks = new ServerLinks((List)builder.build());
    }

    public void handleShowDialog(ClientboundShowDialogPacket clientboundShowDialogPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundShowDialogPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.showDialog((Holder<Dialog>)clientboundShowDialogPacket.dialog(), this.minecraft.gui.screen());
    }

    private static URL parseResourcePackUrl(String string) {
        try {
            URL uRL = new URL(string);
            String string2 = uRL.getProtocol();
            if ("http".equals(string2) || "https".equals(string2)) {
                return uRL;
            }
        }
        catch (MalformedURLException malformedURLException) {
            return null;
        }
        return null;
    }

    public void handleDisconnect(ClientboundDisconnectPacket clientboundDisconnectPacket) {
        this.connection.disconnect(clientboundDisconnectPacket.reason());
    }

    private static Component preparePackPrompt(Component component, Component component2) {
        if (component2 == null) {
            return component;
        }
        return Component.translatable((String)"multiplayer.texturePrompt.serverPrompt", (Object[])new Object[]{component, component2});
    }

    public void handleRequestCookie(ClientboundCookieRequestPacket clientboundCookieRequestPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundCookieRequestPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.connection.send((Packet<?>)new ServerboundCookieResponsePacket(clientboundCookieRequestPacket.key(), this.serverCookies.get(clientboundCookieRequestPacket.key())));
    }

    private Screen addOrUpdatePackPrompt(UUID uUID, URL uRL, String string, boolean bl, Component component) {
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof PackConfirmScreen) {
            PackConfirmScreen packConfirmScreen = (PackConfirmScreen)screen;
            return packConfirmScreen.update(this.minecraft, uUID, uRL, string, bl, component);
        }
        return new PackConfirmScreen(this, this.minecraft, screen, List.of(new PackConfirmScreen.PendingRequest(uUID, uRL, string)), bl, component);
    }

    protected Screen createDisconnectScreen(DisconnectionDetails disconnectionDetails) {
        Screen screen = Objects.requireNonNullElseGet(this.postDisconnectScreen, () -> this.serverData != null ? new JoinMultiplayerScreen((Screen)new TitleScreen()) : new TitleScreen());
        if (this.serverData != null && this.serverData.isRealm()) {
            return new DisconnectedScreen(screen, GENERIC_DISCONNECT_MESSAGE, disconnectionDetails, CommonComponents.GUI_BACK);
        }
        return new DisconnectedScreen(screen, GENERIC_DISCONNECT_MESSAGE, disconnectionDetails);
    }

    protected abstract void handleCustomPayload(CustomPacketPayload var1);

    public void handleCustomPayload(ClientboundCustomPayloadPacket clientboundCustomPayloadPacket) {
        CallbackInfo callbackInfo = new CallbackInfo("handleCustomPayload", true);
        this.handler$zkm000$fabric-networking-api-v1$onCustomPayload(clientboundCustomPayloadPacket, callbackInfo);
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

    public void onDisconnect(DisconnectionDetails disconnectionDetails) {
        this.telemetryManager.onDisconnect();
        this.minecraft.disconnect(this.createDisconnectScreen(disconnectionDetails), this.isTransferring);
        LOGGER.warn("Client disconnected with reason: {}", (Object)disconnectionDetails.reason().getString());
    }

    public boolean shouldHandleMessage(Packet<?> packet) {
        if (super.shouldHandleMessage(packet)) {
            return true;
        }
        return this.isTransferring && (packet instanceof ClientboundStoreCookiePacket || packet instanceof ClientboundTransferPacket);
    }

    public void handleKeepAlive(ClientboundKeepAlivePacket clientboundKeepAlivePacket) {
        this.sendWhen((Packet<? extends ServerboundPacketListener>)new ServerboundKeepAlivePacket(clientboundKeepAlivePacket.getId()), () -> !RenderSystem.isFrozenAtPollEvents(), Duration.ofMinutes(1L));
    }

    public void onPacketError(Packet packet, Exception exception) {
        b b2 = new b(true);
        if (s7.t((PacketListener)((PacketListener)this), (Packet)packet)) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        LOGGER.error("Failed to handle packet {}, disconnecting", (Object)packet, (Object)exception);
        Optional<Path> optional = this.storeDisconnectionReport(packet, exception);
        Optional<URI> optional2 = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map(ServerLinks.Entry::link);
        this.connection.disconnect(new DisconnectionDetails((Component)Component.translatable((String)"disconnect.packetError"), optional, optional2));
    }

    public DisconnectionDetails createDisconnectionInfo(Component component, Throwable throwable) {
        Optional<Path> optional = this.storeDisconnectionReport(null, throwable);
        Optional<URI> optional2 = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map(ServerLinks.Entry::link);
        return new DisconnectionDetails(component, optional, optional2);
    }

    public String serverBrand() {
        return this.serverBrand;
    }
}
