package org.onebillion.onecourse.core.download.types;

import org.onebillion.onecourse.core.download.extensions.ListExtensions;

/**
 * Saeid Farahi: this is used in CollectionExtensions.filter method
 *
 * @param <T>
 * @see ListExtensions
 */
public interface IPredicate<T> {
    boolean apply(T type);
}
