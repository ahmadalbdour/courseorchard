package com.courseorchard.console.menu;

import com.courseorchard.console.ConsoleIO;
import java.util.List;
import java.util.function.Supplier;

/**
 * A numbered menu built from a list of items. Adding a feature = adding an item;
 * the loop, the numbers and the input checks never change (Open/Closed).
 */
public class Menu {

    private final Supplier<String> title;
    private final List<MenuItem> items;

    public Menu(Supplier<String> title, List<MenuItem> items) {
        this.title = title;
        this.items = List.copyOf(items);
    }

    /** Shows the menu once and runs the chosen item. Returns false when the user chose 0 (exit / back). */
    public boolean showOnce() {
        ConsoleIO.printTitle(title.get());
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).label().get());
        }
        System.out.println("0. Exit");
        int choice = ConsoleIO.readInt("Choose", 0, items.size());
        if (choice == 0) {
            return false;
        }
        items.get(choice - 1).action().run();
        return true;
    }
}
