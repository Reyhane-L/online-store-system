package com.onlinestore.cli;

import com.onlinestore.service.ProfileService;
import com.onlinestore.service.dto.UpdateProfileCommand;

/** Menu for viewing and editing the profile. */
public class ProfileMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final ProfileService profile;

    /**
     * Creates the menu.
     *
     * @param io      console
     * @param printer view printer
     * @param session current CLI session
     * @param profile profile service
     */
    public ProfileMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                       ProfileService profile) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.profile = profile;
    }

    /** Shows the profile menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Profile ==");
            io.println("1. View profile");
            io.println("2. Edit profile");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::viewProfile);
            case "2" -> Guard.run(io, this::editProfile);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void viewProfile() {
        printer.printProfile(profile.viewProfile(session.requireActorId()));
    }

    private void editProfile() {
        io.println("Leave a field empty to keep its current value.");
        UpdateProfileCommand command = UpdateProfileCommand.of(
                io.promptOptional("Full name"), io.promptOptional("E-mail"),
                io.promptOptional("Mobile phone"));
        printer.printProfile(profile.updateProfile(session.requireActorId(), command));
        io.println("Profile updated.");
    }
}
