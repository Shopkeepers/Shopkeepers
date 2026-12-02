package com.nisovin.shopkeepers.util.inventory;

import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.PolyNull;

import com.nisovin.shopkeepers.util.data.serialization.ItemStackSerializers;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStackImpl;

/**
 * An unmodifiable view on an {@link ItemStack}.
 * <p>
 * This implements both the {@link com.nisovin.shopkeepers.api.util.UnmodifiableItemStack} of the
 * Shopkeepers API and the {@link UnmodifiableItemStack} of the BlaCommons library. All unmodifiable
 * item stacks created by the plugin are instances of this class. The conversion methods
 * {@link SKItemUtils#asLib(com.nisovin.shopkeepers.api.util.UnmodifiableItemStack)} and
 * {@link SKItemUtils#asApi(UnmodifiableItemStack)} can be used to pass unmodifiable item stacks
 * between the API and the library.
 * <p>
 * Consider using {@link ItemStackSerializers#UNMODIFIABLE} instead of serializing this unmodifiable
 * item stack directly, which would use the {@link ItemStack}'s default serialization
 * implementation.
 */
@DelegateDeserialization(ItemStack.class) // De-/Serialized as a normal modifiable ItemStack
public class SKUnmodifiableItemStack extends UnmodifiableItemStackImpl
		implements com.nisovin.shopkeepers.api.util.UnmodifiableItemStack {

	/**
	 * Creates a {@link SKUnmodifiableItemStack} for the given {@link ItemStack}.
	 * 
	 * @param itemStack
	 *            the item stack, can be <code>null</code>
	 * @return the unmodifiable item stack, or <code>null</code> if the given item stack is
	 *         <code>null</code>
	 */
	public static @PolyNull SKUnmodifiableItemStack of(@ReadOnly @PolyNull ItemStack itemStack) {
		if (itemStack == null) return null;
		return new SKUnmodifiableItemStack(itemStack);
	}

	// ----

	private SKUnmodifiableItemStack(@ReadOnly ItemStack itemStack) {
		super(itemStack);
	}

	@Override
	public SKUnmodifiableItemStack shallowCopy() {
		return (SKUnmodifiableItemStack) super.shallowCopy();
	}

	@Override
	public boolean isSimilar(
			com.nisovin.shopkeepers.api.util.@Nullable UnmodifiableItemStack itemStack
	) {
		return super.isSimilar(SKItemUtils.asLib(itemStack));
	}
}
