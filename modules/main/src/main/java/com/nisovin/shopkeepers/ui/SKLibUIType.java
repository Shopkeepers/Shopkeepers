package com.nisovin.shopkeepers.ui;

import com.nisovin.shopkeepers.types.AbstractType;

import de.blablubbabc.commons.ui.UIType;

/**
 * Represents a {@link UIType} of the UI library that is not a {@link SKAbstractUIType} as a UI type
 * of the Shopkeepers API.
 * <p>
 * This is intentionally not a {@link UIType} of the UI library itself: UI types are compared by
 * identity, so this must not be used in place of the represented UI type.
 */
public final class SKLibUIType extends AbstractType
		implements com.nisovin.shopkeepers.api.ui.UIType {

	private final UIType libUIType;

	public SKLibUIType(UIType libUIType) {
		super(libUIType.getIdentifier(), null);
		this.libUIType = libUIType;
	}

	/**
	 * Gets the represented library {@link UIType}.
	 * 
	 * @return the library UI type, not <code>null</code>
	 */
	public UIType getLibUIType() {
		return libUIType;
	}
}
