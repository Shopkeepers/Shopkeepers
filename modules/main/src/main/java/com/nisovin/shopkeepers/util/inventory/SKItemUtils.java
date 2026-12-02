package com.nisovin.shopkeepers.util.inventory;

import java.util.List;
import java.util.function.Predicate;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.PolyNull;

import com.nisovin.shopkeepers.shopkeeper.SKTradingRecipe;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.CollectionUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Shopkeepers specific utility functions related to items.
 */
public final class SKItemUtils {

	/**
	 * Converts the given API {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack} to the
	 * library's {@link UnmodifiableItemStack}.
	 * 
	 * @param itemStack
	 *            the unmodifiable item stack, can be <code>null</code>
	 * @return the same unmodifiable item stack, or <code>null</code> if the given item stack is
	 *         <code>null</code>
	 */
	public static @PolyNull UnmodifiableItemStack asLib(
			com.nisovin.shopkeepers.api.util.@PolyNull UnmodifiableItemStack itemStack
	) {
		return (UnmodifiableItemStack) itemStack;
	}

	/**
	 * Converts the given API {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack} to the
	 * library's {@link UnmodifiableItemStack}.
	 * 
	 * @param itemStack
	 *            the unmodifiable item stack, not <code>null</code>
	 * @return the same unmodifiable item stack, not <code>null</code>
	 */
	public static UnmodifiableItemStack asLibNonNull(
			com.nisovin.shopkeepers.api.util.UnmodifiableItemStack itemStack
	) {
		return (UnmodifiableItemStack) itemStack;
	}

	/**
	 * Converts the given library {@link UnmodifiableItemStack} to the API's
	 * {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack}.
	 * 
	 * @param itemStack
	 *            the unmodifiable item stack, can be <code>null</code>
	 * @return the same unmodifiable item stack, or <code>null</code> if the given item stack is
	 *         <code>null</code>
	 */
	public static com.nisovin.shopkeepers.api.util.@PolyNull UnmodifiableItemStack asApi(
			@PolyNull UnmodifiableItemStack itemStack
	) {
		return (com.nisovin.shopkeepers.api.util.UnmodifiableItemStack) itemStack;
	}

	/**
	 * Converts the given library {@link UnmodifiableItemStack} to the API's
	 * {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack}.
	 * 
	 * @param itemStack
	 *            the unmodifiable item stack, not <code>null</code>
	 * @return the same unmodifiable item stack, not <code>null</code>
	 */
	public static com.nisovin.shopkeepers.api.util.UnmodifiableItemStack asApiNonNull(
			UnmodifiableItemStack itemStack
	) {
		return (com.nisovin.shopkeepers.api.util.UnmodifiableItemStack) itemStack;
	}

	/**
	 * Converts the given library {@link UnmodifiableItemStack} to the
	 * {@link SKUnmodifiableItemStack}, which implements both the library's and the API's
	 * {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack}.
	 * 
	 * @param itemStack
	 *            the unmodifiable item stack, can be <code>null</code>
	 * @return the same unmodifiable item stack, or <code>null</code> if the given item stack is
	 *         <code>null</code>
	 */
	public static @PolyNull SKUnmodifiableItemStack asSK(
			@PolyNull UnmodifiableItemStack itemStack
	) {
		return (SKUnmodifiableItemStack) itemStack;
	}

	/**
	 * Converts the given library {@link UnmodifiableItemStack} to the
	 * {@link SKUnmodifiableItemStack}, which implements both the library's and the API's
	 * {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack}.
	 * 
	 * @param itemStack
	 *            the unmodifiable item stack, not <code>null</code>
	 * @return the same unmodifiable item stack, not <code>null</code>
	 */
	public static SKUnmodifiableItemStack asSKNonNull(
			UnmodifiableItemStack itemStack
	) {
		return (SKUnmodifiableItemStack) itemStack;
	}

	// ITEM DATA

