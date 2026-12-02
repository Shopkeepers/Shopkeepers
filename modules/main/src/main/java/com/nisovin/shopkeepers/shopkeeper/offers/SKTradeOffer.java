package com.nisovin.shopkeepers.shopkeeper.offers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.offers.TradeOffer;
import com.nisovin.shopkeepers.debug.SKDebugOptions;
import com.nisovin.shopkeepers.items.ItemUpdates;
import com.nisovin.shopkeepers.shopkeeper.SKTradingRecipe;
import com.nisovin.shopkeepers.util.data.serialization.ItemStackSerializers;
import com.nisovin.shopkeepers.util.inventory.ItemMigration;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.annotations.ReadWrite;
import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.container.value.DataValue;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.property.validation.bukkit.ItemStackValidators;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.MissingDataException;
import de.blablubbabc.commons.data.serialization.java.DataContainerSerializers;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.CollectionUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

// Shares its implementation with SKTradingRecipe, but always reports to not be out of stock.
public class SKTradeOffer extends SKTradingRecipe implements TradeOffer {

	/**
	 * Creates a new {@link SKTradeOffer}.
	 * <p>
	 * The given item stacks are copied before they are stored by the trade offer.
	 * 
	 * @param resultItem
	 *            the result item, not empty
	 * @param item1
	 *            the first buy item, not empty
	 * @param item2
	 *            the second buy item, can be empty
	 */
	public SKTradeOffer(
			@ReadOnly ItemStack resultItem,
			@ReadOnly ItemStack item1,
			@ReadOnly @Nullable ItemStack item2
	) {
		super(resultItem, item1, item2);
	}

	/**
	 * Creates a new {@link SKTradeOffer}.
	 * <p>
	 * The given item stacks are assumed to be immutable and therefore not copied before they are
	 * stored by the trade offer.
	 * 
	 * @param resultItem
	 *            the result item, not empty
	 * @param item1
	 *            the first buy item, not empty
	 * @param item2
	 *            the second buy item, can be empty
	 */
	public SKTradeOffer(
			UnmodifiableItemStack resultItem,
			UnmodifiableItemStack item1,
			@Nullable UnmodifiableItemStack item2
	) {
		super(resultItem, item1, item2);
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("SKTradeOffer [resultItem=");
		builder.append(resultItem);
		builder.append(", item1=");
		builder.append(item1);
		builder.append(", item2=");
		builder.append(item2);
		builder.append("]");
		return builder.toString();
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}

	@Override
	public boolean equals(@Nullable Object obj) {
		if (this == obj) return true;
		if (!super.equals(obj)) return false;
		if (!(obj instanceof SKTradeOffer)) return false;
		return true;
	}

	// //////////
	// STATIC UTILITIES
	// //////////

	/**
	 * Creates a {@link SKTradingRecipe} based on the given trade offer.
	 * 
	 * @param offer
	 *            the trade offer
	 * @param outOfStock
	 *            whether to mark the trading recipe as being out of stock
	 * @return the trading recipe
	 */
	public static SKTradingRecipe toTradingRecipe(SKTradeOffer offer, boolean outOfStock) {
		// The items of the trade offer are immutable, so they do not need to be copied.
		return new SKTradingRecipe(
				offer.getResultItem(),
				offer.getItem1(),
				offer.getItem2(),
				outOfStock
		);
	}

	private static final Property<UnmodifiableItemStack> RESULT_ITEM = new BasicProperty<UnmodifiableItemStack>()
			.dataKeyAccessor("resultItem", ItemStackSerializers.UNMODIFIABLE)
			.validator(ItemStackValidators.Unmodifiable.NON_EMPTY)
			.build();
	private static final Property<UnmodifiableItemStack> ITEM1 = new BasicProperty<UnmodifiableItemStack>()
			.dataKeyAccessor("item1", ItemStackSerializers.UNMODIFIABLE)
			.validator(ItemStackValidators.Unmodifiable.NON_EMPTY)
			.build();
	private static final Property<@Nullable UnmodifiableItemStack> ITEM2 = new BasicProperty<@Nullable UnmodifiableItemStack>()
			.dataKeyAccessor("item2", ItemStackSerializers.UNMODIFIABLE)
			.validator(ItemStackValidators.Unmodifiable.NON_EMPTY)
			.nullable()
			.defaultValue(null)
			.build();

