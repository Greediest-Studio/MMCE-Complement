package net.edwin.mmcecomplement.attachment;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

import javax.annotation.Nullable;
import java.util.Iterator;

/** Chunks used by one hatch scan. Reads through these references cannot load a missing chunk. */
public final class LoadedHatchChunks implements Iterable<BlockPos> {
    private final Iterable<BlockPos> offsets;
    private final Long2ObjectOpenHashMap<Chunk> chunks = new Long2ObjectOpenHashMap<>();

    private LoadedHatchChunks(Iterable<BlockPos> offsets) {
        this.offsets = offsets;
    }

    @Override
    public Iterator<BlockPos> iterator() {
        return offsets.iterator();
    }

    @Nullable
    public static LoadedHatchChunks capture(IChunkProvider provider, BlockPos origin,
                                            Iterable<BlockPos> offsets) {
        LoadedHatchChunks result = new LoadedHatchChunks(offsets);
        for (BlockPos offset : offsets) {
            int x = (origin.getX() + offset.getX()) >> 4;
            int z = (origin.getZ() + offset.getZ()) >> 4;
            long key = ChunkPos.asLong(x, z);
            if (!result.chunks.containsKey(key)) {
                Chunk chunk = provider.getLoadedChunk(x, z);
                if (chunk == null) {
                    return null;
                }
                result.chunks.put(key, chunk);
            }
        }
        return result;
    }

    public Chunk at(BlockPos pos) {
        return chunks.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
    }

    @Nullable
    public static TileEntity existingTile(@Nullable Chunk chunk, BlockPos pos) {
        if (chunk == null) {
            return null;
        }
        TileEntity tile = chunk.getTileEntityMap().get(pos);
        return tile == null || tile.isInvalid() ? null : tile;
    }
}
