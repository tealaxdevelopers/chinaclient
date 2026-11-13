 
















package net.minecraft.client.player;

import a.F7;
import a.YC;
import a.YV;
import a.tS;
import a.yt;
import net.minecraft.client.Options;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public class KeyboardInput
extends ClientInput {
    private final Options options;

    public KeyboardInput(Options options) {
        this.options = options;
    }

    @Override
    public void tick() {
        Input input = new Input(this.options.keyUp.isDown(), this.options.keyDown.isDown(), this.options.keyLeft.isDown(), this.options.keyRight.isDown(), this.options.keyJump.isDown(), this.options.keyShift.isDown(), this.options.keySprint.isDown());
        boolean bl = input.forward();
        boolean bl2 = input.backward();
        boolean bl3 = input.left();
        boolean bl4 = input.right();
        boolean bl5 = input.jump();
        boolean bl6 = input.shift();
        boolean bl7 = input.sprint();
        YV yV = new YV(new tS(bl, bl2, bl3, bl4), bl5, bl6, bl7);
        yV.R();
        tS tS2 = yV.y();
        if (tS2 != null) {
            bl = tS2.H();
            bl2 = tS2.g();
            bl3 = tS2.s();
            bl4 = tS2.u();
            bl5 = yV.L();
            bl6 = yV.O();
            bl7 = yV.H();
        }
        float f = yt.i((boolean)bl, (boolean)bl2);
        float f2 = yt.i((boolean)bl3, (boolean)bl4);
        float[] fArray = F7.E((float)f, (float)f2);
        f = fArray[0];
        f2 = fArray[1];
        yt.Q((tS)tS2);
        YC yC = new YC(new tS(bl, bl2, bl3, bl4), new tS(f > 0.0f, f < 0.0f, f2 > 0.0f, f2 < 0.0f), bl5, bl6, bl7);
        yC.R();
        tS tS3 = yC.U();
        this.keyPresses = new Input(tS3.H(), tS3.g(), tS3.s(), tS3.u(), yC.L(), yC.E(), yC.t());
        float f3 = KeyboardInput.calculateImpulse(this.keyPresses.forward(), this.keyPresses.backward());
        float f4 = KeyboardInput.calculateImpulse(this.keyPresses.left(), this.keyPresses.right());
        this.moveVector = new Vec2(f4, f3).normalized();
    }

    private static float calculateImpulse(boolean bl, boolean bl2) {
        if (bl == bl2) {
            return 0.0f;
        }
        return bl ? 1.0f : -1.0f;
    }
}
