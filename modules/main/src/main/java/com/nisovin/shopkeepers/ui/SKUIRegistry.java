package com.nisovin.shopkeepers.ui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.api.ui.UIRegistry;
import com.nisovin.shopkeepers.types.AbstractTypeRegistry;

import de.blablubbabc.commons.ui.UISessionManager;
import de.blablubbabc.commons.ui.View;
import de.blablubbabc.commons.util.java.Validate;

public class SKUIRegistry extends AbstractTypeRegistry<com.nisovin.shopkeepers.api.ui.UIType>
		implements UIRegistry<com.nisovin.shopkeepers.api.ui.UIType> {

	// The API representation of each active UI session:
	private final Map<View, SKUISession> uiSessions = new HashMap<>();

	public SKUIRegistry() {
	}

	@Override
	protected String getTypeName() {
		return "UI type";
	}

	void onSessionStarted(View view) {
		uiSessions.put(view, new SKUISession(view));
	}

	void onSessionEnded(View view) {
		uiSessions.remove(view);
	}

	/**
	 * Gets the {@link SKUISession} that represents the given {@link View} in the Shopkeepers API.
	 * <p>
	 * There is exactly one {@link SKUISession} per active UI session, so that API clients can
	 * compare UI sessions by identity.
	 * 
	 * @param view
	 *            the view of an active UI session, not <code>null</code>
	 * @return the UI session, not <code>null</code>
	 * @throws IllegalStateException
	 *             if the given view is not active
	 */
	public SKUISession getUISession(View view) {
		Validate.notNull(view, "view is null");
		return Validate.State.notNull(uiSessions.get(view), "view is not an active UI session");
	}

	private List<SKUISession> toUISessions(Collection<? extends View> views) {
		List<SKUISession> sessions = new ArrayList<>(views.size());
		views.forEach(view -> sessions.add(this.getUISession(view)));
		return Collections.unmodifiableList(sessions);
	}

	@Override
	public Collection<? extends SKUISession> getUISessions() {
		return toUISessions(UISessionManager.getInstance().getUISessions());
	}

	@Override
	public Collection<? extends SKUISession> getUISessions(Shopkeeper shopkeeper) {
		Validate.notNull(shopkeeper, "shopkeeper is null");
		return toUISessions(UISessionManager.getInstance().getUISessionsForContext(shopkeeper));
	}

	@Override
	public Collection<? extends SKUISession> getUISessions(
			Shopkeeper shopkeeper,
			com.nisovin.shopkeepers.api.ui.UIType uiType
	) {
		Validate.notNull(shopkeeper, "shopkeeper is null");
		Validate.notNull(uiType, "uiType is null");
		var libUIType = SKUITypeUtils.toLib(uiType);
		return toUISessions(
				UISessionManager.getInstance().getUISessionsForContext(shopkeeper, libUIType)
		);
	}

	@Override
	public Collection<? extends SKUISession> getUISessions(
			com.nisovin.shopkeepers.api.ui.UIType uiType
	) {
		Validate.notNull(uiType, "uiType is null");
		var libUIType = SKUITypeUtils.toLib(uiType);
		return toUISessions(UISessionManager.getInstance().getUISessions(libUIType));
	}

	@Override
	public @Nullable SKUISession getUISession(Player player) {
		View view = UISessionManager.getInstance().getUISession(player);
		return (view != null) ? this.getUISession(view) : null;
	}

	@Override
	public void abortUISessions() {
		UISessionManager.getInstance().abortUISessions();
	}

	@Override
	public void abortUISessions(Shopkeeper shopkeeper) {
		UISessionManager.getInstance().abortUISessionsForContext(shopkeeper);
	}

	@Override
	public void abortUISessionsDelayed(Shopkeeper shopkeeper) {
		Validate.notNull(shopkeeper, "shopkeeper is null");
		UISessionManager.getInstance().abortUISessionsForContextDelayed(shopkeeper);
	}
}
