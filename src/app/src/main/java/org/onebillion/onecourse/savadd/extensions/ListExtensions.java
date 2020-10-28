package org.onebillion.onecourse.savadd.extensions;

import org.onebillion.onecourse.savadd.types.IPredicate;

import java.util.ArrayList;
import java.util.List;

/**
 * Saeid Farahi: A simple filter for lists
 */
public final class ListExtensions {
    public static <T> List<T> filter(List<T> target, IPredicate<T> predicate) {
        List<T> result = new ArrayList<>();
        for (T element: target) {
            if (predicate.apply(element)) {
                result.add(element);
            }
        }
        return result;
    }
    public static <T> T firstOrDefault(List<T> target, IPredicate<T> predicate) {
        if (predicate == null) {
            if (target.size() > 0) {
                return target.get(0);
            }
            return null;
        }
        for (T element: target) {
            if (predicate.apply(element)) {
                return element;
            }
        }
        return null;
    }
    public static <T> boolean any(List<T> target, IPredicate<T> predicate) {
        for (T element: target) {
            if (predicate.apply(element)) {
                return true;
            }
        }
        return false;
    }
    public static <T> boolean all(List<T> target, IPredicate<T> predicate) {
        for (T element: target) {
            if (!predicate.apply(element)) {
                return false;
            }
        }
        return true;
    }
}
