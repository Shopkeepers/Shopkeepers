package com.nisovin.shopkeepers.util.inventory;

import java.util.List;
import java.util.function.Predicate;

import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.annotations.ReadWrite;
import de.blablubbabc.commons.util.inventory.InventoryUtils;

/**
 * Shopkeepers specific utility functions related to inventories.
 */
public final class SKInventoryUtils {

	// ITEM DATA

	/**
	 * Checks if the given contents contains at least the specified amount of items that
	 * {@link ItemData#matches(ItemStack) match} the given {@link ItemData}.
	 * 
	 * @param contents
	 *            the contents to search through, not <code>null</code>
	 * @param itemData
	 *            the item data to check for, not <code>null</code>
	 * @param amount
	 *            the amount of items to check for
	 * @return <code>true</code> if at least the specified amount of items was found
	 */
	public static boolean containsAtLeast(
			@ReadOnly @Nullable ItemStack @ReadOnly [] contents,
			ItemData itemData,
			int amount
	) {
		return InventoryUtils.containsAtLeast(contents, SKItemUtils.matchingItems(itemData), amount);
	}

	/**
	 * Checks if the given contents contains at least one item that
	 * {@link ItemData#matches(ItemStack) matches} the given {@link ItemData}.
	 * 
	 * @param contents
	 *            the contents to search through, not <code>null</code>
	 * @param itemData
	 *            the item data to check for, not <code>null</code>
	 * @return <code>true</code> if an item was found
	 */
	public static boolean contains(
			@ReadOnly @Nullable ItemStack @ReadOnly [] contents,
			ItemData itemData
	) {
		return containsAtLeast(contents, itemData, 1);
	}

	/**
	 * Checks if the given list of contents contains at least the specified amount of items that
	 * {@link ItemData#matches(ItemStack) match} the given {@link ItemData}.
	 * 
	 * @param contentsList
	 *            the list of contents to search through, not <code>null</code>
	 * @param itemData
	 *            the item data to check for, not <code>null</code>
	 * @param amount
	 *            the amount of items to check for
	 * @return <code>true</code> if at least the specified amount of items was found
	 */
	public static boolean containsAtLeast(
			@ReadOnly List<@ReadOnly @Nullable ItemStack @ReadOnly []> contentsList,
			ItemData itemData,
			int amount
	) {
		return InventoryUtils.containsAtLeast(
				contentsList,
				SKItemUtils.matchingItems(itemData),
				amount
		);
	}

	/**
	 * Checks if the given contents contains at least the specified amount of items that
	 * {@link ItemData#matches(ItemStack) match} the given {@link ItemData}.
	 * 
	 * @param contents
	 *            the contents to search through, not <code>null</code>
	 * @param itemData
	 *            the item data to check for, not <code>null</code>
	 * @param amount
	 *            the amount of items to check for
	 * @return <code>true</code> if at least the specified amount of items was found
	 */
	public static boolean containsAtLeast(
			Iterable<@ReadOnly ? extends @Nullable ItemStack> contents,
			ItemData itemData,
			int amount
	) {
		return InventoryUtils.containsAtLeast(contents, SKItemUtils.matchingItems(itemData), amount);
	}

	/**
	 * Checks if the given contents contains at least one item that
	 * {@link ItemData#matches(ItemStack) matches} the given {@link ItemData}.
	 * 
	 * @param contents
	 *            the contents to search through, not <code>null</code>
	 * @param itemData
	 *            the item data to check for, not <code>null</code>
	 * @return <code>true</code> if an item was found
	 */
	public static boolean contains(
			Iterable<@ReadOnly ? extends @Nullable ItemStack> contents,
			ItemData itemData
	) {
		return containsAtLeast(contents, itemData, 1);
	}

	/**
	 * Removes the specified amount of items that match the specified {@link ItemData} from the
	 * given contents.
	 * 
	 * @param contents
	 *            the contents to remove the items from, not <code>null</code>
	 * @param itemData
	 *            the item data to match, not <code>null</code>
	 * @param amount
	 *            the amount of matching items to remove
	 * @return the amount of items that could not be removed, or <code>0</code> if all items were
	 *         removed
	 * @see InventoryUtils#removeItems(ItemStack[], Predicate, int)
	 */
	public static int removeItems(
			@ReadOnly @Nullable ItemStack @ReadWrite [] contents,
			ItemData itemData,
			int amount
	) {
		return InventoryUtils.removeItems(contents, SKItemUtils.matchingItems(itemData), amount);
	}

	/**
	 * Removes the specified amount of items that {@link ItemData#matches(ItemStack) match} the
	 * given {@link ItemData} from the given list of contents.
	 * <p>
	 * Within each contents array, {@link InventoryUtils#removeItems(ItemStack[], Predicate, int)}
	 * is used.
	 * 
	 * @param contentsList
	 *            the list of contents, not <code>null</code>
	 * @param itemData
	 *            the item data to match, not <code>null</code>
	 * @param amount
	 *            the amount of matching items to remove
	 * @return the amount of items that could not be removed, or <code>0</code> if all items were
	 *         removed
	 */
	public static int removeItems(
			@ReadOnly List<@ReadOnly @Nullable ItemStack @ReadWrite []> contentsList,
			ItemData itemData,
			int amount
	) {
		return InventoryUtils.removeItems(
				contentsList,
				SKItemUtils.matchingItems(itemData),
				amount
		);
	}

	private SKInventoryUtils() {
	}
}
