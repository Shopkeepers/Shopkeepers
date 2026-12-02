package com.nisovin.shopkeepers.commands.shopkeepers.snapshot;

import java.util.function.Supplier;

import org.bukkit.command.CommandSender;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.api.shopkeeper.ShopkeeperSnapshot;
import com.nisovin.shopkeepers.api.shopkeeper.player.PlayerShopkeeper;
import com.nisovin.shopkeepers.api.shopkeeper.player.members.DefaultPlayerShopAccessLevels;
import com.nisovin.shopkeepers.commands.arguments.ShopkeeperArgument;
import com.nisovin.shopkeepers.commands.arguments.ShopkeeperFilter;
import com.nisovin.shopkeepers.commands.arguments.TargetShopkeeperFallback;
import com.nisovin.shopkeepers.commands.util.ShopkeeperArgumentUtils.TargetShopkeeperFilter;
import com.nisovin.shopkeepers.config.Settings.DerivedSettings;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;
import com.nisovin.shopkeepers.shopkeeper.player.AbstractPlayerShopkeeper;
import com.nisovin.shopkeepers.ui.SKDefaultUITypes;

import de.blablubbabc.commons.commands.Command;
import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.arguments.StringArgument;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.util.TextHelpers;

class CommandSnapshotCreate extends Command {

	private static final String ARGUMENT_SHOPKEEPER = "shopkeeper";
	private static final String ARGUMENT_SNAPSHOT_NAME = "snapshot-name";

	CommandSnapshotCreate() {
		super("create");

		// Set permission:
		this.setPermission(ShopkeepersPlugin.SNAPSHOT_PERMISSION);

		// Set description:
		this.setDescription(Messages.commandDescriptionSnapshotCreate);

		// Arguments:
		this.addArgument(new TargetShopkeeperFallback(
				new ShopkeeperArgument(ARGUMENT_SHOPKEEPER,
						ShopkeeperFilter.withAccess(SKDefaultUITypes.EDITOR())),
				TargetShopkeeperFilter.ANY
		));
		// Snapshot names can consist of multiple words (i.e. contain spaces), but only when created
		// programmatically via the API. Via command, the snapshot name cannot contain spaces.
		this.addArgument(new StringArgument(ARGUMENT_SNAPSHOT_NAME));
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		CommandSender sender = input.getSender();
		AbstractShopkeeper shopkeeper = context.get(ARGUMENT_SHOPKEEPER);
		String snapshotName = context.get(ARGUMENT_SNAPSHOT_NAME);
		assert !snapshotName.isEmpty();

		// Check access:
		if (shopkeeper instanceof PlayerShopkeeper) {
			if (!((AbstractPlayerShopkeeper) shopkeeper).checkAccess(sender, DefaultPlayerShopAccessLevels.FULL(), false)) {
				return;
			}
		} else if (!shopkeeper.canEdit(sender, false)) {
			return;
		}

		if (snapshotName.length() > ShopkeeperSnapshot.getMaxNameLength()) {
			TextHelpers.sendMessage(sender, Messages.snapshotNameTooLong,
					"maxLength", ShopkeeperSnapshot.getMaxNameLength(),
					"name", snapshotName
			);
			return;
		}
		if (!ShopkeeperSnapshot.isNameValid(snapshotName)) {
			TextHelpers.sendMessage(sender, Messages.snapshotNameInvalid,
					"name", snapshotName
			);
			return;
		}

		if (shopkeeper.getSnapshot(snapshotName) != null) {
			TextHelpers.sendMessage(sender, Messages.snapshotNameAlreadyExists, "name", snapshotName);
			return;
		}

		ShopkeeperSnapshot snapshot = shopkeeper.createSnapshot(snapshotName);
		shopkeeper.addSnapshot(snapshot);
		shopkeeper.save();

		TextHelpers.sendMessage(sender, Messages.snapshotCreated,
				"name", snapshotName,
				"id", shopkeeper.getSnapshots().size(),
				"timestamp", (Supplier<?>) () -> DerivedSettings.dateTimeFormatter.format(
						snapshot.getTimestamp()
				)
		);
	}
}
