package com.nisovin.shopkeepers.shopobjects.living.types;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.ShopCreationData;
import com.nisovin.shopkeepers.compat.Compat;
import com.nisovin.shopkeepers.config.Settings;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;
import com.nisovin.shopkeepers.shopobjects.ShopObjectData;
import com.nisovin.shopkeepers.shopobjects.entity.base.BaseEntityShopObjectCreationContext;
import com.nisovin.shopkeepers.shopobjects.entity.base.BaseEntityShopObjectType;
import com.nisovin.shopkeepers.shopobjects.living.SKLivingShopObject;
import com.nisovin.shopkeepers.ui.editor.Button;
import com.nisovin.shopkeepers.ui.editor.ShopkeeperActionButton;

import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.property.validation.java.IntegerValidators;
import de.blablubbabc.commons.data.property.value.PropertyValue;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.java.MathUtils;
import de.blablubbabc.commons.util.java.StringUtils;
import de.blablubbabc.commons.util.java.Unsafe;

// TODO Replace with the actual mob type once we support 26.2+
public class SulfurCubeShop extends SKLivingShopObject<LivingEntity> {

	// Note: Minecraft actually allows sulfur cubes with sizes up to 256 (internally stored as 0 -
	// 255). However, at these sizes the sulfur cube is not properly rendered anymore, cannot be
	// interacted with, and it becomes laggy.
	// We limit it to 10 since this seems to be a more reasonable limit.
	// Additionally, the maximum size can be further limited in the config.
	public static final int MIN_SIZE = 1;
	public static final int MAX_SIZE = 10;
	public static final Property<Integer> SIZE = new BasicProperty<Integer>()
			.dataKeyAccessor("sulfurCubeSize", NumberSerializers.INTEGER)
			.validator(IntegerValidators.bounded(MIN_SIZE, MAX_SIZE))
			.defaultValue(1)
			.build();

	private final PropertyValue<Integer> sizeProperty = new PropertyValue<>(SIZE)
			.onValueChanged(Unsafe.initialized(this)::applySize)
			.build(properties);

	public SulfurCubeShop(
			BaseEntityShopObjectCreationContext context,
			BaseEntityShopObjectType<SulfurCubeShop> shopObjectType,
			AbstractShopkeeper shopkeeper,
			@Nullable ShopCreationData creationData
	) {
		super(context, shopObjectType, shopkeeper, creationData);
	}

	@Override
	public void load(ShopObjectData shopObjectData) throws InvalidDataException {
		super.load(shopObjectData);
		sizeProperty.load(shopObjectData);

		// Trim the size into valid bounds according to the current configuration:
		this.setSize(this.getSize());
	}

	@Override
	public void save(ShopObjectData shopObjectData, boolean saveAll) {
		super.save(shopObjectData, saveAll);
		sizeProperty.save(shopObjectData);
	}

	@Override
	protected void onSpawn() {
		super.onSpawn();
		this.applySize();
	}

	@Override
	public List<Button> createEditorButtons() {
		List<Button> editorButtons = super.createEditorButtons();
		editorButtons.add(this.getSizeEditorButton());
		return editorButtons;
	}

	// SIZE

	public int getSize() {
		return sizeProperty.getValue();
	}

	public void setSize(int size) {
		int clampedSize = this.clampSize(size);
		if (clampedSize != size) {
			Log.warning(shopkeeper.getLogPrefix() + "Sulfur cube size clamped to valid bounds: "
					+ size + " -> " + clampedSize);
		}
		sizeProperty.setValue(clampedSize);
	}

	private int clampSize(int size) {
		return MathUtils.clamp(size, MIN_SIZE, Settings.sulfurCubeMaxSize);
	}

	public void cycleSize(boolean backwards) {
		int size = this.getSize();
		int nextSize;
		if (backwards) {
			nextSize = size - 1;
		} else {
			nextSize = size + 1;
		}
		nextSize = MathUtils.rangeModulo(nextSize, MIN_SIZE, Settings.sulfurCubeMaxSize);
		this.setSize(nextSize);
	}

	private void applySize() {
		LivingEntity entity = this.getEntity();
		if (entity == null) return; // Not spawned

		int size = this.getSize();

		// Sulfur cubes become babies when their size is set to 1, but setting a larger size does
		// not turn them into adults again. Since growing up resets their size to 2, we apply the
		// age before the size.
		// SPIGOT-8139: Sulfur cubes are not Ageable in early versions of Spigot 26.2.
		if (entity instanceof Ageable ageable) {
			if (size > 1) {
				ageable.setAdult();
			} else {
				// Also done by Minecraft itself for size 1, but applied explicitly for consistency:
				ageable.setBaby();
			}
		}

		Compat.getProvider().setSulfurCubeSize(entity, size);
	}

	private ItemStack getSizeEditorItem() {
		int size = this.getSize();
		ItemStack iconItem = new ItemStack(Material.SLIME_BLOCK);
		String displayName = StringUtils.replaceArguments(Messages.buttonSulfurCubeSize,
				"size", size
		);
		List<String> lore = StringUtils.replaceArguments(Messages.buttonSulfurCubeSizeLore,
				"size", size
		);
		ItemUtils.setDisplayNameAndLore(iconItem, displayName, lore);
		return iconItem;
	}

	private Button getSizeEditorButton() {
		return new ShopkeeperActionButton() {
			@Override
			public @Nullable ItemStack getIcon() {
				return getSizeEditorItem();
			}

			@Override
			protected boolean runAction(InventoryClickEvent clickEvent) {
				boolean backwards = clickEvent.isRightClick();
				cycleSize(backwards);
				return true;
			}
		};
	}
}