	/**
	 * A {@link DataSerializer} for values of type {@link TradeOffer}.
	 */
	public static final DataSerializer<SKTradeOffer> SERIALIZER = new DataSerializer<SKTradeOffer>() {
		@Override
		public @Nullable Object serialize(SKTradeOffer value) {
			Validate.notNull(value, "value is null");
			DataContainer offerData = DataContainer.create();
			// The items are assumed to be immutable.
			offerData.set(RESULT_ITEM, value.getResultItem());
			offerData.set(ITEM1, value.getItem1());
			offerData.set(ITEM2, value.getItem2()); // Can be null
			return offerData.serialize();
		}

		@Override
		public SKTradeOffer deserialize(Object data) throws InvalidDataException {
			DataContainer offerData = DataContainerSerializers.DEFAULT.deserialize(data);
			try {
				// The item stacks are assumed to be immutable and therefore do not need to be
				// copied.
				UnmodifiableItemStack resultItem = offerData.get(RESULT_ITEM);
				UnmodifiableItemStack item1 = offerData.get(ITEM1);
				UnmodifiableItemStack item2 = offerData.get(ITEM2); // Can be null
				return new SKTradeOffer(resultItem, item1, item2);
			} catch (MissingDataException e) {
				throw new InvalidDataException(e.getMessage(), e);
			}
		}
	};

	/**
	 * A {@link DataSerializer} for lists of {@link TradeOffer}s.
	 * <p>
	 * All contained elements are expected to not be <code>null</code>.
	 */
	public static final DataSerializer<List<? extends SKTradeOffer>> LIST_SERIALIZER = new DataSerializer<List<? extends SKTradeOffer>>() {
		@Override
		public @Nullable Object serialize(@ReadOnly List<? extends SKTradeOffer> value) {
			Validate.notNull(value, "value is null");
			DataContainer offerListData = DataContainer.create();
			int id = 1;
			for (SKTradeOffer offer : value) {
				Validate.notNull(offer, "list of offers contains null");
				offerListData.set(String.valueOf(id), SERIALIZER.serialize(offer));
				id++;
			}
			return offerListData.serialize();
		}

		@Override
		public List<? extends SKTradeOffer> deserialize(
				Object data
		) throws InvalidDataException {
			DataContainer offerListData = DataContainerSerializers.DEFAULT.deserialize(data);
			Set<? extends String> keys = offerListData.getKeys();
			List<SKTradeOffer> offers = new ArrayList<>(keys.size());
			for (String id : keys) {
				Object offerData = Unsafe.assertNonNull(offerListData.get(id));
				SKTradeOffer offer;
				try {
					offer = SERIALIZER.deserialize(offerData);
				} catch (InvalidDataException e) {
					throw new InvalidDataException(
							"Invalid trade offer " + id + ": " + e.getMessage(),
							e
					);
				}
				offers.add(offer);
			}
			return offers;
		}
	};

	public static void saveOffers(
			DataValue dataValue,
			@ReadOnly @Nullable List<? extends SKTradeOffer> offers
	) {
		Validate.notNull(dataValue, "dataValue is null");
		if (offers == null) {
			dataValue.clear();
			return;
		}

		Object offerListData = LIST_SERIALIZER.serialize(offers);
		dataValue.set(offerListData);
	}

	public static List<? extends SKTradeOffer> loadOffers(DataValue dataValue)
			throws InvalidDataException {
		Validate.notNull(dataValue, "dataValue is null");
		Object offerListData = dataValue.get();
		if (offerListData == null) {
			// No data. -> Return an empty list of offers.
			return Collections.emptyList();
		}
		return LIST_SERIALIZER.deserialize(offerListData);
	}

	// TODO Can be removed once all servers are expected to have updated to our new item stack
	// serialization format.
	// Returns true if the data has changed due to migrations.
	public static boolean migrateOffers(DataValue dataValue, String logPrefix)
			throws InvalidDataException {
		Validate.notNull(logPrefix, "logPrefix is null");
		List<? extends SKTradeOffer> offers = loadOffers(dataValue);
		List<? extends SKTradeOffer> migratedOffers = migrateItems(offers, logPrefix);
		if (offers == migratedOffers) {
			// No offers were migrated.
			return false;
		}

		// Write back the migrated offers:
		saveOffers(dataValue, migratedOffers);
		Log.debug(SKDebugOptions.ITEM_MIGRATIONS,
				() -> logPrefix + "Migrated items of trade offers.");
		return true;
	}

