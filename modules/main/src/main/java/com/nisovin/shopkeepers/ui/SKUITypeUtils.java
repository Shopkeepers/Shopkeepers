package com.nisovin.shopkeepers.ui;

import java.util.HashMap;
import java.util.Map;

import de.blablubbabc.commons.ui.UIType;
import de.blablubbabc.commons.util.java.Validate;

public final class SKUITypeUtils {

	// Library UI type -> wrapper:
	private static final Map<UIType, SKLibUIType> LIB_UI_TYPE_WRAPPERS = new HashMap<>();

	/**
	 * Gets the Shopkeepers API {@link com.nisovin.shopkeepers.api.ui.UIType} for the given library
	 * {@link UIType}.
	 * 
	 * @param uiType
	 *            the library UI type, not <code>null</code>
	 * @return the Shopkeepers API UI type, not <code>null</code>
	 */
	public static com.nisovin.shopkeepers.api.ui.UIType toApi(UIType uiType) {
		Validate.notNull(uiType, "uiType is null");
		if (uiType instanceof SKAbstractUIType skUIType) {
			return skUIType;
		}

		return LIB_UI_TYPE_WRAPPERS.computeIfAbsent(uiType, SKLibUIType::new);
	}

	/**
	 * Gets the library {@link UIType} for the given Shopkeepers API
	 * {@link com.nisovin.shopkeepers.api.ui.UIType}.
	 * 
	 * @param uiType
	 *            the Shopkeepers API UI type, not <code>null</code>
	 * @return the library UI type, not <code>null</code>
	 * @throws IllegalArgumentException
	 *             if the given UI type is not supported
	 */
	public static UIType toLib(com.nisovin.shopkeepers.api.ui.UIType uiType) {
		Validate.notNull(uiType, "uiType is null");
		// All Shopkeepers UI types are expected to either derive from SKAbstractUIType or
		// SKLibUIType:
		if (uiType instanceof SKAbstractUIType skUIType) {
			return skUIType;
		}

		if (uiType instanceof SKLibUIType libUIType) {
			return libUIType.getLibUIType();
		}

		throw new IllegalArgumentException(
				"Unsupported UI type implementation: " + uiType.getClass().getName()
		);
	}

	private SKUITypeUtils() {
	}
}
