package com.nisovin.shopkeepers.util.bukkit;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.MerchantRecipe;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.shopkeeper.SKTradingRecipe;
import com.nisovin.shopkeepers.shopkeeper.TradingRecipeDraft;

import de.blablubbabc.commons.util.bukkit.MerchantUtils;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Shopkeepers specific utilities related to merchants and trading.
 */
public final class SKMerchantUtils {

	public static @Nullable SKTradingRecipe getActiveTradingRecipe(
			MerchantInventory merchantInventory
	) {
		MerchantRecipe merchantRecipe = merchantInventory.getSelectedRecipe();
		if (merchantRecipe == null) {
			return null;
		}

		return createTradingRecipe(merchantRecipe);
	}

	public static @Nullable SKTradingRecipe getSelectedTradingRecipe(
			MerchantInventory merchantInventory
	) {
		int selectedRecipeIndex = merchantInventory.getSelectedRecipeIndex();
		List<MerchantRecipe> merchantRecipes = merchantInventory.getMerchant().getRecipes();
		if (merchantRecipes.isEmpty()) {
			return null;
		}

		// The index is expected to be in valid bounds:
		MerchantRecipe merchantRecipe = merchantRecipes.get(selectedRecipeIndex);
		return createTradingRecipe(merchantRecipe);
	}

	public static SKTradingRecipe createTradingRecipe(MerchantRecipe merchantRecipe) {
		Validate.notNull(merchantRecipe, "merchantRecipe is null");
		// The returned ingredients are copies of the internal item stacks:
		List<ItemStack> ingredients = merchantRecipe.getIngredients();
		var item1 = UnmodifiableItemStack.ofNonNull(ingredients.get(0));
		UnmodifiableItemStack item2 = null;
		if (ingredients.size() > 1) {
			item2 = UnmodifiableItemStack.of(ItemUtils.getNullIfEmpty(ingredients.get(1)));
		}
		// The returned result item is not copied, so we copy it ourselves:
		var resultItem = UnmodifiableItemStack.ofNonNull(merchantRecipe.getResult().clone());
		return new SKTradingRecipe(resultItem, item1, item2);
	}

	public static TradingRecipeDraft createTradingRecipeDraft(MerchantRecipe merchantRecipe) {
		Validate.notNull(merchantRecipe, "merchantRecipe is null");
		// The returned ingredients are copies of the internal item stacks:
		List<ItemStack> ingredients = merchantRecipe.getIngredients();
		var item1 = UnmodifiableItemStack.ofNonNull(ingredients.get(0));
		UnmodifiableItemStack item2 = null;
		if (ingredients.size() > 1) {
			item2 = UnmodifiableItemStack.of(ItemUtils.getNullIfEmpty(ingredients.get(1)));
		}
		// The returned result item is not copied, so we copy it ourselves:
		var resultItem = UnmodifiableItemStack.ofNonNull(merchantRecipe.getResult().clone());
		return new TradingRecipeDraft(resultItem, item1, item2);
	}

	public static MerchantRecipe createMerchantRecipe(SKTradingRecipe recipe) {
		Validate.notNull(recipe, "recipe is null");
		MerchantRecipe merchantRecipe = createMerchantRecipe(
				recipe.getResultItem(),
				recipe.getItem1(),
				recipe.getItem2()
		);
		if (recipe.isOutOfStock()) {
			// If out of stock: Block the trade by setting 'max-uses' to 0. 'uses' is 0 by default.
			merchantRecipe.setMaxUses(0);
		}
		return merchantRecipe;
	}

	public static MerchantRecipe createMerchantRecipe(TradingRecipeDraft recipe) {
		Validate.notNull(recipe, "recipe is null");
		Validate.isTrue(recipe.isValid(), "recipe is not valid");
		return createMerchantRecipe(
				Unsafe.assertNonNull(recipe.getResultItem()),
				Unsafe.assertNonNull(recipe.getRecipeItem1()),
				recipe.getRecipeItem2()
		);
	}

	public static MerchantRecipe createMerchantRecipe(
			UnmodifiableItemStack resultItem,
			UnmodifiableItemStack buyItem1,
			@Nullable UnmodifiableItemStack buyItem2
	) {
		return MerchantUtils.createMerchantRecipe(resultItem, buyItem1, buyItem2);
	}

	public static List<TradingRecipeDraft> createTradingRecipeDrafts(
			List<? extends MerchantRecipe> merchantRecipes
	) {
		List<TradingRecipeDraft> tradingRecipeDrafts = new ArrayList<>(merchantRecipes.size());
		merchantRecipes.forEach(merchantRecipe -> {
			tradingRecipeDrafts.add(createTradingRecipeDraft(merchantRecipe));
		});
		return tradingRecipeDrafts;
	}

	public static List<MerchantRecipe> createMerchantRecipes(
			List<? extends SKTradingRecipe> recipes
	) {
		List<MerchantRecipe> merchantRecipes = new ArrayList<>(recipes.size());
		recipes.forEach(recipe -> {
			merchantRecipes.add(createMerchantRecipe(recipe));
		});
		return merchantRecipes;
	}

	private SKMerchantUtils() {
	}
}
