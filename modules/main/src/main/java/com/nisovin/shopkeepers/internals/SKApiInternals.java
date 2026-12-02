package com.nisovin.shopkeepers.internals;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.PolyNull;

import com.nisovin.shopkeepers.api.internal.ApiInternals;
import com.nisovin.shopkeepers.api.shopkeeper.offers.BookOffer;
import com.nisovin.shopkeepers.api.shopkeeper.offers.PriceOffer;
import com.nisovin.shopkeepers.api.shopkeeper.offers.TradeOffer;
import com.nisovin.shopkeepers.shopkeeper.SKShopkeeperSnapshot;
import com.nisovin.shopkeepers.shopkeeper.offers.SKBookOffer;
import com.nisovin.shopkeepers.shopkeeper.offers.SKPriceOffer;
import com.nisovin.shopkeepers.shopkeeper.offers.SKTradeOffer;
import com.nisovin.shopkeepers.util.bukkit.SKChunkCoords;
import com.nisovin.shopkeepers.util.inventory.SKItemUtils;
import com.nisovin.shopkeepers.util.inventory.SKUnmodifiableItemStack;

import de.blablubbabc.commons.util.bukkit.ChunkCoords;
import de.blablubbabc.commons.util.inventory.ItemUtils;

/**
 * Implementation of {@link ApiInternals}.
 */
public class SKApiInternals implements ApiInternals {

	public SKApiInternals() {
	}

	// FACTORIES

	@Override
	public com.nisovin.shopkeepers.api.util.@PolyNull UnmodifiableItemStack createUnmodifiableItemStack(
			@PolyNull ItemStack itemStack
	) {
		return SKUnmodifiableItemStack.of(itemStack);
	}

	@Override
	public PriceOffer createPriceOffer(ItemStack item, int price) {
		return new SKPriceOffer(item, price);
	}

	@Override
	public PriceOffer createPriceOffer(
			com.nisovin.shopkeepers.api.util.UnmodifiableItemStack item,
			int price
	) {
		return new SKPriceOffer(SKItemUtils.asLibNonNull(item), price);
	}

	@Override
	public TradeOffer createTradeOffer(
			ItemStack resultItem,
			ItemStack item1,
			@Nullable ItemStack item2
	) {
		return new SKTradeOffer(resultItem, item1, item2);
	}

	@Override
	public TradeOffer createTradeOffer(
			com.nisovin.shopkeepers.api.util.UnmodifiableItemStack resultItem,
			com.nisovin.shopkeepers.api.util.UnmodifiableItemStack item1,
			com.nisovin.shopkeepers.api.util.@Nullable UnmodifiableItemStack item2
	) {
		return new SKTradeOffer(
				SKItemUtils.asLibNonNull(resultItem),
				SKItemUtils.asLibNonNull(item1),
				SKItemUtils.asLib(item2)
		);
	}

	@Override
	public BookOffer createBookOffer(String bookTitle, int price) {
		return new SKBookOffer(bookTitle, price);
	}

	// CHUNK COORDINATES

	@Override
	public SKChunkCoords createChunkCoords(String worldName, int chunkX, int chunkZ) {
		return new SKChunkCoords(worldName, chunkX, chunkZ);
	}

	@Override
	public boolean isSameChunk(@Nullable Location location1, @Nullable Location location2) {
		return ChunkCoords.isSameChunk(location1, location2);
	}

	@Override
	public boolean isChunkLoaded(@Nullable Location location) {
		return ChunkCoords.isChunkLoaded(location);
	}

	// SHOPKEEPER SNAPSHOTS

	@Override
	public int getShopkeeperSnapshotMaxNameLength() {
		return SKShopkeeperSnapshot.MAX_NAME_LENGTH;
	}

	@Override
	public boolean isShopkeeperSnapshotNameValid(String name) {
		return SKShopkeeperSnapshot.isNameValid(name);
	}

	// UTILITIES

	@Override
	public boolean isEmpty(
			com.nisovin.shopkeepers.api.util.@Nullable UnmodifiableItemStack itemStack
	) {
		return ItemUtils.isEmpty(SKItemUtils.asLib(itemStack));
	}
}