	// The display name and lore are expected to use Minecraft's color codes.
	public static ItemStack createItemStack(
			ItemData itemData,
			int amount,
			@Nullable String displayName,
			@ReadOnly @Nullable List<? extends String> lore
	) {
		Validate.notNull(itemData, "itemData is null");
		return ItemUtils.setDisplayNameAndLore(itemData.createItemStack(amount), displayName, lore);
	}

	public static boolean matchesData(
			@ReadOnly @Nullable ItemStack provided,
			@ReadOnly @Nullable ItemStack required
	) {
		return matchesData(provided, required, true); // Matching partial lists
	}

	// Same type and contains required data.
	// Same type and contains required data.
	public static boolean matchesData(
			@ReadOnly @Nullable ItemStack provided,
			@ReadOnly @Nullable ItemStack required,
			boolean matchPartialLists
	) {
		if (provided == required) return true;
		if (required == null) return true;
		if (provided == null) return false;
		// Compare item types:
		if (provided.getType() != required.getType()) return false;

		// Check if metadata is contained in item:
		return matchesData(
				ItemStackMetaTag.of(provided),
				ItemStackMetaTag.of(required),
				matchPartialLists
		);
	}

	public static boolean matchesData(
			@ReadOnly @Nullable ItemStack provided,
			Material requiredType,
			ItemStackMetaTag required,
			boolean matchPartialLists
	) {
		if (provided == null) return false;
		if (provided.getType() != requiredType) return false;
		if (required.isEmpty()) return true;
		return matchesData(ItemStackMetaTag.of(provided), required, matchPartialLists);
	}

	// Checks if the provided metadata contains the required metadata.
	// Similar to Minecraft's NBT predicate matching. Note: Unlike item comparisons during trading,
	// this matches component data partially.
	public static boolean matchesData(
			ItemStackMetaTag provided,
			ItemStackMetaTag required,
			boolean matchPartialLists
	) {
		return required.matches(provided, matchPartialLists);
	}

	/**
	 * Gets a {@link Predicate} that accepts {@link ItemStack ItemStacks} that
	 * {@link ItemData#matches(ItemStack) match} the given {@link ItemData}.
	 *
	 * @param itemData
	 *            the ItemData, not <code>null</code>
	 * @return the Predicate
	 */
	public static Predicate<@ReadOnly @Nullable ItemStack> matchingItems(ItemData itemData) {
		Validate.notNull(itemData, "itemData is null");
		return (itemStack) -> itemData.matches(itemStack);
	}

	/**
	 * Gets a {@link Predicate} that accepts {@link ItemUtils#isEmpty(ItemStack) non-empty}
	 * {@link ItemStack ItemStacks} that {@link ItemData#matches(ItemStack) match} any of the given
	 * {@link ItemData}.
	 *
	 * @param itemDataList
	 *            the list of ItemData, not <code>null</code> and does not contain <code>null</code>
	 * @return the Predicate
	 */
	public static Predicate<@ReadOnly @Nullable ItemStack> matchingItems(
			@ReadOnly List<? extends ItemData> itemDataList
	) {
		Validate.notNull(itemDataList, "itemDataList is null");
		assert !CollectionUtils.containsNull(itemDataList);
		return (itemStack) -> {
			if (ItemUtils.isEmpty(itemStack)) return false;
			for (ItemData itemData : itemDataList) {
				assert itemData != null;
				if (itemData.matches(itemStack)) {
					return true;
				} // Else: Continue.
			}
			return false;
		};
	}

	// MISC

	public static String getSimpleRecipeInfo(@Nullable SKTradingRecipe recipe) {
		if (recipe == null) {
			return "none";
		}

		var item1 = recipe.getItem1();
		var item2 = recipe.getItem2();
		var resultItem = recipe.getResultItem();

		StringBuilder sb = new StringBuilder();
		sb.append("[item1=").append(ItemUtils.getSimpleItemInfo(item1))
				.append(", item2=").append(ItemUtils.getSimpleItemInfo(item2))
				.append(", result=").append(ItemUtils.getSimpleItemInfo(resultItem))
				.append("]");
		return sb.toString();
	}

	private SKItemUtils() {
	}
}
