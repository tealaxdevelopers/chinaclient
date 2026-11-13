 
















package net.minecraft.client.player;

import a.BJ;
import a.JO;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public class ClientInput {
    public Input keyPresses = Input.EMPTY;
    public Vec2 moveVector = Vec2.ZERO;

    public void tick() {
    }

    public void makeJump() {
        this.keyPresses = new Input(this.keyPresses.forward(), this.keyPresses.backward(), this.keyPresses.left(), this.keyPresses.right(), true, this.keyPresses.shift(), this.keyPresses.sprint());
    }

    public boolean hasForwardImpulse() {
        boolean bl = this.moveVector.y > 1.0E-5f;
        JO jO = new JO(BJ.r, false);
        jO.R();
        return jO.O() ? Math.abs(this.moveVector.x) > 1.0E-5f || Math.abs(this.moveVector.y) > 1.0E-5f : bl;
    }

    public Vec2 getMoveVector() {
        return this.moveVector;
    }
}
