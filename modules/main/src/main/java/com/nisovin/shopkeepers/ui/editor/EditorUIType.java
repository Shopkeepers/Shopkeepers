package com.nisovin.shopkeepers.ui.editor;

import com.nisovin.shopkeepers.ui.SKAbstractUIType;

public final class EditorUIType extends SKAbstractUIType {

	public static final EditorUIType INSTANCE = new EditorUIType();

	private EditorUIType() {
		super("editor", null);
	}
}
