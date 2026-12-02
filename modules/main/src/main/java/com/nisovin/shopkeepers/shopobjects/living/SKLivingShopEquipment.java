package com.nisovin.shopkeepers.shopobjects.living;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import org.bukkit.inventory.EquipmentSlot;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopobjects.living.LivingShopEquipment;
import com.nisovin.shopkeepers.util.data.serialization.ItemStackSerializers;
import com.nisovin.shopkeepers.util.inventory.SKItemUtils;
import com.nisovin.shopkeepers.util.inventory.SKUnmodifiableItemStack;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.bukkit.MinecraftEnumSerializers;
import de.blablubbabc.commons.data.serialization.java.DataContainerSerializers;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

public class SKLivingShopEquipment implements LivingShopEquipment {

	/**
	 * A {@link DataSerializer} for values of type {@link SKLivingShopEquipment}.
	 */
	public static final DataSerializer<SKLivingShopEquipment> SERIALIZER = new DataSerializer<SKLivingShopEquipment>() {
		@Override
		public @Nullable Object serialize(SKLivingShopEquipment value) {
			Validate.notNull(value, "value is null");
			DataContainer equipmentData = DataContainer.create();
			for (var entry : value.getItems().entrySet()) {
				// The items are assumed to be immutable.
				var item = entry.getValue(); // Not null or empty
				equipmentData.set(
						entry.getKey().name(),
						ItemStackSerializers.UNMODIFIABLE.serialize(item)
				);
			}
			return equipmentData.serialize();
		}

		@Override
		public SKLivingShopEquipment deserialize(Object data) throws InvalidDataException {
			SKLivingShopEquipment equipment = new SKLivingShopEquipment();

			DataContainer equipmentData = DataContainerSerializers.DEFAULT.deserialize(data);
			for (String equipmentSlotName : equipmentData.getKeys()) {
				EquipmentSlot equipmentSlot = MinecraftEnumSerializers.EquipmentSlots.LENIENT
						.deserialize(equipmentSlotName);

				// The item stack is assumed to be immutable and therefore does not need to
				// be copied.
				// An empty item results in no item to be equipped.
				Object itemData = Unsafe.assertNonNull(equipmentData.get(equipmentSlotName));
				UnmodifiableItemStack item = ItemStackSerializers.UNMODIFIABLE.deserialize(itemData);

				equipment.setItem(equipmentSlot, item);
			}

			return equipment;
		}
	};

	private final Map<EquipmentSlot, SKUnmodifiableItemStack> items
			= new EnumMap<>(EquipmentSlot.class);
	private final Map<? extends EquipmentSlot, ? extends SKUnmodifiableItemStack> itemsView
			= Collections.unmodifiableMap(items);

	private @Nullable Runnable changedListener;

	public SKLivingShopEquipment() {
	}

	void setChangedListener(@Nullable Runnable changedListener) {
		Validate.State.isTrue(this.changedListener == null, "changedListener already set!");
		this.changedListener = changedListener;
	}

	@Override
	public Map<? extends EquipmentSlot, ? extends SKUnmodifiableItemStack> getItems() {
		return itemsView;
	}

	@Override
	public @Nullable SKUnmodifiableItemStack getItem(EquipmentSlot slot) {
		return items.get(slot);
	}

	@Override
	public void setItem(
			EquipmentSlot slot,
			com.nisovin.shopkeepers.api.util.@Nullable UnmodifiableItemStack item
	) {
		this.setItem(slot, SKItemUtils.asLib(item));
	}

	public void setItem(EquipmentSlot slot, @Nullable UnmodifiableItemStack item) {
		if (ItemUtils.isEmpty(item)) {
			items.remove(slot);
		} else {
			assert item != null;
			items.put(slot, SKItemUtils.asSKNonNull(item));
		}

		// Inform the changed listener:
		if (changedListener != null) {
			changedListener.run();
		}
	}

	@Override
	public void clear() {
		items.clear();

		// Inform the changed listener:
		if (changedListener != null) {
			changedListener.run();
		}
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + itemsView.hashCode();
		return result;
	}

	@Override
	public boolean equals(@Nullable Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof SKLivingShopEquipment)) return false;
		SKLivingShopEquipment other = (SKLivingShopEquipment) obj;
		if (!itemsView.equals(other.itemsView)) return false;
		return true;
	}
}
