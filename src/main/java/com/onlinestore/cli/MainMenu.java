package com.onlinestore.cli;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Top-level menu of one kind of user. A new kind of user gets a new instance; neither this
 * class nor {@link ConsoleApp} has to change.
 */
public class MainMenu {

    private static final String EXIT_CHOICE = "0";

    private final ConsoleIO io;
    private final String title;
    private final BooleanSupplier audience;
    private final List<MenuOption> options;

    /**
     * Creates a menu.
     *
     * @param io       console
     * @param title    heading
     * @param audience tells whether the menu applies to the current user
     * @param options  entries, numbered from 1 in the given order
     */
    public MainMenu(ConsoleIO io, String title, BooleanSupplier audience,
                    List<MenuOption> options) {
        this.io = io;
        this.title = title;
        this.audience = audience;
        this.options = List.copyOf(options);
    }

    /** Tells whether this menu is the one for the current user. */
    public boolean applies() {
        return audience.getAsBoolean();
    }

    /**
     * Shows the menu once and runs the chosen entry.
     *
     * @return false if the user chose to exit
     */
    public boolean showOnce() {
        io.println("");
        io.println(title);
        for (int i = 0; i < options.size(); i++) {
            io.println((i + 1) + ". " + options.get(i).label());
        }
        io.println(EXIT_CHOICE + ". Exit");
        String choice = io.prompt("Your choice");
        if (EXIT_CHOICE.equals(choice)) {
            return false;
        }
        for (int i = 0; i < options.size(); i++) {
            if (String.valueOf(i + 1).equals(choice)) {
                options.get(i).action().run();
                return true;
            }
        }
        io.println("Unknown option.");
        return true;
    }
}
