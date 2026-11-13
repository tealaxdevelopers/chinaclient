 

















package grim.mixins;

import a.FI;
import a.Jx;
import a.Rq;
import a.Y2;
import a.YD;
import a.Yc;
import a.su;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.hash.HashCode;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.serialization.DynamicOps;
import grim.mixin.Mixin;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTrackerHolder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.fabricmc.fabric.impl.attachment.GlobalAttachmentsImpl;
import net.fabricmc.fabric.impl.command.client.ClientCommandInternals;
import net.fabricmc.fabric.impl.command.client.ClientSuggestionProviderExtensions;
import net.fabricmc.fabric.impl.event.lifecycle.LoadedChunksCache;
import net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl;
import net.fabricmc.fabric.impl.networking.client.ClientPlayNetworkAddon;
import net.fabricmc.fabric.impl.recipe.sync.client.SynchronizedClientRecipesSetter;
import net.minecraft.client.ClientClockManager;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.chat.LastSeenMessagesTracker;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSignatureCache;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.Crypt;
import net.minecraft.util.HashOps;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.multiplayer.ClientPacketListener")
public abstract class ClientPacketListenerMixin {
    
    
    
    private void onGameJoin(ClientboundLoginPacket clientboundLoginPacket, CallbackInfo callbackInfo) {
        CommandDispatcher commandDispatcher = new CommandDispatcher();
        ClientCommandInternals.setActiveDispatcher((CommandDispatcher)commandDispatcher);
        ((ClientCommandRegistrationCallback)ClientCommandRegistrationCallback.EVENT.invoker()).register(commandDispatcher, CommandBuildContext.simple((HolderLookup.Provider)this.registryAccess, (FeatureFlagSet)this.enabledFeatures));
        ClientCommandInternals.finalizeInit();
    }

    
    
