package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.ChunkScorer;
import dev.rime.core.Module;
import dev.rime.core.Setting;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds loaded chunks with unusually many storage / spawner block entities (base heuristic, see ChunkScorer).
 * Scans the chunks around you every `interval` ticks, reports new hits in chat, and keeps a list for /rime chunks.
 * It can only see chunks the server has sent you, i.e. within your render distance.
 */
public final class SusChunks extends Module {
    public static final class Hit {
        public final int chunkX, chunkZ, score, storage;
        Hit(int chunkX, int chunkZ, int score, int storage) {
            this.chunkX = chunkX; this.chunkZ = chunkZ; this.score = score; this.storage = storage;
        }
        public int blockX() { return chunkX * 16 + 8; }
        public int blockZ() { return chunkZ * 16 + 8; }
    }

    private final Setting.Num minScore = add(new Setting.Num("minscore", 12, 1, 500));
    private final Setting.Num interval = add(new Setting.Num("interval", 40, 5, 400));
    private final Setting.Toggle notify = add(new Setting.Toggle("notify", true));

    private final Map<Long, Hit> hits = new HashMap<>();
    private ClientWorld lastWorld;
    private int ticks;

    public SusChunks() { super("SusChunks", Category.WORLD); }

    private static long key(int x, int z) { return ((long) x << 32) | (z & 0xFFFFFFFFL); }

    /** Hits sorted by distance from the given block position. */
    public List<Hit> hitsNear(int blockX, int blockZ) {
        List<Hit> out = new ArrayList<>(hits.values());
        out.sort((a, b) -> Long.compare(dist2(a, blockX, blockZ), dist2(b, blockX, blockZ)));
        return out;
    }

    private static long dist2(Hit h, int bx, int bz) {
        long dx = h.blockX() - bx, dz = h.blockZ() - bz;
        return dx * dx + dz * dz;
    }

    @Override protected void onEnable() { ticks = 0; }

    @Override protected void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = mc.world;
        ClientPlayerEntity me = mc.player;
        if (world == null || me == null) return;
        if (world != lastWorld) { hits.clear(); lastWorld = world; ticks = 0; }
        if (ticks-- > 0) return;
        ticks = interval.getInt();

        int radius = Math.max(2, Math.min(32, mc.options.getViewDistance().getValue()));
        int cx = me.getBlockPos().getX() >> 4;
        int cz = me.getBlockPos().getZ() >> 4;
        int threshold = minScore.getInt();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int x = cx + dx, z = cz + dz;
                WorldChunk chunk = world.getChunkManager().getWorldChunk(x, z);
                if (chunk == null) continue;

                Map<String, Integer> counts = new HashMap<>();
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    String path = Registries.BLOCK_ENTITY_TYPE.getId(be.getType()).getPath();
                    if (ChunkScorer.tracked(path)) counts.merge(path, 1, Integer::sum);
                }
                int score = ChunkScorer.score(counts);
                long k = key(x, z);
                if (score >= threshold) {
                    boolean fresh = !hits.containsKey(k);
                    Hit h = new Hit(x, z, score, ChunkScorer.storageCount(counts));
                    hits.put(k, h);
                    if (fresh && notify.get()) {
                        me.sendMessage(Text.literal("[Rime] sus chunk near " + h.blockX() + ", " + h.blockZ()
                                + "  score " + h.score + " (" + h.storage + " storage blocks)"), false);
                    }
                } else {
                    hits.remove(k);
                }
            }
        }
    }

    @Override protected void onDisable() { /* keep results so /rime chunks still works */ }
}
