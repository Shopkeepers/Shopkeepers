package com.nisovin.shopkeepers.commands.arguments;

import java.util.UUID;

import org.checkerframework.checker.initialization.qual.UnknownInitialization;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.user.User;
import com.nisovin.shopkeepers.commands.util.UserArgumentUtils;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.CommandMessages;
import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.filter.ArgumentFilter;
import de.blablubbabc.commons.commands.arguments.ObjectByIdArgument;
import de.blablubbabc.commons.commands.arguments.ObjectIdArgument;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.Text;

/**
 * Determines a (potentially offline) user by the given UUID input.
 */
public class UserByUUIDArgument extends ObjectByIdArgument<UUID, User> {

	public UserByUUIDArgument(String name) {
		this(name, ArgumentFilter.acceptAny());
	}

	public UserByUUIDArgument(String name, ArgumentFilter<? super User> filter) {
		this(name, filter, UserUUIDArgument.DEFAULT_MINIMUM_COMPLETION_INPUT);
	}

	public UserByUUIDArgument(
			String name,
			ArgumentFilter<? super User> filter,
			int minimumCompletionInput
	) {
		super(name, filter, new IdArgumentArgs(minimumCompletionInput));
	}

	@Override
	protected ObjectIdArgument<UUID> createIdArgument(
			@UnknownInitialization UserByUUIDArgument this,
			String name,
			IdArgumentArgs args
	) {
		return new UserUUIDArgument(
				name,
				ArgumentFilter.acceptAny(),
				args.minimumCompletionInput
		) {
			@Override
			protected Iterable<? extends UUID> getCompletionSuggestions(
					CommandInput input,
					CommandContextView context,
					String idPrefix
			) {
				return UserByUUIDArgument.this.getCompletionSuggestions(
						input,
						context,
						minimumCompletionInput,
						idPrefix
				);
			}
		};
	}

	@Override
	protected Text getInvalidArgumentErrorMsgText() {
		return CommandMessages.commandPlayerArgumentInvalid;
	}

	@Override
	protected @Nullable User getObject(
			CommandInput input,
			CommandContextView context,
			UUID uuid
	) throws ArgumentParseException {
		return UserArgumentUtils.findUser(uuid);
	}

	@Override
	protected Iterable<? extends UUID> getCompletionSuggestions(
			CommandInput input,
			CommandContextView context,
			int minimumCompletionInput,
			String idPrefix
	) {
		return UserUUIDArgument.getDefaultCompletionSuggestions(
				input,
				context,
				minimumCompletionInput,
				idPrefix,
				filter
		);
	}
}
