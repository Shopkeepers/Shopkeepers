package com.nisovin.shopkeepers.ui;

import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.types.AbstractType;

import de.blablubbabc.commons.ui.UIType;

/**
 * Base class for the Shopkeepers UI types.
 * <p>
 * This is both a {@link UIType} of the UI library and a
 * {@link com.nisovin.shopkeepers.api.ui.UIType} of the Shopkeepers API.
 */
//TODO Handle enabled state and permission of UI types generally? Currently, most UIs handle
//permission checks as part of their canAccess logic. And the enabled state is not used at all.
//However, UIs may want to use specific feedback messages or more sophisticated logic when checking
//if a player can open a certain UI. Remove the unused enabled state and permission from UI types?
//Or document them as unused? Or provide default behavior, but let each UI handle it more
//specifically if they want?
public abstract class SKAbstractUIType extends AbstractType
		implements com.nisovin.shopkeepers.api.ui.UIType, UIType {

	protected SKAbstractUIType(String identifier, @Nullable String permission) {
		super(identifier, permission);
	}
}
