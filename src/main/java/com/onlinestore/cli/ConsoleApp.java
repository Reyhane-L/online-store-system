package com.onlinestore.cli;

import com.onlinestore.model.shared.DomainException;
import java.util.List;

/** Main loop of the CLI: repeatedly shows the main menu that applies to the current user. */
public class ConsoleApp {

    private final ConsoleIO io;
    private final NotificationInbox inbox;
    private final List<MainMenu> menus;

    /**
     * Creates the application.
     *
     * @param io    console
     * @param inbox simulated message inbox
     * @param menus main menus; the first one that applies is shown
     */
    public ConsoleApp(ConsoleIO io, NotificationInbox inbox, List<MainMenu> menus) {
        this.io = io;
        this.inbox = inbox;
        this.menus = List.copyOf(menus);
    }

    /** Runs the application until the user exits or the input ends. */
    public void run() {
        io.println("=== Online Store ===");
        try {
            boolean running = true;
            while (running) {
                running = step();
                inbox.flush();
            }
            io.println("Goodbye!");
        } catch (InputEndedException e) {
            io.println("");
            io.println("Input ended. Goodbye!");
        }
    }

    private boolean step() {
        try {
            return menus.stream().filter(MainMenu::applies).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no menu for this user"))
                    .showOnce();
        } catch (DomainException e) {
            io.println(ErrorMessages.describe(e));
            return true;
        }
    }
}
