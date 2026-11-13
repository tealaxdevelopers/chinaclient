package me.itsmahir.traceware.api.managers;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.minecraft.VirtualBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VirtualBlockManager implements IMinecraft {
    
    private final Map<BlockPos, VirtualBlock> virtualBlocks = new ConcurrentHashMap<>();
    private int tickCounter = 0;

    public VirtualBlockManager() {
        TraceWare.EVENT_HANDLER.subscribe(this);
    }

    /**
     * Adds a virtual block to the prediction system
     * @param pos Position of the block
     * @param state BlockState to predict
     * @param ticksToLive How many ticks before this virtual block expires (default: 2)
     */
    public void addVirtualBlock(BlockPos pos, BlockState state, int ticksToLive) {
        virtualBlocks.put(pos, new VirtualBlock(pos, state, ticksToLive));
    }

    /**
     * Adds a virtual block with default 2 tick lifetime
     */
    public void addVirtualBlock(BlockPos pos, BlockState state) {
        addVirtualBlock(pos, state, 2);
    }

    /**
     * Gets the virtual block state at a position, or null if none exists
     */
    public BlockState getVirtualBlockState(BlockPos pos) {
        VirtualBlock virtualBlock = virtualBlocks.get(pos);
        if (virtualBlock == null) return null;
        
        // Check if expired
        if (virtualBlock.isExpired(System.currentTimeMillis(), tickCounter)) {
            virtualBlocks.remove(pos);
            return null;
        }
        
        return virtualBlock.getState();
    }

    /**
     * Checks if a position has a virtual block
     */
    public boolean hasVirtualBlock(BlockPos pos) {
        return virtualBlocks.containsKey(pos);
    }

    /**
     * Removes a virtual block at the given position
     */
    public void removeVirtualBlock(BlockPos pos) {
        virtualBlocks.remove(pos);
    }

    /**
     * Clears all virtual blocks
     */
    public void clear() {
        virtualBlocks.clear();
        tickCounter = 0;
    }

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) {
            clear();
            return;
        }

        tickCounter++;
        
        // Remove expired virtual blocks
        virtualBlocks.entrySet().removeIf(entry -> 
            entry.getValue().isExpired(System.currentTimeMillis(), tickCounter)
        );
    }
}
