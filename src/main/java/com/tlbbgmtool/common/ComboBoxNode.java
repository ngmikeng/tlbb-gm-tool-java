package com.tlbbgmtool.common;

/**
 * Generic label + value pair for combo boxes.
 *
 * @param <T> value type
 */
public class ComboBoxNode<T> {
    private final String title;
    private final T value;

    public ComboBoxNode(String title, T value) {
        this.title = title;
        this.value = value;
    }

    public String getTitle() {
        return title;
    }

    public T getValue() {
        return value;
    }

    @Override
    public String toString() {
        return title;
    }
}
