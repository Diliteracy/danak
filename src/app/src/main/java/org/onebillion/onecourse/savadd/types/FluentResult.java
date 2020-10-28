package org.onebillion.onecourse.savadd.types;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public final class FluentResult<T> {
    private final List<String> errors = new ArrayList<>();
    private T value;

    public FluentResult<T> addError(String error) {
        errors.add(error);
        return this;
    }

    public FluentResult<T> addErrors(List<String> errors) {
        if (errors != null) {
            this.errors.addAll(errors);
        }
        return this;
    }

    public FluentResult<T> setValue(T value) {
        this.value = value;
        return this;
    }

    public List<String> getErrors() {
        return errors;
    }

    public String concatErrors(String delimiter) {
        return TextUtils.join(delimiter, errors);
    }

    public String concatErrors() {
        return concatErrors("\n");
    }

    public T getValue() {
        return value;
    }

    public boolean IsOk() {
        return errors.size() == 0;
    }
}
