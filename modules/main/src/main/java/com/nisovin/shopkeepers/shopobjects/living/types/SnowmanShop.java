package com.nisovin.shopkeepers.shopobjects.living.types;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Snowman;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.ShopCreationData;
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
import de.blablubbabc.commons.data.property.value.PropertyValue;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.BooleanSerializers;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.java.Unsafe;

public class SnowmanShop extends SKLivingShopObject<Snowman> {

	public static final Property<Boolean> PUMPKIN_HEAD = new BasicProperty<Boolean>()
			.dataKeyAccessor("pumpkinHead", BooleanSerializers.LENIENT)
			.defaultValue(false)
			.build();

	private final PropertyValue<Boolean> pumpkinHeadProperty = new PropertyValue<>(PUMPKIN_HEAD)
			.onValueChanged(Unsafe.initialized(this)::applyPumpkinHead)
			.build(properties);

	public SnowmanShop(
			BaseEntityShopObjectCreationContext context,
			BaseEntityShopObjectType<SnowmanShop> shopObjectType,
			AbstractShopkeeper shopkeeper,
			@Nullable ShopCreationData creationData
	) {
		super(context, shopObjectType, shopkeeper, creationData);
	}

	@Override
	public void load(ShopObjectData shopObjectData) throws InvalidDataException {
		super.load(shopObjectData);
		pumpkinHeadProperty.load(shopObjectData);
	}

	@Override
	public void save(ShopObjectData shopObjectData, boolean saveAll) {
		super.save(shopObjectData, saveAll);
		pumpkinHeadProperty.save(shopObjectData);
	}

	@Override
	protected void onSpawn() {
		super.onSpawn();
		this.applyPumpkinHead();
	}

	@Override
	public List<Button> createEditorButtons() {
		List<Button> editorButtons = super.createEditorButtons();
		editorButtons.add(this.getPumpkinHeadEditorButton());
		return editorButtons;
	}

	// PUMPKIN HEAD

	public boolean hasPumpkinHead() {
		return pumpkinHeadProperty.getValue();
	}

	public void setPumpkinHead(boolean pumpkinHead) {
		pumpkinHeadProperty.setValue(pumpkinHead);
	}

	public void cyclePumpkinHead() {
		this.setPumpkinHead(!this.hasPumpkinHead());
	}

	private void applyPumpkinHead() {
		Snowman entity = this.getEntity();
		if (entity == null) return; // Not spawned

		entity.setDerp(!this.hasPumpkinHead());
	}

	private ItemStack getPumpkinHeadEditorItem() {
		Material iconItemType = this.hasPumpkinHead() ? Material.CARVED_PUMPKIN : Material.PUMPKIN;
		ItemStack iconItem = new ItemStack(iconItemType);
		ItemUtils.setDisplayNameAndLore(iconItem,
				Messages.buttonSnowmanPumpkinHead,
				Messages.buttonSnowmanPumpkinHeadLore
		);
		return iconItem;
	}

	private Button getPumpkinHeadEditorButton() {
		return new ShopkeeperActionButton() {
			@Override
			public @Nullable ItemStack getIcon() {
				return getPumpkinHeadEditorItem();
			}

			@Override
			protected boolean runAction(InventoryClickEvent clickEvent) {
				cyclePumpkinHead();
				return true;
			}
		};
	}
}
