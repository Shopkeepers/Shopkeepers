package com.nisovin.shopkeepers.blacommons;

import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.NonNull;

import com.nisovin.shopkeepers.compat.Compat;
import com.nisovin.shopkeepers.util.inventory.SKUnmodifiableItemStack;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Unsafe;

/**
 * The Shopkeepers implementation of the {@link de.blablubbabc.commons.compat.CompatProvider} of the
 * BlaCommons library.
 */
public final class SKBlaCommonsCompatProvider implements de.blablubbabc.commons.compat.CompatProvider {

	public SKBlaCommonsCompatProvider() {
	}

	@Override
	public <T extends Keyed> Registry<@NonNull T> getRegistry(Class<T> type) {
		return Compat.getProvider().getRegistry(type);
	}

	@Override
	public UnmodifiableItemStack createUnmodifiableItemStack(@ReadOnly ItemStack itemStack) {
		return Unsafe.assertNonNull(SKUnmodifiableItemStack.of(itemStack));
	}
}
