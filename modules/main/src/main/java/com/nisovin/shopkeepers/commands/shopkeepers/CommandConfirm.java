package com.nisovin.shopkeepers.commands.shopkeepers;

import com.nisovin.shopkeepers.commands.Confirmations;

import de.blablubbabc.commons.commands.Command;
import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.Text;

class CommandConfirm extends Command {

	private final Confirmations confirmations;

	CommandConfirm(Confirmations confirmations) {
		super("confirm");
		this.confirmations = confirmations;

		// Set description:
		this.setDescription(Text.of("Confirms a potentially dangerous action."));

		// Hidden command:
		this.setHiddenInParentHelp(true);
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		confirmations.handleConfirmation(input.getSender());
	}
}
