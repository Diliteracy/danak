package org.keepchildreninschool.core.download.types;

public interface Function2<T1, T2, TOut> {
    TOut run(T1 arg1, T2 arg2);
}
