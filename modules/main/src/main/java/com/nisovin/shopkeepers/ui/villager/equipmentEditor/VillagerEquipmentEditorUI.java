package com.nisovin.shopkeepers.ui.villager.equipmentEditor;

import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Player;

import de.blablubbabc.commons.ui.UISessionManager;
import de.blablubbabc.commons.util.java.Validate;

public class VillagerEquipmentEditorUI {

	public static boolean request(AbstractVillager entity, Player player) {
		Validate.notNull(entity, "entity is null");
		Validate.notNull(player, "player is null");

		var viewProvider = new VillagerEquipmentEditorViewProvider(entity);
		var config = new VillagerEquipmentEditorUIState(entity);
		return UISessionManager.getInstance().requestUI(viewProvider, player, config);
	}

	private VillagerEquipmentEditorUI() {
	}
}
