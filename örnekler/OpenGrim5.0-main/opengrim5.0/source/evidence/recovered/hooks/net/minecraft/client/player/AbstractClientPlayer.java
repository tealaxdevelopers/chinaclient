 
















package net.minecraft.client.player;

import a.Sl;
import a._P;
import a.cR;
import a.su;
import a.xx;
import b.b;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

public abstract class AbstractClientPlayer
extends Player
implements ClientAvatarEntity {
    private PlayerInfo playerInfo;
    private final boolean showExtraEars;
    private final ClientAvatarState clientAvatarState = new ClientAvatarState();

    public AbstractClientPlayer(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, gameProfile);
        this.showExtraEars = "deadmau5".equals(this.getGameProfile().name());
    }

    @Override
    public void tick() {
        this.clientAvatarState.tick(this.position(), this.getDeltaMovement());
        super.tick();
    }

    @Override
    public GameType gameMode() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo != null ? playerInfo.getGameMode() : null;
    }

    @Override
    public void aiStep() {
        this.updateBob();
        super.aiStep();
    }

    public boolean showExtraEars() {
        return this.showExtraEars;
    }

    public ClientAvatarState avatarState() {
        return this.clientAvatarState;
    }

    public Parrot.Variant getParrotVariantOnShoulder(boolean bl) {
        return (bl ? this.getShoulderParrotLeft() : this.getShoulderParrotRight()).orElse(null);
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.avatarState().resetBob();
    }

    protected void updateBob() {
        float f = !this.onGround() || this.isDeadOrDying() || this.isSwimming() ? 0.0f : Math.min(0.1f, (float)this.getDeltaMovement().horizontalDistance());
        this.avatarState().updateBob(f);
    }

    protected PlayerInfo getPlayerInfo() {
        if (this.playerInfo == null) {
            this.playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(this.getUUID());
        }
        return this.playerInfo;
    }

    public PlayerSkin getSkin() {
        AbstractClientPlayer abstractClientPlayer;
        Sl sl;
        PlayerInfo playerInfo = this.getPlayerInfo();
        PlayerSkin playerSkin = playerInfo == null ? DefaultPlayerSkin.get((UUID)this.getUUID()) : playerInfo.getSkin();
        b b2 = new b(true, (Object)playerSkin);
        xx xx2 = (xx)_P.H(xx.class);
        if (xx2 != null && xx2.L() && (sl = xx2.G(su.K((Player)(abstractClientPlayer = this)))) != null) {
            b2.d((Object)cR.J((Sl)sl, (PlayerSkin)((PlayerSkin)b2.b()), (UUID)abstractClientPlayer.getUUID()));
        }
        return b2.a() ? (PlayerSkin)b2.b() : playerSkin;
    }

    public float getFieldOfViewModifier(boolean bl, float f) {
        float f2;
        float f3;
        float f4 = 1.0f;
        if (this.getAbilities().flying) {
            f4 *= 1.1f;
        }
        if ((f3 = this.getAbilities().getWalkingSpeed()) != 0.0f) {
            f2 = (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) / f3;
            f4 *= (f2 + 1.0f) / 2.0f;
        }
        if (this.isUsingItem()) {
            if (this.getUseItem().is(Items.BOW)) {
                f2 = Math.min((float)this.getTicksUsingItem() / 20.0f, 1.0f);
                f4 *= 1.0f - Mth.square((float)f2) * 0.15f;
            } else if (bl && this.isScoping()) {
                return 0.1f;
            }
        }
        return Mth.lerp((float)f, (float)1.0f, (float)f4);
    }

    protected void addWalkedDistance(float f) {
        this.clientAvatarState.addWalkDistance(f);
    }
}
