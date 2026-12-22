package com.nisovin.shopkeepers.shopkeeper.player;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.SKShopkeepersPlugin;
import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.api.events.ShopkeeperAddedEvent;
import com.nisovin.shopkeepers.api.events.ShopkeeperRemoveEvent;
import com.nisovin.shopkeepers.api.shopkeeper.ShopCreationData;
import com.nisovin.shopkeepers.api.shopkeeper.ShopkeeperCreateException;
import com.nisovin.shopkeepers.api.shopkeeper.container.DefaultShopContainerTypes;
import com.nisovin.shopkeepers.api.shopkeeper.container.ShopContainer;
import com.nisovin.shopkeepers.api.shopkeeper.container.ShopContainerType;
import com.nisovin.shopkeepers.api.shopkeeper.player.PlayerShopCreationData;
import com.nisovin.shopkeepers.api.shopkeeper.player.PlayerShopkeeper;
import com.nisovin.shopkeepers.api.shopkeeper.player.members.DefaultPlayerShopAccessLevels;
import com.nisovin.shopkeepers.api.shopkeeper.player.members.PlayerShopAccessLevel;
import com.nisovin.shopkeepers.api.shopkeeper.player.members.PlayerShopMember;
import com.nisovin.shopkeepers.api.user.User;
import com.nisovin.shopkeepers.config.Settings;
import com.nisovin.shopkeepers.config.Settings.DerivedSettings;
import com.nisovin.shopkeepers.container.SKShopContainer;
import com.nisovin.shopkeepers.currency.Currencies;
import com.nisovin.shopkeepers.currency.Currency;
import com.nisovin.shopkeepers.currency.CurrencyInventoryUtils;
import com.nisovin.shopkeepers.debug.SKDebugOptions;
import com.nisovin.shopkeepers.items.ItemUpdates;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.naming.ShopkeeperNaming;
import com.nisovin.shopkeepers.playershops.expiration.ShopExpirationNotifications;
import com.nisovin.shopkeepers.shopcreation.ShopCreationItem;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;
import com.nisovin.shopkeepers.shopkeeper.SKTradingRecipe;
import com.nisovin.shopkeepers.shopkeeper.ShopkeeperData;
import com.nisovin.shopkeepers.shopkeeper.migration.Migration;
import com.nisovin.shopkeepers.shopkeeper.migration.MigrationPhase;
import com.nisovin.shopkeepers.shopkeeper.migration.ShopkeeperDataMigrator;
import com.nisovin.shopkeepers.shopkeeper.player.members.SKPlayerShopMember;
import com.nisovin.shopkeepers.ui.SKDefaultUITypes;
import com.nisovin.shopkeepers.ui.containers.PlayerShopContainersEditorViewProvider;
import com.nisovin.shopkeepers.ui.members.PlayerShopMembersEditorViewProvider;
import com.nisovin.shopkeepers.user.SKUser;
import com.nisovin.shopkeepers.util.bukkit.SKTextUtils;
import com.nisovin.shopkeepers.util.data.serialization.ItemStackSerializers;
import com.nisovin.shopkeepers.util.inventory.ItemMigration;
import com.nisovin.shopkeepers.util.inventory.SKItemUtils;
import com.nisovin.shopkeepers.util.inventory.SKUnmodifiableItemStack;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.annotations.ReadWrite;
import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.property.validation.bukkit.ItemStackValidators;
import de.blablubbabc.commons.data.property.validation.java.StringValidators;
import de.blablubbabc.commons.data.serialization.DataAccessor;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.BooleanSerializers;
import de.blablubbabc.commons.data.serialization.java.InstantSerializers;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.data.serialization.java.StringSerializers;
import de.blablubbabc.commons.data.serialization.java.UUIDSerializers;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.ui.UISessionManager;
import de.blablubbabc.commons.util.bukkit.BlockLocation;
import de.blablubbabc.commons.util.bukkit.LocationUtils;
import de.blablubbabc.commons.util.bukkit.PermissionUtils;
import de.blablubbabc.commons.util.inventory.InventoryUtils;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.CollectionUtils;
import de.blablubbabc.commons.util.java.CyclicCounter;
import de.blablubbabc.commons.util.java.RateLimiter;
import de.blablubbabc.commons.util.java.StringUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