    private void onGameJoin2(ClientboundLoginPacket clientboundLoginPacket, CallbackInfo callbackInfo) {
        if (this.level != null) {
            for (Entity debugValueSource : this.level.entitiesForRendering()) {
                ((ClientEntityEvents.Unload)ClientEntityEvents.ENTITY_UNLOAD.invoker()).onUnload(debugValueSource, this.level);
            }
            for (LevelChunk levelChunk : ((LoadedChunksCache)this.level).fabric_getLoadedChunks()) {
                for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                    ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, this.level);
                }
            }
        }
    }

    
    
    private void onInitAddon(CallbackInfo callbackInfo) {
        this.addon = new ClientPlayNetworkAddon(this, this.minecraft);
        ClientNetworkingImpl.setClientPlayAddon((ClientPlayNetworkAddon)this.addon);
        this.addon.lateInit();
    }

    
    
    private void onClearLevel(CallbackInfo callbackInfo) {
        if (this.level != null) {
            for (Entity debugValueSource : this.level.entitiesForRendering()) {
                ((ClientEntityEvents.Unload)ClientEntityEvents.ENTITY_UNLOAD.invoker()).onUnload(debugValueSource, this.level);
            }
            for (LevelChunk levelChunk : ((LoadedChunksCache)this.level).fabric_getLoadedChunks()) {
                for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                    ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, this.level);
                }
            }
        }
    }

    
    
    private void onSendCommand2(String string, CallbackInfo callbackInfo) {
        if (ClientCommandInternals.executeCommand((String)string, (FabricClientCommandSource)((FabricClientCommandSource)this.suggestionsProvider), null)) {
            callbackInfo.cancel();
        }
    }

    
    
    private void onSendCommand2(String string, Screen screen, CallbackInfo callbackInfo) {
        if (ClientCommandInternals.executeCommand((String)string, (FabricClientCommandSource)((FabricClientCommandSource)this.suggestionsProvider), (FabricClientCommandSource)((FabricClientCommandSource)this.restrictedSuggestionsProvider))) {
            callbackInfo.cancel();
        }
    }

    
    
    private void onOnCommandTree(ClientboundCommandsPacket clientboundCommandsPacket, CallbackInfo callbackInfo) {
        ClientCommandInternals.addCommands(this.commands, (FabricClientCommandSource)((FabricClientCommandSource)this.suggestionsProvider));
    }

    
    
    private void onInvokeTagsLoaded(ClientboundUpdateTagsPacket clientboundUpdateTagsPacket, CallbackInfo callbackInfo) {
        ((CommonLifecycleEvents.TagsLoaded)CommonLifecycleEvents.TAGS_LOADED.invoker()).onTagsLoaded((RegistryAccess)this.registryAccess, true);
    }

    
    
    private void onPlayerRespawn(ClientboundRespawnPacket clientboundRespawnPacket, CallbackInfo callbackInfo) {
        if (this.level != null) {
            for (Entity debugValueSource : this.level.entitiesForRendering()) {
                ((ClientEntityEvents.Unload)ClientEntityEvents.ENTITY_UNLOAD.invoker()).onUnload(debugValueSource, this.level);
            }
            for (LevelChunk levelChunk : ((LoadedChunksCache)this.level).fabric_getLoadedChunks()) {
                for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                    ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, this.level);
                }
            }
        }
    }

    
    
    private void onInitGlobalAttachments(CallbackInfo callbackInfo) {
        this.globalAttachments = new GlobalAttachmentsImpl(null);
    }

    
    
    private void onHandleServerPlayReady(ClientboundLoginPacket clientboundLoginPacket, CallbackInfo callbackInfo) {
        this.addon.onServerReady();
    }

    
    
    private void wrapCopyPreviousRecipes(ClientPacketListener clientPacketListener, ClientRecipeContainer clientRecipeContainer, Operation operation) {
        ((SynchronizedClientRecipesSetter)clientRecipeContainer).fabric_setSynchronizedClientRecipes(this.recipes.getSynchronizedRecipes());
        operation.call(new Object[]{clientPacketListener, clientRecipeContainer});
    }

    
    
    private void onSetLastReceivedCommandsPacket(ClientboundCommandsPacket clientboundCommandsPacket, CallbackInfo callbackInfo) {
        this.lastReceivedCommandsPacket = clientboundCommandsPacket;
    }

    
    
    private void onFabric_allowSendCommandMessage(String string, CallbackInfo callbackInfo, LocalRef localRef) {
        if (((ClientSendMessageEvents.AllowCommand)ClientSendMessageEvents.ALLOW_COMMAND.invoker()).allowSendCommandMessage((String)localRef.get())) {
            localRef.set((Object)((ClientSendMessageEvents.ModifyCommand)ClientSendMessageEvents.MODIFY_COMMAND.invoker()).modifySendCommandMessage((String)localRef.get()));
            ((ClientSendMessageEvents.Command)ClientSendMessageEvents.COMMAND.invoker()).onSendCommandMessage((String)localRef.get());
        } else {
            ((ClientSendMessageEvents.CommandCanceled)ClientSendMessageEvents.COMMAND_CANCELED.invoker()).onSendCommandMessageCanceled((String)localRef.get());
            callbackInfo.cancel();
        }
    }

    
    
    private void onFabric_allowSendChatMessage(String string, CallbackInfo callbackInfo, LocalRef localRef) {
        if (((ClientSendMessageEvents.AllowChat)ClientSendMessageEvents.ALLOW_CHAT.invoker()).allowSendChatMessage((String)localRef.get())) {
            localRef.set((Object)((ClientSendMessageEvents.ModifyChat)ClientSendMessageEvents.MODIFY_CHAT.invoker()).modifySendChatMessage((String)localRef.get()));
            ((ClientSendMessageEvents.Chat)ClientSendMessageEvents.CHAT.invoker()).onSendChatMessage((String)localRef.get());
        } else {
            ((ClientSendMessageEvents.ChatCanceled)ClientSendMessageEvents.CHAT_CANCELED.invoker()).onSendChatMessageCanceled((String)localRef.get());
            callbackInfo.cancel();
        }
    }

    
    
    private void onInit(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie, CallbackInfo callbackInfo) {
        ((ClientSuggestionProviderExtensions)this.suggestionsProvider).fabric_markAttended();
    }

    
    
    private void onChunkUnloadPacket(ClientboundForgetLevelChunkPacket clientboundForgetLevelChunkPacket, CallbackInfo callbackInfo) {
        ChunkTrackerHolder.get((ClientLevel)this.level).onChunkStatusRemoved(clientboundForgetLevelChunkPacket.pos().x(), clientboundForgetLevelChunkPacket.pos().z(), 3);
    }

    
    
    private void onLightDataReceived(int n, int n2, ClientboundLightUpdatePacketData clientboundLightUpdatePacketData, boolean bl, CallbackInfo callbackInfo) {
        ChunkTrackerHolder.get((ClientLevel)this.level).onChunkStatusAdded(n, n2, 2);
    }

    
    
    private void wrapCopyAttachmentsOnClientRespawn(Minecraft minecraft, LocalPlayer localPlayer, Operation operation, ClientboundRespawnPacket clientboundRespawnPacket, LocalPlayer localPlayer2) {
        AttachmentTargetImpl.transfer((AttachmentTarget)localPlayer2, (AttachmentTarget)localPlayer, (!clientboundRespawnPacket.shouldKeep((byte)1) ? 1 : 0) != 0);
        operation.call(new Object[]{minecraft, localPlayer});
    }

    
    
    private void bridge245(Minecraft minecraft, LocalPlayer localPlayer, Operation operation, ClientboundRespawnPacket clientboundRespawnPacket, LocalRef localRef) {
        this.wrapCopyAttachmentsOnClientRespawn(minecraft, localPlayer, operation, clientboundRespawnPacket, (LocalPlayer)((Object)localRef.get()));
    }

    
    
    private void recovered$init(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie) {
        
        this.localGameProfile = commonListenerCookie.localGameProfile();
        this.registryAccess = commonListenerCookie.receivedRegistries();
        RegistryOps registryOps = this.registryAccess.createSerializationContext((DynamicOps)HashOps.CRC32C_INSTANCE);
        this.decoratedHashOpsGenerator = typedDataComponent -> ((HashCode)typedDataComponent.encodeValue((DynamicOps)registryOps).getOrThrow(string -> new IllegalArgumentException("Failed to hash " + String.valueOf(typedDataComponent) + ": " + string))).asInt();
        this.enabledFeatures = commonListenerCookie.enabledFeatures();
        this.advancements = new ClientAdvancements(minecraft, this.telemetryManager);
        PermissionSet permissionSet = permission -> {
            LocalPlayer localPlayer = minecraft.player;
            return localPlayer != null && localPlayer.permissions().hasPermission(permission);
        };
        this.suggestionsProvider = new ClientSuggestionProvider(this, minecraft, permissionSet.union(ALLOW_RESTRICTED_COMMANDS));
        this.restrictedSuggestionsProvider = new ClientSuggestionProvider(this, minecraft, PermissionSet.NO_PERMISSIONS);
        this.pingDebugMonitor = new PingDebugMonitor(this, minecraft.getDebugOverlay().getPingLogger());
        this.debugSubscriber = new ClientDebugSubscriber(this, minecraft.getDebugOverlay());
        if (commonListenerCookie.chatState() != null) {
            minecraft.gui.hud.getChat().restoreState(commonListenerCookie.chatState());
        }
        this.potionBrewing = PotionBrewing.bootstrap((FeatureFlagSet)this.enabledFeatures);
        this.fuelValues = FuelValues.vanillaBurnTimes((HolderLookup.Provider)commonListenerCookie.receivedRegistries(), (FeatureFlagSet)this.enabledFeatures);
        this.levelLoadTracker = commonListenerCookie.levelLoadTracker();
        this.clockManager = new ClientClockManager();
        this.onInitAddon(null);
        this.onInit(minecraft, connection, commonListenerCookie, null);
        this.onInitGlobalAttachments(null);
    }

    
    public void sendUnattendedCommand(String string, Screen screen) {
        CallbackInfo callbackInfo = new CallbackInfo("sendUnattendedCommand", true);
        this.onSendCommand2(string, screen, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        switch (this.verifyCommand(string).ordinal()) {
            case 0: {
                this.send((Packet<?>)new ServerboundChatCommandPacket(string));
                this.minecraft.gui.setScreen(screen);
                break;
            }
            case 1: {
                this.openCommandSendConfirmationWindow(string, "multiplayer.confirm_command.parse_errors", screen);
                break;
            }
            case 3: {
                this.openCommandSendConfirmationWindow(string, "multiplayer.confirm_command.permissions_required", screen);
                break;
            }
            case 2: {
                this.openSignedCommandSendConfirmationWindow(string, "multiplayer.confirm_command.signature_required", screen);
            }
        }
    }

    
    public void sendChat(String string) {
        CancellableEvent event = new CancellableEvent(true);
        Y2 y2 = new Y2(string);
        y2.R();
        if (y2.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        CallbackInfo callbackInfo = new CallbackInfo("sendChat", true);
        LocalRefImpl localRefImpl = new LocalRefImpl();
        localRefImpl.init((Object)string);
        this.onFabric_allowSendChatMessage(string, callbackInfo, (LocalRef)localRefImpl);
        string = (String)localRefImpl.dispose();
        if (callbackInfo.isCancelled()) {
            return;
        }
        Instant instant = Instant.now();
        long l = Crypt.SaltSupplier.getLong();
        LastSeenMessagesTracker.Update update = this.lastSeenMessages.generateAndApplyUpdate();
        MessageSignature messageSignature = this.signedMessageEncoder.pack(new SignedMessageBody(string, instant, l, update.lastSeen()));
        this.send((Packet<?>)new ServerboundChatPacket(string, instant, l, messageSignature, update.update()));
    }

    
    public void sendCommand(String string2) {
        CallbackInfo callbackInfo = new CallbackInfo("sendCommand", true);
        LocalRefImpl localRefImpl = new LocalRefImpl();
        localRefImpl.init((Object)string2);
        this.onFabric_allowSendCommandMessage(string2, callbackInfo, (LocalRef)localRefImpl);
        string2 = (String)localRefImpl.dispose();
        if (callbackInfo.isCancelled()) {
            return;
        }
        CallbackInfo callbackInfo2 = new CallbackInfo("sendCommand", true);
        this.onSendCommand2(string2, callbackInfo2);
        if (callbackInfo2.isCancelled()) {
            return;
        }
        SignableCommand signableCommand = SignableCommand.of((ParseResults)this.commands.parse(string2, (Object)this.suggestionsProvider));
        if (signableCommand.arguments().isEmpty()) {
            this.send((Packet<?>)new ServerboundChatCommandPacket(string2));
            return;
        }
        Instant instant = Instant.now();
        long l = Crypt.SaltSupplier.getLong();
        LastSeenMessagesTracker.Update update = this.lastSeenMessages.generateAndApplyUpdate();
        ArgumentSignatures argumentSignatures = ArgumentSignatures.signCommand((SignableCommand)signableCommand, string -> {
            SignedMessageBody signedMessageBody = new SignedMessageBody(string, instant, l, update.lastSeen());
            return this.signedMessageEncoder.pack(signedMessageBody);
        });
        this.send((Packet<?>)new ServerboundChatCommandSignedPacket(string2, instant, l, argumentSignatures, update.update()));
    }

    
    public void handleSetEntityMotion(ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundSetEntityMotionPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(clientboundSetEntityMotionPacket.id());
        if (entity == null) {
            return;
        }
        Object local5_3 = null;
        Vec3 vec3 = clientboundSetEntityMotionPacket.movement();
        Entity entity2 = entity;
        Object[] objectArray = new Object[]{entity2, vec3};
        ((Entity)objectArray[0]).lerpMotion((Vec3)objectArray[1]);
        new Jx(su.f((Entity)entity2)).R();
    }

    
    public void handleLogin(ClientboundLoginPacket clientboundLoginPacket) {
        ClientLevel.ClientLevelData clientLevelData;
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundLoginPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.minecraft.gameMode = new MultiPlayerGameMode(this.minecraft, this);
        CommonPlayerSpawnInfo commonPlayerSpawnInfo = clientboundLoginPacket.commonPlayerSpawnInfo();
        ArrayList arrayList = Lists.newArrayList((Iterable)clientboundLoginPacket.levels());
        Collections.shuffle(arrayList);
        this.levels = Sets.newLinkedHashSet((Iterable)arrayList);
        ResourceKey resourceKey = commonPlayerSpawnInfo.dimension();
        Holder holder = commonPlayerSpawnInfo.dimensionType();
        this.serverChunkRadius = clientboundLoginPacket.chunkRadius();
        this.serverSimulationDistance = clientboundLoginPacket.simulationDistance();
        boolean bl = commonPlayerSpawnInfo.isDebug();
        boolean bl2 = commonPlayerSpawnInfo.isFlat();
        int n = commonPlayerSpawnInfo.seaLevel();
        this.levelData = clientLevelData = new ClientLevel.ClientLevelData(Difficulty.NORMAL, clientboundLoginPacket.hardcore(), bl2);
        this.onGameJoin2(clientboundLoginPacket, null);
        this.level = new ClientLevel(this, clientLevelData, (ResourceKey<Level>)resourceKey, (Holder<DimensionType>)holder, this.serverChunkRadius, this.serverSimulationDistance, this.minecraft.levelExtractor, bl, commonPlayerSpawnInfo.seed(), n);
        this.minecraft.setLevel(this.level);
        if (this.minecraft.player == null) {
            this.minecraft.player = this.minecraft.gameMode.createPlayer(this.level, new StatsCounter(), new ClientRecipeBook());
            this.minecraft.player.setYRot(-180.0f);
            if (this.minecraft.getSingleplayerServer() != null) {
                this.minecraft.getSingleplayerServer().setUUID(this.minecraft.player.getUUID());
            }
        }
        this.setClientLoaded(false);
        this.debugSubscriber.clear();
        this.minecraft.levelExtractor.debugRenderer.refreshRendererList();
        this.minecraft.player.resetPos();
        this.minecraft.player.setId(clientboundLoginPacket.playerId());
        this.level.addEntity((Entity)((Object)this.minecraft.player));
        this.minecraft.player.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer(this.minecraft.player);
        this.minecraft.setCameraEntity((Entity)((Object)this.minecraft.player));
        this.startWaitingForNewLevel(this.minecraft.player, this.level, LevelLoadingScreen.Reason.OTHER);
        this.minecraft.player.setReducedDebugInfo(clientboundLoginPacket.reducedDebugInfo());
        this.minecraft.player.setShowDeathScreen(clientboundLoginPacket.showDeathScreen());
        this.minecraft.player.setDoLimitedCrafting(clientboundLoginPacket.doLimitedCrafting());
        this.minecraft.player.setLastDeathLocation(commonPlayerSpawnInfo.lastDeathLocation());
        this.minecraft.player.setPortalCooldown(commonPlayerSpawnInfo.portalCooldown());
        this.minecraft.gameMode.setLocalMode(commonPlayerSpawnInfo.gameType(), commonPlayerSpawnInfo.previousGameType());
        this.minecraft.options.setServerRenderDistance(clientboundLoginPacket.chunkRadius());
        this.chatSession = null;
        this.signedMessageEncoder = SignedMessageChain.Encoder.UNSIGNED;
        this.nextChatIndex = 0;
        this.lastSeenMessages = new LastSeenMessagesTracker(20);
        this.messageSignatureCache = MessageSignatureCache.createDefault();
        this.onlineMode = clientboundLoginPacket.onlineMode();
        if (clientboundLoginPacket.onlineMode()) {
            this.prepareKeyPair();
        }
        this.telemetryManager.onPlayerInfoReceived(commonPlayerSpawnInfo.gameType(), clientboundLoginPacket.hardcore());
        this.minecraft.quickPlayLog().log(this.minecraft);
        this.serverEnforcesSecureChat = clientboundLoginPacket.enforcesSecureChat();
        if (this.serverData != null && !this.seenInsecureChatWarning && !this.enforcesSecureChat()) {
            SystemToast systemToast = new SystemToast(SystemToast.SystemToastId.UNSECURE_SERVER_WARNING, UNSECURE_SERVER_TOAST_TITLE, UNSERURE_SERVER_TOAST);
            this.minecraft.gui.toastManager().addToast((Toast)systemToast);
            this.seenInsecureChatWarning = true;
        }
        this.onHandleServerPlayReady(clientboundLoginPacket, null);
        this.onGameJoin(clientboundLoginPacket, null);
        CancellableEvent event = new CancellableEvent(false);
        HookBridge.K();
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void handleLevelChunkWithLight(ClientboundLevelChunkWithLightPacket clientboundLevelChunkWithLightPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundLevelChunkWithLightPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        int n = clientboundLevelChunkWithLightPacket.getX();
        int n2 = clientboundLevelChunkWithLightPacket.getZ();
        this.updateLevelChunk(n, n2, clientboundLevelChunkWithLightPacket.getChunkData());
        ClientboundLightUpdatePacketData clientboundLightUpdatePacketData = clientboundLevelChunkWithLightPacket.getLightData();
        this.level.queueLightUpdate(() -> {
            this.applyLightData(n, n2, clientboundLightUpdatePacketData, false);
            LevelChunk levelChunk = this.level.getChunkSource().getChunk(n, n2, false);
            if (levelChunk != null) {
                this.enableChunkLight(levelChunk, n, n2);
            }
        });
        CancellableEvent event = new CancellableEvent(false);
        YD yD = new YD((Rq)FI.z((Packet)clientboundLevelChunkWithLightPacket, (PacketListener)((PacketListener)this)));
        yD.R();
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void handleRespawn(ClientboundRespawnPacket clientboundRespawnPacket) {
        Object object;
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundRespawnPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        CommonPlayerSpawnInfo commonPlayerSpawnInfo = clientboundRespawnPacket.commonPlayerSpawnInfo();
        ResourceKey resourceKey = commonPlayerSpawnInfo.dimension();
        Holder holder = commonPlayerSpawnInfo.dimensionType();
        LocalPlayer localPlayer = this.minecraft.player;
        ResourceKey resourceKey2 = localPlayer.level().dimension();
        boolean bl = resourceKey != resourceKey2;
        LevelLoadingScreen.Reason reason = this.determineLevelLoadingReason(localPlayer.isDeadOrDying(), (ResourceKey<Level>)resourceKey, (ResourceKey<Level>)resourceKey2);
        if (bl) {
            ClientLevel.ClientLevelData clientLevelData;
            object = this.level.getAllMapData();
            boolean bl2 = commonPlayerSpawnInfo.isDebug();
            boolean bl3 = commonPlayerSpawnInfo.isFlat();
            int n = commonPlayerSpawnInfo.seaLevel();
            this.levelData = clientLevelData = new ClientLevel.ClientLevelData(this.levelData.getDifficulty(), this.levelData.isHardcore(), bl3);
            this.onPlayerRespawn(clientboundRespawnPacket, null);
            this.level = new ClientLevel(this, clientLevelData, (ResourceKey<Level>)resourceKey, (Holder<DimensionType>)holder, this.serverChunkRadius, this.serverSimulationDistance, this.minecraft.levelExtractor, bl2, commonPlayerSpawnInfo.seed(), n);
            this.level.addMapData((Map<MapId, MapItemSavedData>)object);
            this.minecraft.setLevel(this.level);
            this.debugSubscriber.dropLevel();
        }
        this.minecraft.setCameraEntity(null);
        if (localPlayer.hasContainerOpen()) {
            localPlayer.closeContainer();
        }
        object = clientboundRespawnPacket.shouldKeep((byte)2) ? this.minecraft.gameMode.createPlayer(this.level, localPlayer.getStats(), localPlayer.getRecipeBook(), localPlayer.getLastSentInput(), localPlayer.isSprinting()) : this.minecraft.gameMode.createPlayer(this.level, localPlayer.getStats(), localPlayer.getRecipeBook());
        this.setClientLoaded(false);
        this.startWaitingForNewLevel((LocalPlayer)((Object)object), this.level, reason);
        object.setId(localPlayer.getId());
        Map<MapId, MapItemSavedData> map = object;
        Minecraft minecraft = this.minecraft;
        Operation operation = objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.Minecraft, net.minecraft.client.player.LocalPlayer]");
            ((Minecraft)((Object)((Object)objectArray[0]))).player = (LocalPlayer)((Object)((Object)objectArray[1]));
            return null;
        };
        LocalRefImpl localRefImpl = new LocalRefImpl();
        localRefImpl.init((Object)localPlayer);
        this.bridge245(minecraft, (LocalPlayer)((Object)map), operation, clientboundRespawnPacket, (LocalRef)localRefImpl);
        localPlayer = (LocalPlayer)((Object)localRefImpl.dispose());
        if (bl) {
            this.minecraft.getMusicManager().stopPlaying();
        }
        this.minecraft.setCameraEntity((Entity)object);
        if (clientboundRespawnPacket.shouldKeep((byte)2)) {
            List list = localPlayer.getEntityData().getNonDefaultValues();
            if (list != null) {
                object.getEntityData().assignValues(list);
            }
            object.setDeltaMovement(localPlayer.getDeltaMovement());
            object.setYRot(localPlayer.getYRot());
            object.setXRot(localPlayer.getXRot());
        } else {
            ((LocalPlayer)((Object)object)).resetPos();
            object.setYRot(-180.0f);
        }
        if (clientboundRespawnPacket.shouldKeep((byte)1)) {
            object.getAttributes().assignAllValues(localPlayer.getAttributes());
        } else {
            object.getAttributes().assignBaseValues(localPlayer.getAttributes());
        }
        this.level.addEntity((Entity)object);
        ((LocalPlayer)((Object)object)).input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer((Player)((Object)object));
        ((LocalPlayer)((Object)object)).setReducedDebugInfo(localPlayer.isReducedDebugInfo());
        ((LocalPlayer)((Object)object)).setShowDeathScreen(localPlayer.shouldShowDeathScreen());
        ((Player)((Object)object)).setLastDeathLocation(commonPlayerSpawnInfo.lastDeathLocation());
        object.setPortalCooldown(commonPlayerSpawnInfo.portalCooldown());
        ((LocalPlayer)((Object)object)).portalEffectIntensity = localPlayer.portalEffectIntensity;
        ((LocalPlayer)((Object)object)).oPortalEffectIntensity = localPlayer.oPortalEffectIntensity;
        if (this.minecraft.gui.screen() instanceof DeathScreen || this.minecraft.gui.screen() instanceof DeathScreen.TitleConfirmScreen) {
            this.minecraft.gui.setScreen(null);
        }
        this.minecraft.gameMode.setLocalMode(commonPlayerSpawnInfo.gameType(), commonPlayerSpawnInfo.previousGameType());
    }

    
    public void handleForgetLevelChunk(ClientboundForgetLevelChunkPacket clientboundForgetLevelChunkPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundForgetLevelChunkPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.level.getChunkSource().drop(clientboundForgetLevelChunkPacket.pos());
        this.debugSubscriber.dropChunk(clientboundForgetLevelChunkPacket.pos());
        this.queueLightRemoval(clientboundForgetLevelChunkPacket);
        this.onChunkUnloadPacket(clientboundForgetLevelChunkPacket, null);
    }

    
    public void handleUpdateRecipes(ClientboundUpdateRecipesPacket clientboundUpdateRecipesPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundUpdateRecipesPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        ClientRecipeContainer clientRecipeContainer = new ClientRecipeContainer(clientboundUpdateRecipesPacket.itemSets(), clientboundUpdateRecipesPacket.stonecutterRecipes());
        ClientPacketListener clientPacketListener = this;
        this.wrapCopyPreviousRecipes(clientPacketListener, clientRecipeContainer, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.multiplayer.ClientPacketListener, net.minecraft.client.multiplayer.ClientRecipeContainer]");
            ((ClientPacketListener)objectArray[0]).recipes = (ClientRecipeContainer)objectArray[1];
            return null;
        });
    }

    
    public void handleCommands(ClientboundCommandsPacket clientboundCommandsPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundCommandsPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        this.onSetLastReceivedCommandsPacket(clientboundCommandsPacket, null);
        this.commands = new CommandDispatcher(clientboundCommandsPacket.getRoot(CommandBuildContext.simple((HolderLookup.Provider)this.registryAccess, (FeatureFlagSet)this.enabledFeatures), COMMAND_NODE_BUILDER));
        this.onOnCommandTree(clientboundCommandsPacket, null);
    }

    
    public void handleContainerContent(ClientboundContainerSetContentPacket clientboundContainerSetContentPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundContainerSetContentPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        LocalPlayer localPlayer = this.minecraft.player;
        if (clientboundContainerSetContentPacket.containerId() == 0) {
            localPlayer.inventoryMenu.initializeContents(clientboundContainerSetContentPacket.stateId(), clientboundContainerSetContentPacket.items(), clientboundContainerSetContentPacket.carriedItem());
        } else if (clientboundContainerSetContentPacket.containerId() == localPlayer.containerMenu.containerId) {
            localPlayer.containerMenu.initializeContents(clientboundContainerSetContentPacket.stateId(), clientboundContainerSetContentPacket.items(), clientboundContainerSetContentPacket.carriedItem());
        }
        CancellableEvent event = new CancellableEvent(false);
        Yc yc = new Yc();
        yc.R();
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void handleUpdateTags(ClientboundUpdateTagsPacket clientboundUpdateTagsPacket) {
        PacketUtils.ensureRunningOnSameThread((Packet)clientboundUpdateTagsPacket, (PacketListener)this, (PacketProcessor)this.minecraft.packetProcessor());
        ArrayList arrayList = new ArrayList(clientboundUpdateTagsPacket.getTags().size());
        clientboundUpdateTagsPacket.getTags().forEach((resourceKey, networkPayload) -> arrayList.add(this.updateTags((ResourceKey)resourceKey, (TagNetworkSerialization.NetworkPayload)networkPayload)));
        if (!this.connection.isMemoryConnection()) {
            arrayList.forEach(Registry.PendingTags::apply);
        }
        this.onInvokeTagsLoaded(clientboundUpdateTagsPacket, null);
        this.fuelValues = FuelValues.vanillaBurnTimes((HolderLookup.Provider)this.registryAccess, (FeatureFlagSet)this.enabledFeatures);
        List list = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
        this.searchTrees.updateCreativeTags(list);
    }

    
    private void applyLightData(int n, int n2, ClientboundLightUpdatePacketData clientboundLightUpdatePacketData, boolean bl) {
        LevelLightEngine levelLightEngine = this.level.getChunkSource().getLightEngine();
        BitSet bitSet = clientboundLightUpdatePacketData.getSkyYMask();
        BitSet bitSet2 = clientboundLightUpdatePacketData.getEmptySkyYMask();
        Iterator<byte[]> iterator = clientboundLightUpdatePacketData.getSkyUpdates().iterator();
        this.readSectionList(n, n2, levelLightEngine, LightLayer.SKY, bitSet, bitSet2, iterator, bl);
        BitSet bitSet3 = clientboundLightUpdatePacketData.getBlockYMask();
        BitSet bitSet4 = clientboundLightUpdatePacketData.getEmptyBlockYMask();
        Iterator<byte[]> iterator2 = clientboundLightUpdatePacketData.getBlockUpdates().iterator();
        this.readSectionList(n, n2, levelLightEngine, LightLayer.BLOCK, bitSet3, bitSet4, iterator2, bl);
        levelLightEngine.setLightEnabled(new ChunkPos(n, n2), true);
        this.onLightDataReceived(n, n2, clientboundLightUpdatePacketData, bl, null);
    }

    
    public void clearLevel() {
        this.onClearLevel(null);
        this.clearCacheSlots();
        this.level = null;
        this.levelLoadTracker = null;
    }

}
