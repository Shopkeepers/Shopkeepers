package com.nisovin.shopkeepers.debug;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import de.blablubbabc.commons.debug.DebugOptions;

/**
 * The Shopkeepers specific debug options.
 * <p>
 * Registered as additional {@link DebugOptions}.
 */
public final class SKDebugOptions {

	private static final Set<String> ALL_OPTIONS = new LinkedHashSet<>();
	private static final Set<? extends String> ALL_OPTIONS_VIEW
			= Collections.unmodifiableSet(ALL_OPTIONS);

	/**
	 * Enables debugging output related to shopkeeper activation.
	 */
	public static final String SHOPKEEPER_ACTIVATION = add("shopkeeper-activation");

	/**
	 * Enables debug output related to shopkeeper ticking activities that may be considered
	 * non-exceptional, and might occur regularly and therefore cause debug spam otherwise.
	 * <p>
	 * This includes, for example, the activity of teleporting shopkeepers back into place, or
	 * updating a shopkeeper's location when a mobile shopkeeper NPC moved around.
	 */
	public static final String REGULAR_TICK_ACTIVITIES = add("regular-tick-activities");

	/**
	 * Visualizes the ticking activities of shopkeepers in-game.
	 */
	public static final String VISUALIZE_SHOPKEEPER_TICKS = add("visualize-shopkeeper-ticks");

	/**
	 * Logs information when updating stored player names, such as of shop owners or shop members.
	 */
	public static final String PLAYER_NAME_UPDATES = add("player-name-updates");

	// TODO Remove this once all servers are expected to have updated to our new item stack
	// serialization. Logging item migrations during item stack serialization would be quite spammy,
	// occur frequently during server updates, and not provide context information about the
	// involved shopkeeper or trade.
	/**
	 * Logs whenever a shopkeeper performs item migrations (e.g. for trading offers).
	 */
	public static final String ITEM_MIGRATIONS = add("item-migrations");

	/**
	 * Logs whenever items are updated via the UpdateItemEvent.
	 */
	public static final String ITEM_UPDATES = add("item-updates");

	/**
	 * Logs detailed item information for the selected trade and the items in the input slots
	 * whenever a player clicks an empty trading result slot.
	 */
	public static final String EMPTY_TRADES = add("empty-trades");

	/**
	 * Logs additional debug output whenever a shopkeeper's data is marked as 'dirty'.
	 */
	public static final String SHOPKEEPER_DIRTY = add("shopkeeper-dirty");

	private static String add(String debugOption) {
		ALL_OPTIONS.add(debugOption);
		return debugOption;
	}

	public static Set<? extends String> getAll() {
		return ALL_OPTIONS_VIEW;
	}

	private SKDebugOptions() {
	}
}
