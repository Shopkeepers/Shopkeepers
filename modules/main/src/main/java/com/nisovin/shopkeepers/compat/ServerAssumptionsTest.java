package com.nisovin.shopkeepers.compat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.tag.DamageTypeTags;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.config.Settings;
import com.nisovin.shopkeepers.util.inventory.ItemMigration;

import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.bukkit.ConfigUtils;
import de.blablubbabc.commons.util.bukkit.NamespacedKeyUtils;
import de.blablubbabc.commons.util.bukkit.TextUtils;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.java.TimeUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Tests some of this plugin's assumptions about the server's API implementation.
 * <p>
 * Any assumptions that turn out to be incorrect will cause the plugin to shut down to avoid any
 * damage that could be caused by the plugin not behaving as expected.
 * <p>
 * These tests should ideally be lightweight to not delay the server startup for too long.
 */
public class ServerAssumptionsTest {

	private static @Nullable Boolean result = null; // Null if the tests were not yet run

	/**
	 * Runs the server assumption tests.
	 * <p>
	 * The tests are only run once, during the initial plugin startup. Any subsequent invocations
	 * (e.g. during subsequent soft plugin reloads) return the result of the previous test
	 * execution.
	 * 
	 * @return <code>true</code> if the tests passed, <code>false</code> if one of the tests failed
	 */
	public static boolean run() {
		if (result != null) {
			Log.debug("Skipping already run server assumption tests.");
			return Unsafe.assertNonNull(result);
		}

		long startTime = System.nanoTime();
		Log.debug("Testing server assumptions ...");

		try {
			ServerAssumptionsTest test = new ServerAssumptionsTest();
			test.runAll();

			// Tests passed:
			result = true;
			double durationMillis = TimeUtils.convert(
					System.nanoTime() - startTime,
					TimeUnit.NANOSECONDS,
					TimeUnit.MILLISECONDS
			);
			Log.debug(() -> "Server assumption tests passed (" + TextUtils.format(durationMillis)
					+ " ms).");
		} catch (Exception e) {
			result = false;
			Log.severe("Server assumption test failed: " + e.getMessage());
		}
		return Unsafe.assertNonNull(result);
	}

	/**
	 * This exception is thrown when one of the tested server assumptions is detected to be
	 * incorrect.
	 */
	private static class ServerAssumptionFailedException extends Exception {

		private static final long serialVersionUID = 8174065546288633858L;

		/**
		 * Creates a new {@link ServerAssumptionFailedException}.
		 * 
		 * @param message
		 *            the exception message, not <code>null</code> or empty
		 */
		public ServerAssumptionFailedException(String message) {
			super(Validate.notEmpty(message, "message is null or empty"));
		}
	}

	private static void assumption(
			boolean expression,
			String errorMessage
	) throws ServerAssumptionFailedException {
		if (!expression) {
			throw new ServerAssumptionFailedException(errorMessage);
		}
	}

	private static void assumeIsSimilar(
			ItemStack expected,
			ItemStack actual,
			String errorMessage
	) throws ServerAssumptionFailedException {
		if (!expected.isSimilar(actual)) {
			String detailMessage = "";
			if (Settings.debug) {
				detailMessage = ": Expected [" + ConfigUtils.toConfigYaml("item", expected)
						+ "] got [" + ConfigUtils.toConfigYaml("item", actual) + "]";
			}

			throw new ServerAssumptionFailedException(errorMessage + detailMessage);
		}
	}

	private static void assumeEquals(
			ItemStack expected,
			ItemStack actual,
			String errorMessage
	) throws ServerAssumptionFailedException {
		if (!expected.equals(actual)) {
			String detailMessage = "";
			if (Settings.debug) {
				detailMessage = ": Expected [" + ConfigUtils.toConfigYaml("item", expected)
						+ "] got [" + ConfigUtils.toConfigYaml("item", actual) + "]";
			}

			throw new ServerAssumptionFailedException(errorMessage + detailMessage);
		}
	}

	private final ItemStack bukkitItemStack;
	private final ItemStack bukkitItemStack2;
	private final ItemStack craftItemStack;
	private final ItemStack craftItemStack2;

