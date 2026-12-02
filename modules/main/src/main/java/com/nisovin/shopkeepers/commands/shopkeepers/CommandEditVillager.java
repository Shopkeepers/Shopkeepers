package com.nisovin.shopkeepers.commands.shopkeepers;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.commands.arguments.EntityFilter;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.ui.villager.editor.VillagerEditorViewProvider;

import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.PlayerCommand;
import de.blablubbabc.commons.commands.arguments.EntityArgument;
import de.blablubbabc.commons.commands.arguments.TargetEntityFallback;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.ui.UISessionManager;
import de.blablubbabc.commons.util.bukkit.PermissionUtils;

/**
 * Opens the villager editor for the targeted (regular) villager or wandering trader.
 */
class CommandEditVillager extends PlayerCommand {

	private static final String ARGUMENT_VILLAGER = "villager";

	CommandEditVillager() {
		super("editVillager");

		// Permission gets checked by testPermission and when opening the editor.

		// Set description:
		this.setDescription(Messages.commandDescriptionEditVillager);

		// Arguments:
		this.addArgument(new TargetEntityFallback(
				new EntityArgument(ARGUMENT_VILLAGER, EntityFilter.VILLAGER),
				EntityFilter.VILLAGER_TARGET
		));
	}

	@Override
	public boolean testPermission(CommandSender sender) {
		if (!super.testPermission(sender)) return false;
		return PermissionUtils.hasPermission(sender, ShopkeepersPlugin.EDIT_VILLAGERS_PERMISSION)
				|| PermissionUtils.hasPermission(sender, ShopkeepersPlugin.EDIT_WANDERING_TRADERS_PERMISSION);
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		assert (input.getSender() instanceof Player);
		Player player = (Player) input.getSender();

		AbstractVillager villager = context.get(ARGUMENT_VILLAGER);

		// Open the villager editor:
		var viewProvider = new VillagerEditorViewProvider(villager);
		UISessionManager.getInstance().requestUI(viewProvider, player);
	}
}
