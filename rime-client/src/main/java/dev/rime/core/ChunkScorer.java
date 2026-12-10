package dev.rime.core;

import java.util.HashMap;
import java.util.Map;

/**
 * Heuristic "sus chunk" score from the block entities found in one chunk.
 * Weights are my own heuristic and UNCALIBRATED: tune them against chunks you know are bases.
 * Keys are block entity type ids without namespace, e.g. "chest" (registry path of minecraft:chest).
 */
public final class ChunkScorer {
    private static final Map<String, Integer> WEIGHTS = new HashMap<>();
    static {
        WEIGHTS.put("chest", 1);
        WEIGHTS.put("trapped_chest", 1);
        WEIGHTS.put("barrel", 1);
        WEIGHTS.put("shulker_box", 3);
        WEIGHTS.put("ender_chest", 2);
        WEIGHTS.put("furnace", 1);
        WEIGHTS.put("blast_furnace", 1);
        WEIGHTS.put("smoker", 1);
        WEIGHTS.put("hopper", 2);
        WEIGHTS.put("dispenser", 2);
        WEIGHTS.put("dropper", 2);
        WEIGHTS.put("mob_spawner", 4);
    }

    private ChunkScorer() {}

    public static boolean tracked(String typePath) { return WEIGHTS.containsKey(typePath); }

    public static int score(Map<String, Integer> counts) {
        long total = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            Integer w = WEIGHTS.get(e.getKey());
            if (w != null && e.getValue() != null && e.getValue() > 0) total += (long) w * e.getValue();
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    public static int storageCount(Map<String, Integer> counts) {
        int n = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (WEIGHTS.containsKey(e.getKey()) && e.getValue() != null && e.getValue() > 0) n += e.getValue();
        }
        return n;
    }
}
