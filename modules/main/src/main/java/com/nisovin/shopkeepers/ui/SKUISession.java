package com.nisovin.shopkeepers.ui;

import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.ui.UISession;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;

import de.blablubbabc.commons.ui.View;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Exposes a {@link View} as an {@link UISession} in the Shopkeepers API.
 * <p>
 * Use {@link SKUIRegistry#getUISession(View)} to get the {@link SKUISession} of a view: There is
 * exactly one {@link SKUISession} per active UI session.
 */
public final class SKUISession implements UISession {

	private final View view;

	public SKUISession(View view) {
		Validate.notNull(view, "view is null");
		this.view = view;
	}

	/**
	 * Gets the wrapped {@link View}.
	 * 
	 * @return the view, not <code>null</code>
	 */
	public View getView() {
		return view;
	}

	@Override
	public com.nisovin.shopkeepers.api.ui.UIType getUIType() {
		return SKUITypeUtils.toApi(view.getUIType());
	}

	@Override
	public Player getPlayer() {
		return view.getPlayer();
	}

	@Override
	public @Nullable AbstractShopkeeper getShopkeeper() {
		return SKView.getShopkeeper(view);
	}

	@Override
	public boolean isUIActive() {
		return view.isUIActive();
	}

	@Override
	public void deactivateUI() {
		view.deactivateUI();
	}

	@Override
	public void activateUI() {
		view.activateUI();
	}

	@Override
	public boolean isValid() {
		return view.isValid();
	}

	@Override
	public void close() {
		view.close();
	}

	@Override
	public void closeDelayed() {
		view.closeDelayed();
	}

	@Override
	public void closeDelayedAndRunTask(@Nullable Runnable task) {
		view.closeDelayedAndRunTask(task);
	}

	@Override
	public void abort() {
		view.abort();
	}

	@Override
	public void abortDelayed() {
		view.abortDelayed();
	}

	@Override
	public void abortDelayedAndRunTask(@Nullable Runnable task) {
		view.abortDelayedAndRunTask(task);
	}

	@Override
	public String toString() {
		return "SKUISession [view=" + view.getUIType().getIdentifier() + "]";
	}
}
