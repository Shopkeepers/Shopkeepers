package com.nisovin.shopkeepers.ui.hiring;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.ui.SKAbstractUIType;

public final class HiringUIType extends SKAbstractUIType {

	public static final HiringUIType INSTANCE = new HiringUIType();

	private HiringUIType() {
		super("hiring", ShopkeepersPlugin.HIRE_PERMISSION);
	}
}
