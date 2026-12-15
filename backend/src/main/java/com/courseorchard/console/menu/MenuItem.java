package com.courseorchard.console.menu;

import java.util.function.Supplier;

/** One line of a menu: a label (which may change, like "Notifications (2 new)") and the action to run. */
public record MenuItem(Supplier<String> label, Runnable action) {

    public static MenuItem of(String label, Runnable action) {
        return new MenuItem(() -> label, action);
    }
}
