package com.onlinestore.cli;

import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.account.Role;
import com.onlinestore.model.shared.Id;
import com.onlinestore.service.AuthenticationService;
import com.onlinestore.service.InMemoryNotificationSender;
import com.onlinestore.service.PasswordRecoveryService;
import com.onlinestore.service.dto.LoginCommand;
import com.onlinestore.service.dto.RegisterCommand;

/** Menu for registration, login, logout and password recovery. */
public class AuthMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final AuthenticationService authentication;
    private final PasswordRecoveryService passwordRecovery;
    private final InMemoryNotificationSender notifications;

    /**
     * Creates the menu.
     *
     * @param io               console
     * @param printer          view printer
     * @param session          current CLI session
     * @param authentication   authentication service
     * @param passwordRecovery password recovery service
     * @param notifications    simulated message inbox
     */
    public AuthMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                    AuthenticationService authentication,
                    PasswordRecoveryService passwordRecovery,
                    InMemoryNotificationSender notifications) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.authentication = authentication;
        this.passwordRecovery = passwordRecovery;
        this.notifications = notifications;
    }

    /** Shows the account menu until the user signs in or goes back. */
    public void run() {
        boolean running = true;
        while (running && !session.isSignedIn()) {
            io.println("");
            io.println("== Account ==");
            io.println("1. Register");
            io.println("2. Log in");
            io.println("3. Forgot password");
            io.println("4. Show simulated messages (e-mail / SMS)");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    /** Logs the current user out and closes the session. */
    public void logout() {
        Guard.run(io, () -> {
            authentication.logout(session.requireSessionId());
            session.signOut();
            io.println("You have been logged out.");
        });
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::register);
            case "2" -> Guard.run(io, this::login);
            case "3" -> Guard.run(io, this::recoverPassword);
            case "4" -> showSimulatedMessages();
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void register() {
        String email = io.promptOptional("E-mail");
        String phone = io.promptOptional("Mobile phone");
        String password = io.promptPassword("Password");
        authentication.register(RegisterCommand.of(email, phone, password));
        io.println("Registration successful. You can now log in.");
        showSimulatedMessages();
    }

    private void login() {
        String identifier = io.prompt("E-mail or mobile phone");
        String password = io.promptPassword("Password");
        Id<AuthSession> sessionId = authentication.login(new LoginCommand(identifier, password));
        Role role = authentication.resolveRole(sessionId);
        session.signIn(sessionId, authentication.resolveActor(sessionId), role);
        io.println("Welcome! You are logged in as " + role.name().toLowerCase() + ".");
    }

    private void recoverPassword() {
        String identifier = io.prompt("Your e-mail or mobile phone");
        passwordRecovery.requestReset(identifier);
        io.println("A password reset link has been sent.");
        showSimulatedMessages();
        if (!io.confirm("Do you want to use the reset link now?")) {
            return;
        }
        String token = io.prompt("Reset token");
        if (!passwordRecovery.isResetLinkUsable(token)) {
            io.println("This reset link is invalid or has expired.");
            return;
        }
        passwordRecovery.resetPassword(token, io.promptPassword("New password"));
        io.println("Your password has been changed.");
        showSimulatedMessages();
    }

    private void showSimulatedMessages() {
        printer.flushMessages(notifications);
    }
}
