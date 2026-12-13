package dev.lasm.foodcraft.block;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Tracks recent feast diners per dimension/position to reward multiplayer communal dining.
 */
public final class FeastGatheringTracker {
    private static final long GATHERING_WINDOW_TICKS = 600L; // 30 seconds
    private static final double GATHERING_RADIUS_SQR = 36.0; // 6 blocks
    private static final int MAX_COMPANION_STACKS = 3;

    private static final Map<ResourceKey<Level>, Map<BlockPos, Map<UUID, Long>>> RECORDS = new ConcurrentHashMap<>();

    private FeastGatheringTracker() {}

    public static int countNearbyDiners(Level level, BlockPos pos, Player diner) {
        if (level.isClientSide) {
            return 0;
        }
        Map<BlockPos, Map<UUID, Long>> dimMap = RECORDS.get(level.dimension());
        if (dimMap == null || dimMap.isEmpty()) {
            return 0;
        }
        long now = level.getGameTime();
        long cutoff = now - GATHERING_WINDOW_TICKS;
        java.util.Set<UUID> companions = new java.util.HashSet<>();

        Iterator<Map.Entry<BlockPos, Map<UUID, Long>>> posIt = dimMap.entrySet().iterator();
        while (posIt.hasNext()) {
            Map.Entry<BlockPos, Map<UUID, Long>> entry = posIt.next();
            Map<UUID, Long> diners = entry.getValue();
            diners.entrySet().removeIf(e -> e.getValue() < cutoff);
            if (diners.isEmpty()) {
                posIt.remove();
                continue;
            }
            if (entry.getKey().distSqr(pos) <= GATHERING_RADIUS_SQR) {
                for (UUID id : diners.keySet()) {
                    if (!id.equals(diner.getUUID())) {
                        companions.add(id);
                    }
                }
            }
        }
        return Math.min(MAX_COMPANION_STACKS, companions.size());
    }

    public static void recordDiner(Level level, BlockPos pos, Player diner) {
        if (level.isClientSide) {
            return;
        }
        RECORDS
            .computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>())
            .computeIfAbsent(pos.immutable(), k -> new ConcurrentHashMap<>())
            .put(diner.getUUID(), level.getGameTime());
    }
}
