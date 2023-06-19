package org.danakapp.danak.core.asset.legacy.types;

import org.danakapp.danak.core.asset.legacy.extensions.ListExtensions;

/**
 * Saeid Farahi: this is used in CollectionExtensions.filter method
 *
 * @param <T>
 * @see ListExtensions
 */
public interface IPredicate<T> {
    boolean apply(T type);
}
