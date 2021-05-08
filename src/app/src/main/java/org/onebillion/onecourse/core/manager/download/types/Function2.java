package org.onebillion.onecourse.core.manager.download.types;

public interface Function2<T1, T2, TOut> {
    TOut run(T1 arg1, T2 arg2);
}
