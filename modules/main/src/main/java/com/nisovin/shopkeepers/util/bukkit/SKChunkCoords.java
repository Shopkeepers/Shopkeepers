package com.nisovin.shopkeepers.util.bukkit;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.checkerframework.checker.nullness.qual.PolyNull;

import de.blablubbabc.commons.util.bukkit.ChunkCoords;

/**
 * Immutable {@link ChunkCoords} that also implement the
 * {@link com.nisovin.shopkeepers.api.util.ChunkCoords} of the Shopkeepers API.
 * <p>
 * All chunk coordinates exposed to the API are instances of this class. The conversion methods
 * {@link #asSK(com.nisovin.shopkeepers.api.util.ChunkCoords)} and
 * {@link #asSKNonNull(com.nisovin.shopkeepers.api.util.ChunkCoords)} can therefore be used to pass
 * chunk coordinates from the API to the library.
 */
public class SKChunkCoords extends ChunkCoords
		implements com.nisovin.shopkeepers.api.util.ChunkCoords {

	/**
	 * Gets a {@link SKChunkCoords} for the specified block location.
	 * 
	 * @param worldName
	 *            the world name, not <code>null</code> or empty
	 * @param blockX
	 *            the block's x coordinate
	 * @param blockZ
	 *            the block's z coordinate
	 * @return the chunk coordinates
	 */
	public static SKChunkCoords fromBlock(String worldName, int blockX, int blockZ) {
		return new SKChunkCoords(worldName, fromBlock(blockX), fromBlock(blockZ));
	}

	/**
	 * Converts the given API {@link com.nisovin.shopkeepers.api.util.ChunkCoords} to the
	 * {@link SKChunkCoords}.
	 * 
	 * @param chunkCoords
	 *            the chunk coordinates, can be <code>null</code>
	 * @return the same chunk coordinates, or <code>null</code> if the given chunk coordinates are
	 *         <code>null</code>
	 */
	public static @PolyNull SKChunkCoords asSK(
			com.nisovin.shopkeepers.api.util.@PolyNull ChunkCoords chunkCoords
	) {
		return (SKChunkCoords) chunkCoords;
	}

	/**
	 * Converts the given API {@link com.nisovin.shopkeepers.api.util.ChunkCoords} to the
	 * {@link SKChunkCoords}.
	 * 
	 * @param chunkCoords
	 *            the chunk coordinates, not <code>null</code>
	 * @return the same chunk coordinates, not <code>null</code>
	 */
	public static SKChunkCoords asSKNonNull(
			com.nisovin.shopkeepers.api.util.ChunkCoords chunkCoords
	) {
		return (SKChunkCoords) chunkCoords;
	}

	/**
	 * Creates a new {@link SKChunkCoords}.
	 * 
	 * @param worldName
	 *            the world name, not <code>null</code> or empty
	 * @param chunkX
	 *            the chunk's x coordinate
	 * @param chunkZ
	 *            the chunk's z coordinate
	 */
	public SKChunkCoords(String worldName, int chunkX, int chunkZ) {
		super(worldName, chunkX, chunkZ);
	}

	/**
	 * Creates a new {@link SKChunkCoords}.
	 * 
	 * @param chunk
	 *            the chunk, not <code>null</code>
	 */
	public SKChunkCoords(Chunk chunk) {
		super(chunk);
	}

	/**
	 * Creates a new {@link SKChunkCoords}.
	 * 
	 * @param chunkCoords
	 *            the chunk coordinates to copy, not <code>null</code>
	 */
	public SKChunkCoords(ChunkCoords chunkCoords) {
		super(chunkCoords);
	}

	/**
	 * Creates a new {@link SKChunkCoords}.
	 * <p>
	 * The given {@link Location} is expected to provide a world.
	 * 
	 * @param location
	 *            the location, not <code>null</code>
	 */
	public SKChunkCoords(Location location) {
		super(location);
	}

	/**
	 * Creates a new {@link SKChunkCoords}.
	 * 
	 * @param block
	 *            the block, not <code>null</code>
	 */
	public SKChunkCoords(Block block) {
		super(block);
	}
}
