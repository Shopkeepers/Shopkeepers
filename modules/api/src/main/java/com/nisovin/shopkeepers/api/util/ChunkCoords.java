package com.nisovin.shopkeepers.api.util;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.google.common.base.Preconditions;
import com.nisovin.shopkeepers.api.internal.ApiInternals;
import com.nisovin.shopkeepers.api.internal.util.Unsafe;

/**
 * Stores positional information about a chunk, i.e. its world name and coordinates.
 * <p>
 * Instances are immutable and can be created via the static factory methods, such as
 * {@link #of(String, int, int)}. Two {@link ChunkCoords} are equal if they have the same world name
 * and chunk coordinates.
 */
public interface ChunkCoords {

	/**
	 * Converts a block coordinate to a chunk coordinate.
	 * 
	 * @param blockCoord
	 *            the block coordinate
	 * @return the chunk coordinate
	 */
	public static int fromBlock(int blockCoord) {
		return blockCoord >> 4;
	}

	/**
	 * Checks if the given {@link Location locations} are located inside the same chunk.
	 * <p>
	 * This returns <code>false</code> if either of the given locations is <code>null</code>.
	 * 
	 * @param location1
	 *            the first location
	 * @param location2
	 *            the second location
	 * @return <code>true</code> if both locations are located within the same chunk
	 */
	public static boolean isSameChunk(@Nullable Location location1, @Nullable Location location2) {
		return ApiInternals.getInstance().isSameChunk(location1, location2);
	}

	/**
	 * Checks if the chunk at the given {@link Location} is loaded.
	 * <p>
	 * This returns <code>false</code> if the given location is <code>null</code>.
	 * 
	 * @param location
	 *            the location
	 * @return <code>true</code> if the chunk is loaded
	 */
	public static boolean isChunkLoaded(@Nullable Location location) {
		return ApiInternals.getInstance().isChunkLoaded(location);
	}

	/**
	 * Gets a {@link ChunkCoords} for the specified block location.
	 * 
	 * @param worldName
	 *            the world name, not <code>null</code> or empty
	 * @param blockX
	 *            the block's x coordinate
	 * @param blockZ
	 *            the block's z coordinate
	 * @return the ChunkCoords
	 */
	public static ChunkCoords fromBlock(String worldName, int blockX, int blockZ) {
		return of(worldName, fromBlock(blockX), fromBlock(blockZ));
	}

	/**
	 * Creates a new {@link ChunkCoords}.
	 * 
	 * @param worldName
	 *            the world name, not <code>null</code> or empty
	 * @param chunkX
	 *            the chunk's x coordinate
	 * @param chunkZ
	 *            the chunk's z coordinate
	 * @return the ChunkCoords
	 */
	public static ChunkCoords of(String worldName, int chunkX, int chunkZ) {
		return ApiInternals.getInstance().createChunkCoords(worldName, chunkX, chunkZ);
	}

	/**
	 * Creates a new {@link ChunkCoords}.
	 * 
	 * @param chunk
	 *            the chunk, not <code>null</code>
	 * @return the ChunkCoords
	 */
	public static ChunkCoords of(Chunk chunk) {
		return ApiInternals.getInstance().createChunkCoords(
				chunk.getWorld().getName(),
				chunk.getX(),
				chunk.getZ()
		);
	}

	/**
	 * Creates a new {@link ChunkCoords}.
	 * <p>
	 * The given {@link Location} is expected to provide a {@link World}.
	 * 
	 * @param location
	 *            the location, not <code>null</code>
	 * @return the ChunkCoords
	 */
	public static ChunkCoords of(Location location) {
		Preconditions.checkNotNull(location, "location is null");
		World world = location.getWorld(); // Throws an exception if the world is no longer loaded
		Preconditions.checkNotNull(world, "location's world is null");
		return fromBlock(
				Unsafe.assertNonNull(world).getName(),
				location.getBlockX(),
				location.getBlockZ()
		);
	}

	/**
	 * Creates a new {@link ChunkCoords}.
	 * 
	 * @param block
	 *            the block, not <code>null</code>
	 * @return the ChunkCoords
	 */
	public static ChunkCoords of(Block block) {
		return ApiInternals.getInstance().createChunkCoords(
				block.getWorld().getName(),
				fromBlock(block.getX()),
				fromBlock(block.getZ())
		);
	}

	/**
	 * Gets the chunk's world name.
	 * 
	 * @return the chunk's world name, not <code>null</code> or empty
	 */
	public String getWorldName();

	/**
	 * Gets the chunk's x-coordinate
	 * 
	 * @return the chunk's x-coordinate
	 */
	public int getChunkX();

	/**
	 * Gets the chunk's z-coordinate
	 * 
	 * @return the chunk's z-coordinate
	 */
	public int getChunkZ();

	/**
	 * Gets the {@link World} this {@link ChunkCoords} is located in, or <code>null</code> if the
	 * world is not loaded.
	 * 
	 * @return the world, or <code>null</code> if it is not loaded
	 */
	public @Nullable World getWorld();

	/**
	 * Checks if the chunk is loaded.
	 * 
	 * @return <code>true</code> if loaded
	 */
	public boolean isChunkLoaded();

	/**
	 * Gets the {@link Chunk} if it is loaded.
	 * 
	 * @return the chunk if it is loaded, or <code>null</code>
	 */
	public @Nullable Chunk getChunk();

	/**
	 * Checks if this {@link ChunkCoords} matches the specified world name and chunk coordinates.
	 * 
	 * @param worldName
	 *            the world name
	 * @param chunkX
	 *            the chunk's X-coordinate
	 * @param chunkZ
	 *            the chunk's z-coordinate
	 * @return <code>true</code> if the world name and chunk coordinates match
	 */
	public boolean matches(@Nullable String worldName, int chunkX, int chunkZ);

	/**
	 * Checks if this {@link ChunkCoords} matches the given {@link Chunk}.
	 * 
	 * @param chunk
	 *            the chunk
	 * @return <code>true</code> if the world name and chunk coordinates match
	 */
	public boolean matches(@Nullable Chunk chunk);
}
