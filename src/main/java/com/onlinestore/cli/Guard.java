package com.onlinestore.cli;

import com.onlinestore.model.shared.DomainException;

/** Runs a menu action and shows domain errors as messages instead of crashing the menu. */
final class Guard {

    private Guard() {
    }

    /**
     * Runs an action; a {@link DomainException} is printed and swallowed.
     *
     * @param io     console for the error message
     * @param action the action to run
     */
    static void run(ConsoleIO io, Runnable action) {
        try {
            action.run();
        } catch (DomainException e) {
            io.println(ErrorMessages.describe(e));
        }
    }
}
