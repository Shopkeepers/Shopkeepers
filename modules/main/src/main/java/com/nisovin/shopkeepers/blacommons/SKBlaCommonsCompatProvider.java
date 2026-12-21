package com.nisovin.shopkeepers.blacommons;

import org.bukkit.inventory.ItemStack;

import com.nisovin.shopkeepers.util.inventory.SKUnmodifiableItemStack;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.compat.DefaultCompatProvider;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Unsafe;

/**
 * The Shopkeepers implementation of the {@link de.blablubbabc.commons.compat.CompatProvider} of the
 * BlaCommons library.
 */
public final class SKBlaCommonsCompatProvider extends DefaultCompatProvider {

	public SKBlaCommonsCompatProvider() {
	}

	@Override
	public UnmodifiableItemStack createUnmodifiableItemStack(@ReadOnly ItemStack itemStack) {
		return Unsafe.assertNonNull(SKUnmodifiableItemStack.of(itemStack));
	}
}
