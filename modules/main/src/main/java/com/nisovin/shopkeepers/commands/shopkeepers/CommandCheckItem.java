package com.nisovin.shopkeepers.commands.shopkeepers;

import java.util.function.Predicate;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.compat.Compat;
import com.nisovin.shopkeepers.currency.Currencies;
import com.nisovin.shopkeepers.currency.Currency;
import com.nisovin.shopkeepers.shopcreation.ShopCreationItem;
import com.nisovin.shopkeepers.util.inventory.SKItemUtils;

import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.PlayerCommand;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.util.inventory.ItemUtils;

class CommandCheckItem extends PlayerCommand {

	CommandCheckItem() {
		super("checkitem");

		// Set permission:
		this.setPermission(ShopkeepersPlugin.DEBUG_PERMISSION);

		// Set description:
		this.setDescription(Text.of("Shows debugging information for the currently held items."));

		// Hidden debugging command:
		this.setHiddenInParentHelp(true);
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		assert (input.getSender() instanceof Player);
		Player player = (Player) input.getSender();

		ItemStack mainHandItem = player.getInventory().getItemInMainHand();
		ItemStack offHandItem = player.getInventory().getItemInOffHand();
		ShopCreationItem mainHandShopCreationItem = new ShopCreationItem(mainHandItem);
		ShopCreationItem offHandShopCreationItem = new ShopCreationItem(offHandItem);

		player.sendMessage(ChatColor.YELLOW + "Item in main hand / off hand:");
		player.sendMessage("- Similar to off-hand item: "
				+ toDisplayString(ItemUtils.isSimilar(mainHandItem, offHandItem)));
		player.sendMessage("- NBT matching off-hand item: "
				+ toDisplayString(SKItemUtils.matchesData(mainHandItem, offHandItem)));
		player.sendMessage("- Trade matching off-hand item: "
				+ toDisplayString(Compat.getProvider().matches(mainHandItem, offHandItem)));
		player.sendMessage("- Is shop creation item: "
				+ checkItems(mainHandShopCreationItem, offHandShopCreationItem, ShopCreationItem::isShopCreationItem));
		player.sendMessage("- Has shop type: "
				+ checkItems(mainHandShopCreationItem, offHandShopCreationItem, ShopCreationItem::hasShopType));
		player.sendMessage("- Has object type: "
				+ checkItems(mainHandShopCreationItem, offHandShopCreationItem, ShopCreationItem::hasObjectType));
		for (Currency currency : Currencies.getAll()) {
			player.sendMessage("- Is currency item '" + currency.getId() + "': "
					+ checkItems(mainHandItem, offHandItem, currency.getItemData()::matches));
		}
	}

	private static String checkItems(
			ItemStack mainHand,
			ItemStack offHand,
			Predicate<? super ItemStack> check
	) {
		return toDisplayString(check.test(mainHand)) + " / " + toDisplayString(check.test(offHand));
	}

	private static String checkItems(
			ShopCreationItem mainHand,
			ShopCreationItem offHand,
			Predicate<? super ShopCreationItem> check
	) {
		return toDisplayString(check.test(mainHand)) + " / " + toDisplayString(check.test(offHand));
	}

	private static String toDisplayString(boolean bool) {
		return bool ? "yes" : "no";
	}
}