public abstract class AbstractPlayerShopkeeper
		extends AbstractShopkeeper implements PlayerShopkeeper {

	static {
		// Register shopkeeper data migrations:
		// TODO Can be removed once all servers are expected to have updated to our new item stack
		// serialization format.
		ShopkeeperDataMigrator.registerMigration(new Migration(
				"hire-cost-item",
				MigrationPhase.ofShopkeeperClass(AbstractPlayerShopkeeper.class)
		) {
			@Override
			public boolean migrate(
					ShopkeeperData shopkeeperData,
					String logPrefix
			) throws InvalidDataException {
				@Nullable UnmodifiableItemStack hireCost = shopkeeperData.get(HIRE_COST_ITEM);
				if (hireCost == null) return false; // Nothing to migrate
				assert !ItemUtils.isEmpty(hireCost);

				boolean itemMigrated = false;
				@Nullable UnmodifiableItemStack migratedHireCost = ItemMigration.migrateItemStack(hireCost);
				if (!ItemUtils.isSimilar(hireCost, migratedHireCost)) {
					if (ItemUtils.isEmpty(migratedHireCost)) {
						throw new InvalidDataException("Hire cost item migration failed: " + hireCost);
					}

					hireCost = migratedHireCost;
					itemMigrated = true;
				}

				if (!itemMigrated) return false; // Nothing migrated.

				// Write back the migrated hire cost item:
				shopkeeperData.set(HIRE_COST_ITEM, hireCost);
				Log.debug(SKDebugOptions.ITEM_MIGRATIONS,
						() -> logPrefix + "Migrated hire cost item.");
				return true;
			}
		});

		// Initialize the for-hire flag for shops that were stored before it was decoupled from the
		// hire cost item:
		ShopkeeperDataMigrator.registerMigration(new Migration(
				"for-hire-flag",
				MigrationPhase.ofShopkeeperClass(AbstractPlayerShopkeeper.class)
		) {
			@Override
			public boolean migrate(
					ShopkeeperData shopkeeperData,
					String logPrefix
			) throws InvalidDataException {
				if (shopkeeperData.contains(FOR_HIRE.getName())) {
					return false; // Already migrated
				}

				// Previously, a shop was for hire if it had a hire cost item:
				if (!shopkeeperData.contains(HIRE_COST_ITEM.getName())) {
					return false;
				}

				shopkeeperData.set(FOR_HIRE, true);
				Log.debug(() -> logPrefix + "Migrated the for-hire state.");
				return true;
			}
		});

		// Initialize the owned-since timestamp for shops that were stored before it was tracked:
		ShopkeeperDataMigrator.registerMigration(new Migration(
				"owned-since",
				MigrationPhase.ofShopkeeperClass(AbstractPlayerShopkeeper.class)
		) {
			@Override
			public boolean migrate(
					ShopkeeperData shopkeeperData,
					String logPrefix
			) throws InvalidDataException {
				if (shopkeeperData.contains(OWNED_SINCE.getName())) {
					return false; // Already migrated
				}

				// We do not know when the current owner acquired the shop, so we assume that they
				// acquired it now:
				shopkeeperData.set(OWNED_SINCE, Instant.now());
				Log.debug(() -> logPrefix + "Initialized the " + OWNED_SINCE.getName()
						+ " timestamp.");
				return true;
			}
		});

		// Migrate the legacy single-container storage (chestx/y/z) to the new container list:
		ShopkeeperDataMigrator.registerMigration(new Migration(
				"container-list",
				MigrationPhase.ofShopkeeperClass(AbstractPlayerShopkeeper.class)
		) {
			@Override
			public boolean migrate(
					ShopkeeperData shopkeeperData,
					String logPrefix
			) throws InvalidDataException {
				// Read the legacy container location (null if missing or already migrated):
				BlockLocation legacyContainer = shopkeeperData.getOrNullIfMissing(CONTAINER);
				if (legacyContainer == null) return false; // Nothing to migrate

				// Apply the shopkeeper's world to the container: The legacy storage did not store
				// the container's world, but derived it from the shopkeeper's world.
				// If the shopkeeper has no world (e.g. missing or a virtual shopkeeper): Flagged as
				// data error so the shopkeeper is not loaded and can be inspected and migrated
				// manually.
				String worldName = shopkeeperData.getOrNullIfMissing(AbstractShopkeeper.WORLD_NAME);
				if (worldName == null) {
					throw new InvalidDataException(
							"Container list migration failed: The shopkeeper has no world!"
					);
				}

				var location = new BlockLocation(
						worldName,
						legacyContainer.getX(),
						legacyContainer.getY(),
						legacyContainer.getZ()
				);

				// Convert to the new container list format:
				var container = new SKShopContainer(
						location,
						DefaultShopContainerTypes.STOCK_AND_EARNINGS()
				);
				shopkeeperData.set(CONTAINERS, Collections.singletonList(container));

				// Remove the legacy container data:
				shopkeeperData.set(CONTAINER.getUnvalidatedSaver(), null);

				Log.debug(() -> logPrefix + "Migrated container to the container list format.");
				return true;
			}
		});
	}

	private static final int CHECK_CONTAINER_PERIOD_SECONDS = 5;
	private static final CyclicCounter nextCheckingOffset = new CyclicCounter(
			1,
			CHECK_CONTAINER_PERIOD_SECONDS + 1
	);

	// Valid after successful initialization:
	private PlayerShopMember owner = SKPlayerShopMember.EMPTY;
	// The timestamp at which the current owner acquired this shop, e.g. via shop creation,
	// transfer, or by hiring this shop.
	// Used for example as the reference point for the shop's expiration.
	// Defaults to the shop's creation time (now). Overwritten when the shop is loaded from data.
	private Instant ownedSince = Instant.now();

	private final List<SKPlayerShopMember> members = new ArrayList<SKPlayerShopMember>();
	private final List<? extends PlayerShopMember> membersView = Collections.unmodifiableList(members);
	// Each container stores its own world, which is usually, but not necessarily, the shopkeeper's
	// world:
	private final List<SKShopContainer> containers = new ArrayList<SKShopContainer>();
	private final List<? extends SKShopContainer> containersView = Collections.unmodifiableList(containers);
	private boolean notifyOnTrades = NOTIFY_ON_TRADES.getDefaultValue();

	private boolean forHire = false;
	// Preserved when hired to potentially later restore the for-hire state:
	private @Nullable SKUnmodifiableItemStack hireCost = null;

	// The cached expiration timestamp that the expiration notifications were last computed against,
	// or null if the shop does not expire or the expiration timestamp was not calculated yet.
	// Persisted so that changes to the configured expiration duration can be detected and the
	// notification state can be reset accordingly:
	private @Nullable Instant expiration = null;
	// Whether the cached expiration needs to be recalculated, e.g. because the shop's ownership or
	// hire state changed. Initially true, so that the expiration is also recalculated for newly
	// created and loaded shops (the configured expiration durations might have changed since the
	// shop was saved).
	private boolean expirationOutdated = true;
	// Tracks which shop members have already been notified at which expiration notification
	// thresholds:
	private ShopExpirationNotifications expirationNotifications = new ShopExpirationNotifications();

	// Initial threshold between [1, CHECK_CONTAINER_PERIOD_SECONDS] for load balancing:
	private final RateLimiter checkContainerLimiter = new RateLimiter(
			CHECK_CONTAINER_PERIOD_SECONDS,
			nextCheckingOffset.getAndIncrement()
	);

	/**
	 * Creates a new and not yet initialized {@link AbstractPlayerShopkeeper}.
	 * <p>
	 * See {@link AbstractShopkeeper} for details on initialization.
	 */
	protected AbstractPlayerShopkeeper() {
	}

	/**
	 * Expects a {@link PlayerShopCreationData}.
	 */
	@Override
	protected void loadFromCreationData(int id, ShopCreationData shopCreationData)
			throws ShopkeeperCreateException {
		super.loadFromCreationData(id, shopCreationData);
		PlayerShopCreationData playerShopCreationData = (PlayerShopCreationData) shopCreationData;
		Player owner = Unsafe.assertNonNull(playerShopCreationData.getCreator());
		Block containerBlock = playerShopCreationData.getShopContainer();

		this._setOwner(owner.getUniqueId(), Unsafe.assertNonNull(owner.getName()));

		SKShopContainer container = new SKShopContainer(
				BlockLocation.of(containerBlock),
				DefaultShopContainerTypes.STOCK_AND_EARNINGS()
		);
		this._setContainers(Collections.singletonList(container));
	}

	@Override
	protected void setup() {
		this.registerViewProviderIfMissing(SKDefaultUITypes.SHOP_MEMBERS_EDITOR(), () -> {
			return new PlayerShopMembersEditorViewProvider(this);
		});
		this.registerViewProviderIfMissing(SKDefaultUITypes.SHOP_CONTAINERS_EDITOR(), () -> {
			return new PlayerShopContainersEditorViewProvider(this);
		});
		this.registerViewProviderIfMissing(SKDefaultUITypes.HIRING(), () -> {
			return new PlayerShopHiringViewProvider(this);
		});
		super.setup();
	}

	@Override
	public void loadDynamicState(ShopkeeperData shopkeeperData) throws InvalidDataException {
		super.loadDynamicState(shopkeeperData);
		this.loadOwnedSince(shopkeeperData);
		this.loadOwner(shopkeeperData);
		this.loadMembers(shopkeeperData);
		this.loadContainers(shopkeeperData);
		this.loadNotifyOnTrades(shopkeeperData);
		this.loadForHire(shopkeeperData);
		this.loadExpiration(shopkeeperData);
		this.loadExpirationNotifications(shopkeeperData);

		// Re-check the expiration whenever the shop is loaded or a snapshot has been applied:
		this.markExpirationOutdated();

		// Requires the owner, the members, and the notifications to be loaded:
		this.pruneExpirationNotifications();
	}

	@Override
	public void saveDynamicState(ShopkeeperData shopkeeperData, boolean saveAll) {
		super.saveDynamicState(shopkeeperData, saveAll);
		// TODO Really save and restore owner, members and shop containers as part of the dynamic
		// state? Skip loading them if applied to another shopkeeper? Add a parameter that controls
		// what kind of data to save/restore?
		this.saveOwnedSince(shopkeeperData);
		this.saveOwner(shopkeeperData);
		this.saveMembers(shopkeeperData);
		this.saveContainers(shopkeeperData);
		this.saveNotifyOnTrades(shopkeeperData);
		this.saveForHire(shopkeeperData);
		this.saveExpiration(shopkeeperData);
		this.saveExpirationNotifications(shopkeeperData);
	}

	// ITEM UPDATES

	@Override
	protected int updateItems(String logPrefix, @ReadWrite ShopkeeperData shopkeeperData) {
		int updatedItems = super.updateItems(logPrefix, shopkeeperData);
		updatedItems += updateHireCost(logPrefix, shopkeeperData);
		return updatedItems;
	}

	private static int updateHireCost(String logPrefix, @ReadWrite ShopkeeperData shopkeeperData) {
		try {
			var hireCost = shopkeeperData.get(HIRE_COST_ITEM);
			// Does nothing if hireCost is null:
			var updatedHireCost = ItemUpdates.updateItem(hireCost);
			if (updatedHireCost != hireCost) {
				assert !ItemUtils.isEmpty(updatedHireCost);
				shopkeeperData.set(HIRE_COST_ITEM, updatedHireCost);

				Log.debug(SKDebugOptions.ITEM_UPDATES, logPrefix + "Updated hire cost item.");
				return 1;
			}
		} catch (InvalidDataException e) {
			Log.warning(logPrefix + "Failed to load '" + HIRE_COST_ITEM.getName() + "'!", e);
		}
		return 0;
	}

	//

	@Override
	protected void onAdded(ShopkeeperAddedEvent.Cause cause) {
		super.onAdded(cause);

		// Enable the container protection:
		this.protectContainers();
	}

	@Override
	protected void onRemoval(ShopkeeperRemoveEvent.Cause cause) {
		super.onRemoval(cause);

		// Disable the container protection:
		this.unprotectContainers();
	}

	@Override
	public void delete(@Nullable Player player) {
		// Return the shop creation item:
		if (Settings.deletingPlayerShopReturnsCreationItem
				&& player != null
				&& this.hasAccessLevel(player, DefaultPlayerShopAccessLevels.FULL())) {
			ItemStack shopCreationItem = ShopCreationItem.create();
			Map<Integer, ItemStack> remaining = player.getInventory().addItem(shopCreationItem);
			if (!remaining.isEmpty()) {
				// Inventory is full, drop the item instead:
				Location playerLocation = player.getEyeLocation();
				Location shopLocation = this.getShopObject().getLocation(); // Null if not spawned
				// If within a certain range, drop the item at the shop's location, else drop at
				// player's location:
				Location dropLocation;
				if (shopLocation != null
						&& LocationUtils.getDistanceSquared(shopLocation, playerLocation) <= 100) {
					dropLocation = shopLocation;
				} else {
					dropLocation = playerLocation;
				}
				World world = Unsafe.assertNonNull(dropLocation.getWorld());
				world.dropItem(dropLocation, shopCreationItem);
			}
		}

		super.delete(player);
	}

	@Override
	protected void populateMessageArguments(Map<String, Supplier<@NonNull ?>> messageArguments) {
		super.populateMessageArguments(messageArguments);
		messageArguments.put("owner_name", this::getOwnerName);
		messageArguments.put("owner_uuid", this::getOwnerUUID);
	}

	@Override
	public void onPlayerInteraction(Player player) {
		Validate.notNull(player, "player is null");
		// Naming via item:
		PlayerInventory playerInventory = player.getInventory();
		ItemStack itemInMainHand = playerInventory.getItemInMainHand();
		if (Settings.namingOfPlayerShopsViaItem
				&& DerivedSettings.namingItemData.matches(itemInMainHand)) {
			// Check if player can edit this shopkeeper:
			if (this.canEdit(player, false)) {
				// Rename with the player's item in hand:
				String newName = ItemUtils.getDisplayNameOrEmpty(itemInMainHand);

				ShopkeeperNaming shopkeeperNaming = SKShopkeepersPlugin.getInstance().getShopkeeperNaming();
				if (shopkeeperNaming.requestNameChange(player, this, newName)) {
					// Remove the naming item from player's hand:
					ItemStack newItemInMainHand = ItemUtils.decreaseItemAmount(itemInMainHand, 1);
					playerInventory.setItemInMainHand(newItemInMainHand);
				}
				return;
			}
		}

		if (!player.isSneaking() && this.isForHire()) {
			// Open hiring window:
			this.openHireWindow(player);
		} else {
			// Open editor or trading window:
			super.onPlayerInteraction(player);
		}
	}

	// OWNER

	public static final Property<UUID> OWNER_UNIQUE_ID = new BasicProperty<UUID>()
			.dataKeyAccessor("owner uuid", UUIDSerializers.LENIENT)
			.build();
	public static final Property<String> OWNER_NAME = new BasicProperty<String>()
			.dataKeyAccessor("owner", StringSerializers.SCALAR)
			.validator(StringValidators.NON_EMPTY)
			.build();
	public static final Property<User> OWNER = new BasicProperty<User>()
			.name("owner")
			.dataAccessor(new DataAccessor<User>() {
				@Override
				public void save(DataContainer dataContainer, @Nullable User value) {
					if (value != null) {
						dataContainer.set(OWNER_UNIQUE_ID, value.getUniqueId());
						dataContainer.set(OWNER_NAME, value.getLastKnownName());
					} else {
						dataContainer.set(OWNER_UNIQUE_ID, null);
						dataContainer.set(OWNER_NAME, null);
					}
				}

				@Override
				public User load(DataContainer dataContainer) throws InvalidDataException {
					UUID ownerUniqueId = dataContainer.get(OWNER_UNIQUE_ID);
					String ownerName = dataContainer.get(OWNER_NAME);
					return SKUser.of(ownerUniqueId, ownerName);
				}
			})
			.build();

	// Required. Initialized via a migration for shops that were created before this data was
	// tracked.
	public static final Property<Instant> OWNED_SINCE = new BasicProperty<Instant>()
			.dataKeyAccessor("ownedSince", InstantSerializers.ISO)
			.build();

	private void loadOwner(ShopkeeperData shopkeeperData) throws InvalidDataException {
		assert shopkeeperData != null;
		this._setOwner(shopkeeperData.get(OWNER));
	}

	private void saveOwner(ShopkeeperData shopkeeperData) {
		assert shopkeeperData != null;
		shopkeeperData.set(OWNER, owner.getUser());
	}

	private void loadOwnedSince(ShopkeeperData shopkeeperData) throws InvalidDataException {
		this.ownedSince = shopkeeperData.get(OWNED_SINCE);
	}

	private void saveOwnedSince(ShopkeeperData shopkeeperData) {
		shopkeeperData.set(OWNED_SINCE, ownedSince);
	}

	@Override
	public void setOwner(Player player) {
		this.setOwner(player.getUniqueId(), Unsafe.assertNonNull(player.getName()));
	}

	// TODO Add to API
	public void setOwner(User owner) {
		this.onOwnerChanging(owner.getUniqueId());
		this._setOwner(owner);
		this.markDirty();
	}

	@Override
	public void setOwner(UUID ownerUUID, String ownerName) {
		this.onOwnerChanging(ownerUUID);
		this._setOwner(ownerUUID, ownerName);
		this.markDirty();
	}

	// Invoked when the owner is about to change.
	// Resets the shop's expiration when its owner changes to a different player (for example via
	// transfer or hiring), so that the new owner gets a full expiration duration.
	private void onOwnerChanging(UUID newOwnerId) {
		if (this.getOwnerUUID().equals(newOwnerId)) return;

		// The shop members were granted access by the previous owner, so they do not carry over to
		// the new owner. This also ensures that the new owner is not also listed as a member.
		this._setMembers(Collections.emptyList());

		this.resetExpiration();

		// Note: No pruneExpirationNotifications() required here: resetExpiration() and a subsequent
		// ensureExpirationUpToDate() will already clear the notifications eventually.
	}

	private void _setOwner(UUID ownerUUID, String ownerName) {
		this._setOwner(SKUser.of(ownerUUID, ownerName));
	}

	private void _setOwner(User owner) {
		Validate.notNull(owner, "owner is null");
		this.owner = new SKPlayerShopMember(owner, true, DefaultPlayerShopAccessLevels.FULL());

		// Inform the shop object:
		this.getShopObject().onShopOwnerChanged();
	}

	public User getOwnerUser() {
		return owner.getUser();
	}

	@Override
	public UUID getOwnerUUID() {
		return owner.getUser().getUniqueId();
	}

	@Override
	public String getOwnerName() {
		return owner.getUser().getLastKnownName();
	}

	@Override
	public String getOwnerString() {
		return SKTextUtils.getPlayerString(owner.getUser());
	}

	@Override
	public boolean isOwner(Player player) {
		return this.isOwner(player.getUniqueId());
	}

	@Override
	public boolean isOwner(UUID playerUUID) {
		return this.getOwnerUUID().equals(playerUUID);
	}

	@Override
	public @Nullable Player getOwner() {
		return Bukkit.getPlayer(this.getOwnerUUID());
	}

	@Override
	public Instant getOwnedSince() {
		return ownedSince;
	}

	// MEMBERS

	public static final Property<List<? extends PlayerShopMember>> MEMBERS = new BasicProperty<List<? extends PlayerShopMember>>()
			.dataKeyAccessor("members", SKPlayerShopMember.LIST_SERIALIZER)
			.useDefaultIfMissing()
			.defaultValue(Collections.emptyList())
			.build();

	private void loadMembers(ShopkeeperData shopkeeperData) throws InvalidDataException {
		assert shopkeeperData != null;
		this._setMembers(shopkeeperData.get(MEMBERS));
	}

	private void saveMembers(ShopkeeperData shopkeeperData) {
		assert shopkeeperData != null;
		shopkeeperData.set(MEMBERS, membersView);
	}

	@Override
	public Collection<? extends PlayerShopMember> getMembers() {
		if (Settings.maxMembersPerShop == 0) {
			// Shop members feature is disabled:
			return Collections.emptyList();
		}

		return membersView;
	}

	// Includes the shop owner:
	public void forEachMember(Consumer<User> action) {
		action.accept(this.getOwnerUser());
		for (PlayerShopMember member : this.getMembers()) {
			action.accept(member.getUser());
		}
	}

	public @Nullable Player getFirstOnlineMember() {
		var owner = this.getOwner();
		if (owner != null) {
			return owner;
		}

		for (var member : this.getMembers()) {
			var memberPlayer = member.getUser().getPlayer();
			if (memberPlayer != null) {
				return memberPlayer;
			}
		}

		return null;
	}

	private void _setMembers(List<? extends PlayerShopMember> members) {
		assert members != null && !CollectionUtils.containsNull(members);
		this.members.clear();
		members.forEach(this::_addMember);
	}

	private void _addMember(PlayerShopMember member) {
		Validate.notNull(member, "member is null");
		Validate.isTrue(member instanceof SKPlayerShopMember,
				"Member is not of type SKPlayerShopMember!");

		var skMember = (SKPlayerShopMember) member;
		Validate.isTrue(!skMember.isOwner(), "Cannot add shop owner as member!");

		var playerUUID = member.getUser().getUniqueId();
		Validate.isTrue(!this.isOwner(playerUUID), "Cannot add shop owner as member!");
		Validate.isTrue(this._getMember(playerUUID) == null, "Already a member!");
		Validate.isTrue(member.getAccessLevel() != DefaultPlayerShopAccessLevels.NONE(),
				"Invalid member access level: " + DefaultPlayerShopAccessLevels.NONE().getIdentifier());

		members.add((SKPlayerShopMember) member);
	}

	@Override
	public void addMember(UUID playerUUID, String playerName, PlayerShopAccessLevel accessLevel) {
		if (Settings.maxMembersPerShop == 0) {
			// Shop members feature is disabled:
			return;
		}

		var user = SKUser.of(playerUUID, playerName);
		var newMember = new SKPlayerShopMember(user, false, accessLevel);
		// Validate the new member:
		this._addMember(newMember);
		this.markDirty();
	}

	@Override
	public void removeMember(UUID playerUUID) {
		Validate.isTrue(!this.isOwner(playerUUID), "Cannot remove shop owner from members!");
		if (members.removeIf(x -> x.getUser().getUniqueId().equals(playerUUID))) {
			this.pruneExpirationNotifications();
			this.markDirty();
		}
	}

	/**
	 * Updates the specified shop member, i.e. their name and/or access level.
	 * <p>
	 * Unlike removing and re-adding the member, this preserves the members position in the member
	 * list.
	 * 
	 * @param playerUUID
	 *            the member's uuid, not <code>null</code>
	 * @param playerName
	 *            the member's name, or <code>null</code> to preserve the current name
	 * @param accessLevel
	 *            the {@link PlayerShopAccessLevel}, not
	 *            {@link DefaultPlayerShopAccessLevels#getNone()}, or <code>null</code> to preserve
	 *            the current access level
	 * @throws IllegalArgumentException
	 *             if the specified player is the {@link #isOwner(UUID) owner} or not a
	 *             {@link #isMember(UUID) member}
	 */
	public void updateMember(
			UUID playerUUID,
			@Nullable String playerName,
			@Nullable PlayerShopAccessLevel accessLevel
	) {
		Validate.isTrue(!this.isOwner(playerUUID), "The specified player is the shop owner!");
		Validate.isTrue(accessLevel != DefaultPlayerShopAccessLevels.NONE(),
				"Invalid member access level: " + DefaultPlayerShopAccessLevels.NONE().getIdentifier());

		var member = this.getMember(playerUUID);
		if (member == null) {
			throw new IllegalArgumentException("The specified player is not a shop member!");
		}

		// Update the member, preserving its position within the members list:

		var index = members.indexOf(member);
		assert index >= 0 && index < members.size();

		var newMemberName = playerName == null ? member.getUser().getName() : playerName;
		var newUser = SKUser.of(playerUUID, newMemberName);
		var newAccessLevel = accessLevel == null ? member.getAccessLevel() : accessLevel;

		var newMember = new SKPlayerShopMember(newUser, false, newAccessLevel);
		members.set(index, newMember);
		this.markDirty();
	}

	@Override
	public @Nullable PlayerShopMember getMember(UUID playerUUID) {
		if (this.isOwner(playerUUID)) {
			return owner;
		}

		// Shop members feature is disabled:
		if (Settings.maxMembersPerShop == 0) {
			return null;
		}

		return this._getMember(playerUUID);
	}

	// No owner or setting check:
	private @Nullable PlayerShopMember _getMember(UUID playerUUID) {
		for (var member : membersView) {
			if (member.getUser().getUniqueId().equals(playerUUID)) {
				return member;
			}
		}

		return null;
	}

	@Override
	public boolean isMember(Player player) {
		return this.isMember(player.getUniqueId());
	}

	@Override
	public boolean isMember(UUID playerUUID) {
		return this.getMember(playerUUID) != null;
	}

	@Override
	public PlayerShopAccessLevel getAccessLevel(UUID playerUUID) {
		// Includes the owner:
		var member = this.getMember(playerUUID);
		if (member == null) {
			return DefaultPlayerShopAccessLevels.NONE();
		}

		return member.getAccessLevel();
	}

	@Override
	public void setAccessLevel(UUID playerUUID, PlayerShopAccessLevel accessLevel) {
		// Update the member, preserving its name and its position within the members list:
		this.updateMember(playerUUID, null, accessLevel);
	}

	@Override
	public boolean hasAccessLevel(Player player, PlayerShopAccessLevel accessLevel) {
		return this.hasAccessLevel(player.getUniqueId(), accessLevel);
	}

	@Override
	public boolean hasAccessLevel(UUID playerUUID, PlayerShopAccessLevel accessLevel) {
		var memberAccessLevel = this.getAccessLevel(playerUUID);
		return memberAccessLevel.includes(accessLevel);
	}

	/**
	 * Checks if the given {@link CommandSender} has either the specified
	 * {@link PlayerShopAccessLevel} or the bypass permission.
	 * <p>
	 * For non-player {@link CommandSender}s, this only checks the bypass permission.
	 * 
	 * @param sender
	 *            the {@link CommandSender}, not <code>null</code>
	 * @param accessLevel
	 *            the {@link PlayerShopAccessLevel}, not <code>null</code>
	 * @param silent
	 *            <code>true</code> to omit any feedback that might otherwise be sent to the sender
	 * @return <code>true</code> if the sender has the specified access level for this shopkeeper
	 */
	public boolean checkAccess(CommandSender sender, PlayerShopAccessLevel accessLevel, boolean silent) {
		Validate.notNull(sender, "sender is null");
		Validate.notNull(accessLevel, "accessLevel is null");

		if (sender instanceof Player player) {
			if (!this.hasAccessLevel(player, accessLevel)
					&& !PermissionUtils.hasPermission(player, ShopkeepersPlugin.BYPASS_PERMISSION)) {
				if (!silent) {
					TextHelpers.sendMessage(player, Messages.missingAccessLevel);
				}
				return false;
			}

			return true;
		} else {
			// Check if the command sender has the bypass permission (e.g. the case for the console
			// and block command senders, but might not be the case for other unexpected types of
			// command senders):
			return PermissionUtils.hasPermission(sender, ShopkeepersPlugin.BYPASS_PERMISSION);
		}
	}

	public boolean canEditMembers(Player player, boolean silent) {
		Validate.notNull(player, "player is null");
		return this.canAccess(player, SKDefaultUITypes.SHOP_MEMBERS_EDITOR(), silent);
	}

	// TRADE NOTIFICATIONS

	public static final Property<Boolean> NOTIFY_ON_TRADES = new BasicProperty<Boolean>()
			.dataKeyAccessor("notifyOnTrades", BooleanSerializers.LENIENT)
			.defaultValue(true)
			.omitIfDefault()
			.build();

	private void loadNotifyOnTrades(ShopkeeperData shopkeeperData) throws InvalidDataException {
		assert shopkeeperData != null;
		this._setNotifyOnTrades(shopkeeperData.get(NOTIFY_ON_TRADES));
	}

	private void saveNotifyOnTrades(ShopkeeperData shopkeeperData) {
		assert shopkeeperData != null;
		shopkeeperData.set(NOTIFY_ON_TRADES, notifyOnTrades);
	}

	@Override
	public boolean isNotifyOnTrades() {
		return notifyOnTrades;
	}

	@Override
	public void setNotifyOnTrades(boolean notifyOnTrades) {
		if (this.notifyOnTrades == notifyOnTrades) return;
		this._setNotifyOnTrades(notifyOnTrades);
		this.markDirty();
	}

	private void _setNotifyOnTrades(boolean notifyOnTrades) {
		this.notifyOnTrades = notifyOnTrades;
	}

	// HIRING

	// Not omitted when false, so that the presence of the data key reliably indicates whether the
	// legacy data has already been migrated (separate hire cost and for-hire state data).
	public static final Property<Boolean> FOR_HIRE = new BasicProperty<Boolean>()
			.dataKeyAccessor("forHire", BooleanSerializers.LENIENT)
			.defaultValue(false)
			.useDefaultIfMissing()
			.build();

	public static final Property<@Nullable UnmodifiableItemStack> HIRE_COST_ITEM = new BasicProperty<@Nullable UnmodifiableItemStack>()
			.dataKeyAccessor("hirecost", ItemStackSerializers.UNMODIFIABLE)
			.validator(ItemStackValidators.Unmodifiable.NON_EMPTY)
			.nullable()
			.defaultValue(null)
			.build();

	private void loadForHire(ShopkeeperData shopkeeperData) throws InvalidDataException {
		assert shopkeeperData != null;
		boolean forHire = shopkeeperData.get(FOR_HIRE);
		@Nullable UnmodifiableItemStack hireCost = shopkeeperData.get(HIRE_COST_ITEM);
		this._setForHire(forHire, hireCost);
	}

	private void saveForHire(ShopkeeperData shopkeeperData) {
		assert shopkeeperData != null;
		shopkeeperData.set(FOR_HIRE, forHire);
		shopkeeperData.set(HIRE_COST_ITEM, hireCost);
	}

	@Override
	public boolean isForHire() {
		return forHire && this.isHireable();
	}

	@Override
	public void setForHire(@ReadOnly @Nullable ItemStack hireCost) {
		this.setForHire(SKItemUtils.asApi(ItemUtils.unmodifiableClone(hireCost)));
	}

	@Override
	public void setForHire(com.nisovin.shopkeepers.api.util.@Nullable UnmodifiableItemStack hireCost) {
		// A non-empty hire cost item enables hiring. An empty item clears both the for-hire state
		// and the hire cost item:
		this._setForHire(true, SKItemUtils.asLib(hireCost));
		this.markExpirationOutdated();
		this.markDirty();
	}

	@Override
	public void setForHire() {
		if (hireCost == null) return;

		this.setForHire(hireCost);
	}

	@Override
	public void setHired() {
		if (!this.isForHire()) return;

		// Preserves the hire cost item:
		this._setForHire(false, hireCost);

		// Reset the expiration:
		// This also resets the owned-since timestamp when the current owner re-hires the shop.
		// Note: The shop's ownership is updated separately.
		this.resetExpiration();

		this.markDirty();
	}

	// forHire: Only relevant when the hireCost is not null.
	private void _setForHire(boolean forHire, @Nullable UnmodifiableItemStack hireCost) {
		boolean wasForHire = this.isForHire();
		if (ItemUtils.isEmpty(hireCost)) {
			// Clear the hire cost item and the for-hire state:
			this.hireCost = null;
			this.forHire = false;
		} else {
			this.hireCost = SKItemUtils.asSKNonNull(Unsafe.assertNonNull(hireCost));
			this.forHire = forHire;
		}

		// _setName: Avoid marking the shopkeeper dirty here.
		if (this.isForHire()) {
			this._setName(Messages.forHireTitle);
		} else if (wasForHire) {
			// If the shopkeeper was previously for hire, reset its name:
			this._setName("");
		}

		if (wasForHire) {
			// Close any currently open hiring UIs, because they may display an outdated for-hire
			// state or hire cost item:
			// TODO Send a feedback message to players?
			UISessionManager.getInstance()
					.abortUISessionsForContextDelayed(this, SKDefaultUITypes.HIRING());
		}
	}

	@Override
	public @Nullable SKUnmodifiableItemStack getHireCost() {
		return hireCost;
	}

	@Override
	public boolean isHireable() {
		return this.getHireCost() != null;
	}

	// EXPIRATION

	public static final Property<@Nullable Instant> EXPIRATION = new BasicProperty<@Nullable Instant>()
			.dataKeyAccessor("expiration", InstantSerializers.ISO)
			.nullable() // Null if the shop does not expire
			.defaultValue(null)
			.omitIfDefault()
			.build();

	public static final Property<ShopExpirationNotifications> EXPIRATION_NOTIFICATIONS = new BasicProperty<ShopExpirationNotifications>()
			.dataKeyAccessor("expirationNotifications", ShopExpirationNotifications.SERIALIZER)
			.defaultValueSupplier(ShopExpirationNotifications::new)
			.omitIfDefault()
			.build();

	private void loadExpiration(ShopkeeperData shopkeeperData) throws InvalidDataException {
		this.expiration = shopkeeperData.get(EXPIRATION);
	}

	private void saveExpiration(ShopkeeperData shopkeeperData) {
		shopkeeperData.set(EXPIRATION, expiration);
	}

	private void loadExpirationNotifications(ShopkeeperData shopkeeperData) throws InvalidDataException {
		this.expirationNotifications = shopkeeperData.get(EXPIRATION_NOTIFICATIONS);
	}

	private void saveExpirationNotifications(ShopkeeperData shopkeeperData) {
		shopkeeperData.set(EXPIRATION_NOTIFICATIONS, expirationNotifications);
	}

	// The expiration timestamp is cached and only recalculated if it is outdated.
	@Override
	public @Nullable Instant getExpiration() {
		this.ensureExpirationUpToDate();
		return expiration;
	}

	/**
	 * Marks the cached {@link #getExpiration() expiration} timestamp as outdated, so that it is
	 * recalculated once the next time it is queried.
	 */
	public void markExpirationOutdated() {
		expirationOutdated = true;
	}

	@Override
	public void resetExpiration() {
		ownedSince = Instant.now();
		this.markExpirationOutdated();
		this.markDirty();
	}

	// Recalculates the cached expiration timestamp if it is outdated.
	// This also has to be called before the expiration notification state is queried or modified,
	// because recalculating the expiration can reset the notification state.
	private void ensureExpirationUpToDate() {
		if (!expirationOutdated) {
			return;
		}

		expirationOutdated = false;

		@Nullable Instant newExpiration = null;
		@Nullable Duration expirationDuration = this.getExpirationDuration();
		if (expirationDuration != null) {
			newExpiration = this.getOwnedSince().plus(expirationDuration);
		}

		if (Objects.equals(newExpiration, expiration)) {
			return;
		}

		// The expiration timestamp changed, for example because the configured expiration duration
		// was changed: Reset the notification state, so that fresh notifications are sent for the
		// new expiration timestamp.
		expiration = newExpiration;
		expirationNotifications.clear();

		// Trigger a delayed save here, because unlike most other data changes, this change is not
		// triggered by a caller directly, but can occur during any query of the expiration:
		this.saveDelayed();
	}

	// Returns the configured expiration duration that applies to this shop, or null if this shop
	// does not expire (for example while it is for hire).
	private @Nullable Duration getExpirationDuration() {
		// For-hire shops do not expire while they are waiting to be hired:
		if (this.isForHire()) return null;

		int expirationDays = (hireCost != null)
				? Settings.hiredPlayerShopExpirationDays
				: Settings.playerShopExpirationDays;
		if (expirationDays <= 0) return null;

		return Duration.ofDays(expirationDays);
	}

	/**
	 * Gets the last expiration notification threshold (i.e. the remaining time before the
	 * expiration) the specified player has been notified at.
	 * 
	 * @param playerId
	 *            the player's unique id, not <code>null</code>
	 * @return the last notification threshold, or <code>null</code> if the player has not been
	 *         notified yet
	 */
	public @Nullable Duration getLastExpirationNotified(UUID playerId) {
		// An outdated expiration can reset the notification state:
		this.ensureExpirationUpToDate();
		return expirationNotifications.get(playerId);
	}

	/**
	 * Sets the last expiration notification threshold (i.e. the remaining time before the
	 * expiration) the specified player has been notified at.
	 * 
	 * @param playerId
	 *            the player's unique id, not <code>null</code>
	 * @param threshold
	 *            the notification threshold to set, or <code>null</code> to clear the last
	 *            notification threshold for the player
	 */
	public void setLastExpirationNotified(UUID playerId, @Nullable Duration threshold) {
		// An outdated expiration could subsequently reset the notification state we apply here:
		this.ensureExpirationUpToDate();

		expirationNotifications.set(playerId, threshold);
		this.markDirty();
	}

	// Removes the expiration notification state of players that are no longer shop members.
	// Note: Owner changes reset the expiration and thereby already clear all notifications.
	private void pruneExpirationNotifications() {
		this.ensureExpirationUpToDate();

		if (expirationNotifications.isEmpty()) {
			return;
		}

		// Note: isMember also covers the shop owner.
		boolean removed = expirationNotifications.removeIf(playerId -> {
			return !this.isMember(playerId);
		});
		if (removed) {
			this.markDirty();
		}
	}

	@Override
	public void expire() {
		if (this.isHireable()) {
			// The shop was previously for hire: Restore it to its for-hire state.
			Log.info(this.getUniqueIdLogPrefix() + "Expired and restored to its for-hire state.");
			this.setForHire();
		} else {
			Log.info(this.getUniqueIdLogPrefix() + "Expired and deleted.");
			this.delete();
		}
	}

	// CONTAINERS

	// TODO Legacy single-container storage keys (chestx/y/z): Remove once no longer needed for the
	// migration.
	private static final Property<Integer> CONTAINER_X = new BasicProperty<Integer>()
			.dataKeyAccessor("chestx", NumberSerializers.INTEGER)
			.build();
	private static final Property<Integer> CONTAINER_Y = new BasicProperty<Integer>()
			.dataKeyAccessor("chesty", NumberSerializers.INTEGER)
			.build();
	private static final Property<Integer> CONTAINER_Z = new BasicProperty<Integer>()
			.dataKeyAccessor("chestz", NumberSerializers.INTEGER)
			.build();
	private static final Property<BlockLocation> CONTAINER = new BasicProperty<BlockLocation>()
			.name("container")
			.dataAccessor(new DataAccessor<BlockLocation>() {
				@Override
				public void save(DataContainer dataContainer, @Nullable BlockLocation value) {
					if (value != null) {
						dataContainer.set(CONTAINER_X, value.getX());
						dataContainer.set(CONTAINER_Y, value.getY());
						dataContainer.set(CONTAINER_Z, value.getZ());
					} else {
						dataContainer.set(CONTAINER_X.getUnvalidatedSaver(), null);
						dataContainer.set(CONTAINER_Y.getUnvalidatedSaver(), null);
						dataContainer.set(CONTAINER_Z.getUnvalidatedSaver(), null);
					}
				}

				@Override
				public BlockLocation load(DataContainer dataContainer) throws InvalidDataException {
					int containerX = dataContainer.get(CONTAINER_X);
					int containerY = dataContainer.get(CONTAINER_Y);
					int containerZ = dataContainer.get(CONTAINER_Z);
					return new BlockLocation(containerX, containerY, containerZ);
				}
			})
			.build();

	public static final Property<List<? extends ShopContainer>> CONTAINERS = new BasicProperty<List<? extends ShopContainer>>()
			.dataKeyAccessor("containers", SKShopContainer.LIST_SERIALIZER)
			.useDefaultIfMissing()
			.defaultValue(Collections.emptyList())
			.build();

	private void loadContainers(ShopkeeperData shopkeeperData) throws InvalidDataException {
		assert shopkeeperData != null;
		this._setContainers(shopkeeperData.get(CONTAINERS));
	}

	private void saveContainers(ShopkeeperData shopkeeperData) {
		assert shopkeeperData != null;
		shopkeeperData.set(CONTAINERS, containersView);
	}

	@Override
	public Collection<? extends SKShopContainer> getContainers() {
		return containersView;
	}

	// Returns null if this shopkeeper has no container at the given location.
	private @Nullable SKShopContainer getContainer(BlockLocation location) {
		Validate.notNull(location, "location is null");
		for (SKShopContainer container : containers) {
			if (container.getLocation().equals(location)) {
				return container;
			}
		}
		return null;
	}

	private void protectContainers() {
		var protectedContainers = SKShopkeepersPlugin.getInstance().getProtectedContainers();
		for (SKShopContainer container : containers) {
			protectedContainers.addContainer(container.getLocation(), this);
		}
	}

	private void unprotectContainers() {
		var protectedContainers = SKShopkeepersPlugin.getInstance().getProtectedContainers();
		for (SKShopContainer container : containers) {
			protectedContainers.removeContainer(container.getLocation(), this);
		}
	}

	protected void _setContainers(List<? extends ShopContainer> containers) {
		Validate.notNull(containers, "containers is null");
		for (ShopContainer container : containers) {
			Validate.notNull(container, "container is null");
			Validate.isTrue(container instanceof SKShopContainer,
					"Container is not of type SKShopContainer!");
		}

		// Disable the protection for the previous containers:
		if (this.isValid()) {
			this.unprotectContainers();
		}

		this.containers.clear();
		for (ShopContainer container : containers) {
			this.containers.add((SKShopContainer) container);
		}

		// Enable the protection for the new containers:
		if (this.isValid()) {
			this.protectContainers();
		}
	}

	@Override
	public ShopContainer addContainer(
			String worldName,
			int containerX,
			int containerY,
			int containerZ,
			ShopContainerType type
	) {
		Validate.notEmpty(worldName, "worldName is null or empty");
		Validate.notNull(type, "type is null");
		var location = new BlockLocation(worldName, containerX, containerY, containerZ);
		Validate.isTrue(this.getContainer(location) == null,
				"There is already a container at this location!");

		List<SKShopContainer> newContainers = new ArrayList<>(containers);
		var container = new SKShopContainer(location, type);
		newContainers.add(container);
		this._setContainers(newContainers);
		this.markDirty();

		return container;
	}

	@Override
	public void removeContainer(
			String worldName,
			int containerX,
			int containerY,
			int containerZ
	) {
		Validate.notEmpty(worldName, "worldName is null or empty");
		var location = new BlockLocation(worldName, containerX, containerY, containerZ);
		var container = this.getContainer(location);
		if (container == null) return;

		List<SKShopContainer> newContainers = new ArrayList<>(containers);
		newContainers.remove(container);
		this._setContainers(newContainers);
		this.markDirty();
	}

	/**
	 * Updates the container at the given location, i.e. its {@link ShopContainerType type}.
	 * <p>
	 * Unlike removing and re-adding the container, this preserves the container's position in the
	 * container list.
	 * 
	 * @param location
	 *            the container's location, not <code>null</code>
	 * @param type
	 *            the {@link ShopContainerType}, or <code>null</code> to preserve the current type
	 * @throws IllegalArgumentException
	 *             if there is no container at the given location
	 */
	public void updateContainer(BlockLocation location, @Nullable ShopContainerType type) {
		Validate.notNull(location, "location is null");
		var container = this.getContainer(location);
		if (container == null) {
			throw new IllegalArgumentException("There is no container at the given location!");
		}

		// Note: The container location stays the same, so there is no need to update the container
		// protections.

		// Update the container, preserving its position within the container list:
		var index = containers.indexOf(container);
		assert index >= 0 && index < containers.size();
		var newType = (type == null) ? container.getType() : type;
		containers.set(index, container.withType(newType));
		this.markDirty();
	}

	@Deprecated
	@Override
	public int getContainerX() {
		return this.getFirstContainerLocation().getX();
	}

	@Deprecated
	@Override
	public int getContainerY() {
		return this.getFirstContainerLocation().getY();
	}

	@Deprecated
	@Override
	public int getContainerZ() {
		return this.getFirstContainerLocation().getZ();
	}

	// Returns null if this shopkeeper currently has no containers.
	private @Nullable SKShopContainer getFirstContainer() {
		return CollectionUtils.getFirstOrNull(containers);
	}

	// Returns the first container's location, or BlockLocation#EMPTY if there are no containers.
	private BlockLocation getFirstContainerLocation() {
		SKShopContainer firstContainer = this.getFirstContainer();
		return firstContainer != null ? firstContainer.getLocation() : BlockLocation.EMPTY;
	}

	@Deprecated
	@Override
	public void setContainer(int containerX, int containerY, int containerZ) {
		SKShopContainer firstContainer = this.getFirstContainer();
		if (firstContainer == null) {
			// The shop has no containers yet: Add a new container at the given coordinates, using
			// the shopkeeper's world.
			// Error if the shopkeeper has no world (e.g. virtual shops).
			var worldName = this.getWorldName();
			Validate.notNull(worldName, "Cannot add container without a world!");
			assert worldName != null;
			this.addContainer(
					worldName,
					containerX,
					containerY,
					containerZ,
					DefaultShopContainerTypes.STOCK_AND_EARNINGS()
			);
			return;
		}

		// Update the coordinates of the first container:
		var location = new BlockLocation(firstContainer.getWorldName(), containerX, containerY, containerZ);
		List<SKShopContainer> newContainers = new ArrayList<>(containers);
		newContainers.set(0, new SKShopContainer(location, firstContainer.getType()));
		this._setContainers(newContainers);
		this.markDirty();
	}

	@Deprecated
	@Override
	public @Nullable Block getContainer() {
		return this.getFirstContainerLocation().getBlock();
	}

	@Override
	public @Nullable ItemStack[] getStockContainerContents() {
		return this.getContainerContents(true);
	}

	@Override
	public @Nullable ItemStack[] getEarningsContainerContents() {
		return this.getContainerContents(false);
	}

	// Returns the combined contents of all stock or earnings containers.
	// The returned array is only meant to be read (e.g. to search or count items), not written
	// back. It may (or may not) skip empty item stacks.
	private @Nullable ItemStack[] getContainerContents(boolean stock) {
		if (containers.isEmpty()) {
			return InventoryUtils.emptyItemStackArray();
		}

		// Fast path for a single container: Return its contents directly (avoids array copy).
		if (containers.size() == 1) {
			ShopContainer container = containers.get(0);
			var type = container.getType();
			if (stock ? type.isStock() : type.isEarnings()) {
				Inventory containerInventory = container.getInventory();
				if (containerInventory != null) {
					return Unsafe.cast(containerInventory.getContents());
				}
			}

			return InventoryUtils.emptyItemStackArray();
		}

		// Combine the contents of all matching containers, skipping empty item stacks to keep the
		// returned array (and the downstream iteration) smaller:
		List<@Nullable ItemStack> contents = new ArrayList<>();
		// The already processed inventories, to filter out overlapping container inventories:
		List<Inventory> processedInventories = new ArrayList<>(containers.size());
		for (ShopContainer container : containers) {
			var type = container.getType();
			if (stock ? !type.isStock() : !type.isEarnings()) continue;

			Inventory containerInventory = container.getInventory();
			if (containerInventory == null) continue;

			// Skip containers that share their inventory with an already processed container (e.g.
			// both sides of a double chest):
			var isDuplicateInventory = false;
			for (Inventory processedInventory : processedInventories) {
				if (InventoryUtils.isSameInventory(processedInventory, containerInventory)) {
					isDuplicateInventory = true;
					break;
				}
			}
			if (isDuplicateInventory) {
				continue;
			}

			processedInventories.add(containerInventory);

			for (ItemStack itemStack : containerInventory.getContents()) {
				if (ItemUtils.isEmpty(itemStack)) continue;

				contents.add(itemStack);
			}
		}

		return contents.toArray(new @Nullable ItemStack[0]);
	}

	@Override
	public int getCurrencyInContainer() {
		// Empty if no stock containers are found:
		@Nullable ItemStack[] contents = this.getStockContainerContents();
		return CurrencyInventoryUtils.countCurrency(contents);
	}

	// Returns null (and logs a warning) if the price cannot be represented correctly by currency
	// items.
	protected final @Nullable SKTradingRecipe createSellingRecipe(
			UnmodifiableItemStack itemBeingSold,
			int price,
			boolean outOfStock
	) {
		Validate.notNull(itemBeingSold, "itemBeingSold is null");
		Validate.isTrue(price > 0, "price has to be positive");

		UnmodifiableItemStack item1 = null;
		UnmodifiableItemStack item2 = null;

		int remainingPrice = price;
		if (Currencies.isHighCurrencyEnabled() && price > Settings.highCurrencyMinCost) {
			Currency highCurrency = Currencies.getHigh();
			int highCurrencyAmount = Math.min(
					price / highCurrency.getValue(),
					highCurrency.getMaxStackSize()
			);
			if (highCurrencyAmount > 0) {
				remainingPrice -= (highCurrencyAmount * highCurrency.getValue());
				UnmodifiableItemStack highCurrencyItem = highCurrency.getItemData().createUnmodifiableItemStack(highCurrencyAmount);
				item1 = highCurrencyItem; // Using the first slot
			}
		}

		if (remainingPrice > 0) {
			Currency baseCurrency = Currencies.getBase();
			int maxStackSize = baseCurrency.getMaxStackSize();
			if (remainingPrice > maxStackSize) {
				// Cannot represent this price with the used currency items:
				// TODO Move this warning into the loading phase.
				int maxPrice = getMaximumSellingPrice();
				Log.warning(this.getLogPrefix() + "Skipping offer with invalid price (" + price
						+ "). Maximum price is " + maxPrice + ".");
				return null;
			}

			UnmodifiableItemStack currencyItem = baseCurrency.getItemData().createUnmodifiableItemStack(remainingPrice);
			if (item1 == null) {
				item1 = currencyItem;
			} else {
				// The first item of the trading recipe is already used by the high currency item:
				item2 = currencyItem;
			}
		}
		assert item1 != null;
		return new SKTradingRecipe(itemBeingSold, item1, item2, outOfStock);
	}

	// Returns null (and logs a warning) if the price cannot be represented correctly by currency
	// items.
	protected final @Nullable SKTradingRecipe createBuyingRecipe(
			UnmodifiableItemStack itemBeingBought,
			int price,
			boolean outOfStock
	) {
		Currency currency = Currencies.getBase();
		int maxPrice = currency.getStackValue();
		if (price > maxPrice) {
			// Cannot represent this price with the used currency items:
			// TODO Move this warning into the loading phase.
			Log.warning(this.getLogPrefix() + "Skipping offer with invalid price (" + price
					+ "). Maximum price is " + maxPrice + ".");
			return null;
		}
		UnmodifiableItemStack currencyItem = currency.getItemData().createUnmodifiableItemStack(price);
		return new SKTradingRecipe(currencyItem, itemBeingBought, null, outOfStock);
	}

	private static int getMaximumSellingPrice() {
		// Combined value of two stacks of the two highest valued currencies:
		// TODO In the future: Two stacks of the single highest valued currency.
		int maxPrice = 0;
		int currenciesCount = Currencies.getAll().size();
		Currency currency1 = Currencies.getAll().get(currenciesCount - 1);
		maxPrice += currency1.getStackValue();

		if (currenciesCount > 1) {
			Currency currency2 = Currencies.getAll().get(currenciesCount - 2);
			maxPrice += currency2.getStackValue();
		}
		return maxPrice;
	}

	// SHOPKEEPER UIs - Shortcuts for common UI types:

	@Override
	public boolean openHireWindow(Player player) {
		return this.openView(SKDefaultUITypes.HIRING(), player);
	}

	@Deprecated
	@Override
	public boolean openContainerWindow(Player player) {
		var firstContainer = this.getFirstContainer();
		if (firstContainer == null) {
			Log.debug(() -> "Cannot open container inventory for player '" + player.getName()
					+ "': The shop has no container!");
			return false;
		}

		return firstContainer.openInventoryView(player);
	}

	@Override
	public boolean openMembersEditorWindow(Player player) {
		return this.openView(SKDefaultUITypes.SHOP_MEMBERS_EDITOR(), player);
	}

	@Override
	public boolean openContainersEditorWindow(Player player) {
		return this.openView(SKDefaultUITypes.SHOP_CONTAINERS_EDITOR(), player);
	}

	@Override
	public boolean closeView(Player player) {
		if (super.closeView(player)) {
			return true;
		}

		// Close any views for the shop containers:
		var openInventoryView = player.getOpenInventory();
		var inventoryBlock = InventoryUtils.getBlock(openInventoryView.getTopInventory());
		if (inventoryBlock != null) {
			var shopkeepersUsingBlock = SKShopkeepersPlugin.getInstance()
					.getProtectedContainers()
					.getShopkeepersUsingContainer(inventoryBlock);
			if (shopkeepersUsingBlock.contains(this)) {
				openInventoryView.close();
				return true;
			}
		}

		return false;
	}

	// EDITOR

	@Override
	public List<String> getInformation() {
		var information = super.getInformation();
		var messageArguments = this.getMessageArguments("shop_");
		information.addAll(StringUtils.replaceArguments(Messages.playerShopInformation, messageArguments));
		return information;
	}

	// TICKING

	@Override
	protected void onTick() {
		this.onTickCheckDeleteIfContainerBroken();
		super.onTick();
	}

	// Deletes the shopkeeper if none of its containers are present anymore (e.g. if they got
	// removed externally by another plugin, such as WorldEdit, etc.):
	// While there is still at least one container remaining, broken containers are kept in the
	// container list (they show up as "missing" in the editor).
	private void onTickCheckDeleteIfContainerBroken() {
		if (!Settings.deleteShopkeeperOnBreakContainer) return;
		if (!checkContainerLimiter.request()) {
			return;
		}

		// Delete the shopkeeper if none of its containers are valid anymore (all of its containers
		// are broken, or it has no containers at all, e.g. after they were removed via the API).
		// Note: If this shopkeeper is deleted here, we will trigger a delayed save after the
		// ticking of the shopkeepers.
		SKShopkeepersPlugin.getInstance().getRemoveShopOnContainerBreak()
				.deleteShopIfContainersBroken(this);
	}
}