	private final ItemStack deserializedItemStack;
	private final ItemStack deserializedCraftItemStack;

	private ServerAssumptionsTest() {
		// Setup:
		this.bukkitItemStack = createComplexItemStack();
		this.bukkitItemStack2 = createComplexItemStack();

		this.craftItemStack = toCraftItemStackCopy(bukkitItemStack);
		this.craftItemStack2 = toCraftItemStackCopy(bukkitItemStack2);

		this.deserializedItemStack = deserialize(bukkitItemStack);
		this.deserializedCraftItemStack = toCraftItemStackCopy(deserializedItemStack);
	}

	// Same as TestItemStacks#createItemStackComplete()
	private static ItemStack createComplexItemStack() {
		ItemStack itemStack = new ItemStack(Material.DIAMOND_SWORD);
		// Note: SPIGOT-7571: Use Json-based display names and lore (e.g. via
		// ItemUtils#setDisplayNameAndLore) instead of ItemMeta#setDisplayName / #setLore.
		ItemUtils.setDisplayNameAndLore(
				itemStack,
				"{\"text\":\"Custom Name\",\"color\":\"red\"}",
				Arrays.asList("{\"text\":\"lore1\",\"color\":\"green\"}", "lore2")
		);
		ItemUtils.setItemName(itemStack, "{\"text\":\"Custom item name\",\"color\":\"red\"}");

		ItemMeta itemMeta = Unsafe.assertNonNull(itemStack.getItemMeta());
		itemMeta.setMaxStackSize(65);
		itemMeta.setRarity(ItemRarity.EPIC);
		itemMeta.setHideTooltip(true);

		var customModelData = itemMeta.getCustomModelDataComponent();
		var customModelDataFloats = new ArrayList<Float>();
		customModelDataFloats.add(1.0f);
		customModelData.setFloats(Unsafe.castNonNull(customModelDataFloats));
		itemMeta.setCustomModelDataComponent(customModelData);

		itemMeta.setDamageResistant(DamageTypeTags.IS_EXPLOSION);
		itemMeta.setUnbreakable(true);
		((Damageable) itemMeta).setDamage(2);
		((Damageable) itemMeta).setMaxDamage(10);
		((Repairable) itemMeta).setRepairCost(3);

		ToolComponent tool = itemMeta.getTool();
		tool.setDefaultMiningSpeed(1.5f);
		tool.setDamagePerBlock(2);
		tool.addRule(Material.STONE, 0.5f, true);
		itemMeta.setTool(tool);

		itemMeta.setEnchantmentGlintOverride(true);
		itemMeta.addEnchant(Enchantment.UNBREAKING, 1, true);
		itemMeta.addEnchant(Enchantment.SHARPNESS, 2, true);
		itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED,
				new AttributeModifier(
						NamespacedKeyUtils.create("some_plugin", "attack-speed-bonus"),
						2,
						Operation.ADD_NUMBER,
						EquipmentSlotGroup.HAND
				)
		);
		itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED,
				new AttributeModifier(
						NamespacedKeyUtils.create("some_plugin", "attack-speed-bonus-2"),
						0.5,
						Operation.MULTIPLY_SCALAR_1,
						EquipmentSlotGroup.OFFHAND
				)
		);
		itemMeta.addAttributeModifier(Attribute.MAX_HEALTH,
				new AttributeModifier(
						NamespacedKeyUtils.create("some_plugin", "max-health-bonus"),
						2,
						Operation.ADD_NUMBER,
						EquipmentSlotGroup.HAND
				)
		);
		itemMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

		FoodComponent food = itemMeta.getFood();
		food.setNutrition(2);
		food.setSaturation(2.5f);
		food.setCanAlwaysEat(true);
		itemMeta.setFood(food);

		// TODO Not available on Paper
		/*var consumable = itemMeta.getConsumable();
		consumable.setAnimation(Animation.EAT);
		consumable.setConsumeParticles(true);
		consumable.setConsumeSeconds(5.5f);
		consumable.setSound(Sound.ENTITY_PLAYER_BURP);
		// TODO Not sure how to create consumable effects via the API.
		itemMeta.setConsumable(consumable);*/

		// TODO SPIGOT-8104: Affects the shearing sound during deserialization, breaking the item
		// comparison.
		/*var equippable = itemMeta.getEquippable();
		equippable.setSlot(EquipmentSlot.HEAD);
		equippable.setEquipSound(Sound.ITEM_ARMOR_EQUIP_CHAIN);
		equippable.setModel(RegistryUtils.getKeyOrThrow(Material.DIAMOND_HELMET));
		equippable.setCameraOverlay(RegistryUtils.getKeyOrThrow(Material.CARVED_PUMPKIN));
		equippable.setAllowedEntities(EntityType.PLAYER);
		equippable.setDispensable(false);
		equippable.setSwappable(false);
		equippable.setDamageOnHurt(false);
		equippable.setEquipOnInteract(true);
		// TODO Added in 1.21.6
		// equippable.setCanBeSheared(true);
		// equippable.setShearingSound(Sound.ENTITY_SHEEP_SHEAR);
		itemMeta.setEquippable(equippable);*/

		var useCooldown = itemMeta.getUseCooldown();
		useCooldown.setCooldownSeconds(1.5f);
		useCooldown.setCooldownGroup(NamespacedKeyUtils.create("plugin", "cooldown"));
		itemMeta.setUseCooldown(useCooldown);

		itemMeta.setUseRemainder(new ItemStack(Material.BONE));

		itemMeta.setEnchantable(15);
		itemMeta.setTooltipStyle(NamespacedKeyUtils.create("plugin", "tooltip-style"));
		itemMeta.setItemModel(NamespacedKeyUtils.create("plugin", "item-model"));
		itemMeta.setGlider(true);

		// Note: This data ends up getting stored in an arbitrary order internally.
		PersistentDataContainer customTags = itemMeta.getPersistentDataContainer();
		customTags.set(
				NamespacedKeyUtils.create("some_plugin", "some-key"),
				PersistentDataType.STRING,
				"some value"
		);
		PersistentDataContainer customContainer = customTags.getAdapterContext().newPersistentDataContainer();
		customContainer.set(
				NamespacedKeyUtils.create("inner_plugin", "inner-key"),
				PersistentDataType.FLOAT,
				0.3F
		);
		customTags.set(
				NamespacedKeyUtils.create("some_plugin", "some-other-key"),
				PersistentDataType.TAG_CONTAINER,
				customContainer
		);
		itemStack.setItemMeta(itemMeta);
		return itemStack;
	}

	private static ItemStack toCraftItemStackCopy(ItemStack itemStack) {
		return ItemMigration.migrateNonNullItemStack(itemStack);
	}

	private static ItemStack deserialize(ItemStack itemStack) {
		String serialized = ConfigUtils.toConfigYaml("item", itemStack);
		ItemStack deserialized = ConfigUtils.fromConfigYaml(serialized, "item");
		return Validate.State.notNull(
				deserialized,
				() -> "Deserialized ItemStack is null! Original: " + itemStack
		);
	}

	// TESTS

	/**
	 * Runs all tests.
	 * 
	 * @throws ServerAssumptionFailedException
	 *             if one of the tests failed
	 */
	private void runAll() throws ServerAssumptionFailedException {
		this.testItemStackComparisons();
		this.testDeserializedItemStackComparisons();
		this.testInventoryItems();
	}

	private void testItemStackComparisons() throws ServerAssumptionFailedException {
		// Item stacks are similar to themselves:
		assumeIsSimilar(
				bukkitItemStack,
				bukkitItemStack,
				"Bukkit ItemStack#isSimilar(self)"
		);
		assumeIsSimilar(
				craftItemStack,
				craftItemStack,
				"CraftItemStack#isSimilar(self)"
		);

		// Item stacks are equal to themselves:
		assumeEquals(
				bukkitItemStack,
				bukkitItemStack,
				"Bukkit ItemStack#equals(self)"
		);
		assumeEquals(
				craftItemStack,
				craftItemStack,
				"CraftItemStack#equals(self)"
		);

		// Item stacks are similar to each other:
		assumeIsSimilar(
				bukkitItemStack,
				bukkitItemStack2,
				"Bukkit ItemStack#isSimilar(other Bukkit ItemStack)"
		);
		assumeIsSimilar(
				bukkitItemStack,
				craftItemStack,
				"Bukkit ItemStack#isSimilar(CraftItemStack)"
		);
		assumeIsSimilar(
				craftItemStack,
				craftItemStack2,
				"CraftItemStack#isSimilar(other CraftItemStack)"
		);
		assumeIsSimilar(
				craftItemStack,
				bukkitItemStack,
				"CraftItemStack#isSimilar(Bukkit ItemStack)"
		);

		// Item stacks are equal to each other:
		assumeEquals(
				bukkitItemStack,
				bukkitItemStack2,
				"Bukkit ItemStack#equals(other Bukkit ItemStack)"
		);
		assumeEquals(
				bukkitItemStack,
				craftItemStack,
				"Bukkit ItemStack#equals(CraftItemStack)"
		);
		assumeEquals(
				craftItemStack,
				craftItemStack2,
				"CraftItemStack#equals(other CraftItemStack)"
		);
		assumeEquals(
				craftItemStack,
				bukkitItemStack,
				"CraftItemStack#equals(Bukkit ItemStack)"
		);
	}

	private void testDeserializedItemStackComparisons() throws ServerAssumptionFailedException {
		// Item stacks are similar to deserialized item stack:
		assumeIsSimilar(
				bukkitItemStack,
				deserializedItemStack,
				"Bukkit ItemStack#isSimilar(Deserialized ItemStack)"
		);
		assumeIsSimilar(
				craftItemStack,
				deserializedItemStack,
				"CraftItemStack#isSimilar(Deserialized ItemStack)"
		);

		// Item stacks are similar to deserialized CraftItemStack:
		assumeIsSimilar(
				bukkitItemStack,
				deserializedCraftItemStack,
				"Bukkit ItemStack#isSimilar(Deserialized CraftItemStack)"
		);
		assumeIsSimilar(
				craftItemStack,
				deserializedCraftItemStack,
				"CraftItemStack#isSimilar(Deserialized CraftItemStack)"
		);

		// Deserialized item stack is similar to item stacks:
		assumeIsSimilar(
				deserializedItemStack,
				bukkitItemStack,
				"Deserialized ItemStack#isSimilar(Bukkit ItemStack)"
		);
		assumeIsSimilar(
				deserializedItemStack,
				craftItemStack,
				"Deserialized ItemStack#isSimilar(CraftItemStack)"
		);

		// Deserialized CraftItemStack is similar to item stacks:
		assumeIsSimilar(
				deserializedCraftItemStack,
				bukkitItemStack,
				"Deserialized CraftItemStack#isSimilar(Bukkit ItemStack)"
		);
		assumeIsSimilar(
				deserializedCraftItemStack,
				craftItemStack,
				"Deserialized CraftItemStack#isSimilar(CraftItemStack)"
		);
	}

	private void testInventoryItems() throws ServerAssumptionFailedException {
		Inventory inventory = Bukkit.createInventory(null, 9);
		ItemStack bukkitItemStack = new ItemStack(Material.STONE, 1);

		// Inventory#setItem copies the item stack:
		inventory.setItem(0, bukkitItemStack);
		bukkitItemStack.setAmount(2);
		ItemStack fromInventory = Unsafe.assertNonNull(inventory.getItem(0));
		assumption(
				fromInventory.getAmount() == 1,
				"Inventory#setItem did not copy the ItemStack!"
		);

		// Inventory#getItem returns a live wrapper of the underlying item stack:
		fromInventory.setAmount(3);
		ItemStack fromInventory2 = Unsafe.assertNonNull(inventory.getItem(0));
		assumption(
				fromInventory2.getAmount() == 3,
				"Inventory#getItem did not return a live wrapper of the inventory's ItemStack!"
		);
	}
}
