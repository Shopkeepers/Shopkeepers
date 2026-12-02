package com.nisovin.shopkeepers.ui.villager.editor;

import com.nisovin.shopkeepers.ui.SKAbstractUIType;

public final class VillagerEditorUIType extends SKAbstractUIType {

	public static final VillagerEditorUIType INSTANCE = new VillagerEditorUIType();

	private VillagerEditorUIType() {
		super("villager-editor", null); // Permission is checked on UI opening.
	}
}
