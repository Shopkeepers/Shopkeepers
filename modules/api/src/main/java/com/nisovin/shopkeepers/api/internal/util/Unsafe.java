package com.nisovin.shopkeepers.api.internal.util;

import org.checkerframework.checker.nullness.qual.EnsuresNonNull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Utilities related to unchecked casts and nullness suppressions.
 * <p>
 * These utilities should be used sparsely, only if no better solution is available.
 */
public final class Unsafe {

	/**
	 * Performs an unchecked cast to the non-<code>null</code> variant of the specified type.
	 * <p>
	 * This can be used to suppress certain false-positive type checking warnings of the Java
	 * compiler or other tools when the object is known to not be <code>null</code>.
	 * <p>
	 * To intentionally 'disguise' a <code>null</code> value as non-<code>null</code> (for example
	 * in tests), use {@link #nullableAsNonNull(Object)} instead.
	 * 
	 * @param <T>
	 *            the target type
	 * @param object
	 *            the object to cast
	 * @return the casted object
	 */
	@EnsuresNonNull("#1")
	public static <T> @NonNull T assertNonNull(@Nullable T object) {
		assert object != null : "@AssumeAssertion(nullness)";
		return cast(object);
	}

	/**
	 * Performs an unchecked cast to the non-<code>null</code> variant of the specified type.
	 * <p>
	 * This can be used to suppress certain false-positive type checking warnings of the Java
	 * compiler or other tools, for example in cases in which <code>null</code> is known to be a
	 * valid value but is disallowed by the type system.
	 * <p>
	 * Unlike {@link #assertNonNull(Object)}, which is meant for cases in which the given value is
	 * asserted to not be <code>null</code>, the object passed to this method may indeed be
	 * <code>null</code>.
	 * 
	 * @param <T>
	 *            the target type
	 * @param object
	 *            the object to cast
	 * @return the casted object
	 */
	public static <T> @NonNull T nullableAsNonNull(@Nullable T object) {
		return cast(object);
	}

	/**
	 * Performs an unchecked cast to the specified target type.
	 * <p>
	 * This can be used to suppress certain false-positive type checking warnings of the Java
	 * compiler or other tools when the object is known to be of the specified type.
	 * 
	 * @param <T>
	 *            the target type
	 * @param object
	 *            the object to cast
	 * @return the casted object
	 */
	@SuppressWarnings({ "unchecked", "cast.unsafe" })
	private static <T> T cast(@Nullable Object object) {
		return (T) object;
	}

	private Unsafe() {
	}
}
