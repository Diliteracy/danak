package org.keepchildreninschool.danak.core.download.types;

import org.keepchildreninschool.danak.core.download.extensions.ListExtensions;

/**
 * Saeid Farahi: this is used in CollectionExtensions.filter method
 *
 * @param <T>
 * @see ListExtensions
 */
public interface IPredicate<T> {
    boolean apply(T type);
}