	// Note: Returns the same list instance if no items were migrated.
	private static List<? extends SKTradeOffer> migrateItems(
			@ReadOnly List<? extends SKTradeOffer> offers,
			String logPrefix
	) throws InvalidDataException {
		Validate.notNull(offers, "offers is null");
		assert !CollectionUtils.containsNull(offers);
		List<SKTradeOffer> migratedOffers = null;
		final int size = offers.size();
		for (int i = 0; i < size; ++i) {
			SKTradeOffer offer = offers.get(i);
			assert offer != null;

			boolean itemsMigrated = false;
			boolean migrationFailed = false;

			// These items are assumed to be immutable.
			UnmodifiableItemStack resultItem = offer.getResultItem();
			assert !ItemUtils.isEmpty(resultItem);
			UnmodifiableItemStack item1 = offer.getItem1();
			assert !ItemUtils.isEmpty(item1);
			@Nullable UnmodifiableItemStack item2 = offer.getItem2();

			@Nullable UnmodifiableItemStack migratedResultItem = ItemMigration.migrateItemStack(resultItem);
			if (!ItemUtils.isSimilar(resultItem, migratedResultItem)) {
				if (ItemUtils.isEmpty(migratedResultItem)) {
					migrationFailed = true;
				} else {
					resultItem = Unsafe.assertNonNull(migratedResultItem);
					itemsMigrated = true;
				}
			}
			@Nullable UnmodifiableItemStack migratedItem1 = ItemMigration.migrateItemStack(item1);
			if (!ItemUtils.isSimilar(item1, migratedItem1)) {
				if (ItemUtils.isEmpty(migratedItem1)) {
					migrationFailed = true;
				} else {
					item1 = Unsafe.assertNonNull(migratedItem1);
					itemsMigrated = true;
				}
			}
			@Nullable UnmodifiableItemStack migratedItem2 = ItemMigration.migrateItemStack(item2);
			if (!ItemUtils.isSimilar(item2, migratedItem2)) {
				if (ItemUtils.isEmpty(migratedItem2) && !ItemUtils.isEmpty(item2)) {
					migrationFailed = true;
				} else {
					item2 = migratedItem2;
					itemsMigrated = true;
				}
			}

			if (migrationFailed) {
				throw new InvalidDataException(
						"Item migration failed for trade offer " + (i + 1) + ": " + offer
				);
			}

			if (itemsMigrated) {
				// Lazily set up the list of migrated offers, and add the trades that were already
				// processed but did not require migrations:
				if (migratedOffers == null) {
					migratedOffers = new ArrayList<>(size);
					for (int j = 0; j < i; ++j) {
						SKTradeOffer oldOffer = offers.get(j);
						assert oldOffer != null;
						migratedOffers.add(oldOffer);
					}
				}

				// Add the migrated offer to the list of migrated offers:
				assert !ItemUtils.isEmpty(resultItem) && !ItemUtils.isEmpty(item1);
				migratedOffers.add(new SKTradeOffer(resultItem, item1, item2));
			} else if (migratedOffers != null) {
				// Add the previous offer, which did not require any migrations, to the list of
				// already migrated offers:
				migratedOffers.add(offer);
			}
		}
		return (migratedOffers == null) ? offers : migratedOffers;
	}

	// Note: Modifies the given list. Returns the number of items that were updated.
	public static int updateItems(@ReadWrite List<SKTradeOffer> offers, String logPrefix) {
		Validate.notNull(logPrefix, "logPrefix is null");
		Validate.notNull(offers, "offers is null");
		assert !CollectionUtils.containsNull(offers);

		int updatedItems = 0;

		final int size = offers.size();
		for (int i = 0; i < size; ++i) {
			SKTradeOffer offer = offers.get(i);
			assert offer != null;

			int offerItemsUpdated = 0;
			boolean updateFailed = false;

			// These items are assumed to be immutable.
			UnmodifiableItemStack resultItem = offer.getResultItem();
			assert !ItemUtils.isEmpty(resultItem);
			UnmodifiableItemStack item1 = offer.getItem1();
			assert !ItemUtils.isEmpty(item1);
			@Nullable UnmodifiableItemStack item2 = offer.getItem2();

			UnmodifiableItemStack updatedResultItem = ItemUpdates.updateItem(resultItem);
			if (updatedResultItem != resultItem) {
				assert updatedResultItem != null && !ItemUtils.isEmpty(updatedResultItem);
				if (ItemUtils.isEmpty(updatedResultItem)) {
					updateFailed = true;
				} else {
					resultItem = updatedResultItem;
					offerItemsUpdated += 1;
				}
			}
			UnmodifiableItemStack updatedItem1 = ItemUpdates.updateItem(item1);
			if (updatedItem1 != item1) {
				assert updatedItem1 != null && !ItemUtils.isEmpty(updatedItem1);
				if (ItemUtils.isEmpty(updatedItem1)) {
					updateFailed = true;
				} else {
					item1 = updatedItem1;
					offerItemsUpdated += 1;
				}
			}
			@Nullable UnmodifiableItemStack updatedItem2 = ItemUpdates.updateItem(item2);
			if (updatedItem2 != item2) {
				assert updatedItem2 != null && !ItemUtils.isEmpty(updatedItem2);
				if (ItemUtils.isEmpty(updatedItem2) && !ItemUtils.isEmpty(item2)) {
					updateFailed = true;
				} else {
					item2 = updatedItem2;
					offerItemsUpdated += 1;
				}
			}

			if (updateFailed) {
				Log.warning(logPrefix + "Item update failed for trade offer " + (i + 1) + ": "
						+ offer);
				continue;
			}

			if (offerItemsUpdated > 0) {
				Log.debug(SKDebugOptions.ITEM_UPDATES,
						logPrefix + "Updated item(s) for trade offer " + (i + 1));
				updatedItems += offerItemsUpdated;

				// Replace the offer using the updated items:
				assert !ItemUtils.isEmpty(resultItem) && !ItemUtils.isEmpty(item1);
				offers.set(i, new SKTradeOffer(resultItem, item1, item2));
			}
		}

		return updatedItems;
	}
}
