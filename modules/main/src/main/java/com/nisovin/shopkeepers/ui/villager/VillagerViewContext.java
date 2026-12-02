package com.nisovin.shopkeepers.ui.villager;

import org.bukkit.entity.AbstractVillager;

import com.nisovin.shopkeepers.lang.Messages;

import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.ui.ViewContext;
import de.blablubbabc.commons.util.java.Validate;

public class VillagerViewContext implements ViewContext {

	private final AbstractVillager villager;

	public VillagerViewContext(AbstractVillager villager) {
		Validate.notNull(villager, "villager is null");
		this.villager = villager;
	}

	@Override
	public String getName() {
		return "Villager " + villager.getUniqueId();
	}

	@Override
	public AbstractVillager getObject() {
		return villager;
	}

	@Override
	public boolean isValid() {
		return villager.isValid();
	}

	@Override
	public Text getNoLongerValidMessage() {
		return Messages.villagerNoLongerExists;
	}
}
