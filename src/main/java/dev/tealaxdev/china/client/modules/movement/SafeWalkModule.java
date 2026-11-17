/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.PlayerIsStayingOnGroundSurfaceEvent;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SafeWalkModule extends Module {
    private final Setting<Boolean> sneakSetting;
    private final Setting<Integer> delaySetting;
    private final ElapsedTimer edgeDelayTimer;

    public SafeWalkModule() {
        super("SafeWalk", "Helps not to fall from blocks if you're bad.", ModuleCategory.MOVEMENT, new String[0]);
        BooleanSetting sneak = new BooleanSetting("Sneak", false);
        sneak.markVisibilityDependency();
        sneakSetting = add(sneak);

        NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 1000);
        delay.withUnit("ms");
        delaySetting = add(delay.dependsOn(sneakSetting));
        edgeDelayTimer = new ElapsedTimer();
    }

    @Override
    public void onDisable() {
        if (sneakSetting.getValue()) ClientContext.inputOverrides.requestSneak(false);
    }

    @EventHandler
    private void onPlayerTick(LocalPlayerTickEvent event) {
        if (!sneakSetting.getValue()) return;


        BlockPos below = BlockPos.containing(ClientAccess.cnclientMinecraft.player.position().add(0.0, -0.1F, 0.0));
        BlockState block = ClientAccess.cnclientMinecraft.level.getBlockState(below);
        if (shouldSneakAtEdge(block, below)) {
            edgeDelayTimer.reset();
            ClientContext.inputOverrides.requestSneak(true);
        } else if (!edgeDelayTimer.hasElapsed((delaySetting.getValue()).longValue())) {
            ClientContext.inputOverrides.requestSneak(true);
        }
    }

    @EventHandler
    private void onGroundSurfaceQuery(PlayerIsStayingOnGroundSurfaceEvent event) {
        if (!ClientAccess.cnclientMinecraft.player.isSwimming()
                && !ClientAccess.cnclientMinecraft.player.isInLava()
                && !ClientAccess.cnclientMinecraft.player.isInWater()
                && !sneakSetting.getValue()) event.cancel();
    }

    private boolean shouldSneakAtEdge(BlockState block, BlockPos below) {
        return EntityUtils.hasCollisionBelow(ClientAccess.cnclientMinecraft.player)
                && !ClientAccess.cnclientMinecraft.player.isInWater()
                && !ClientAccess.cnclientMinecraft.player.isInLava()
                && isUnsupportedBlock(block, below);
    }

    private boolean isUnsupportedBlock(BlockState block, BlockPos below) {

        return block.is(Blocks.AIR) || block.getCollisionShape(ClientAccess.cnclientMinecraft.level, below).isEmpty();
    }
}
