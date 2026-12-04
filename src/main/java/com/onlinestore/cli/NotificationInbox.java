package com.onlinestore.cli;

import com.onlinestore.service.Notification;
import com.onlinestore.service.NotificationFeed;
import java.util.List;

/** Shows the simulated e-mail / SMS messages and forgets the ones that were shown. */
public class NotificationInbox {

    private static final String NO_RECEIVER = "-";

    private final ConsoleIO io;
    private final NotificationFeed feed;

    /**
     * Creates the inbox.
     *
     * @param io   console to print on
     * @param feed messages waiting to be shown
     */
    public NotificationInbox(ConsoleIO io, NotificationFeed feed) {
        this.io = io;
        this.feed = feed;
    }

    /** Prints and then forgets the messages sent so far. */
    public void flush() {
        List<Notification> sent = feed.getSent();
        if (!sent.isEmpty()) {
            io.println("Messages sent by the system:");
            sent.forEach(this::print);
            feed.clear();
        }
    }

    private void print(Notification notification) {
        String receiver = notification.email().map(e -> e.value())
                .orElse(notification.phone().map(p -> p.value()).orElse(NO_RECEIVER));
        io.println("  [simulated message to " + receiver + "] " + notification.type()
                + (notification.parameters().isEmpty() ? "" : " "
                + notification.parameters()));
    }
}
