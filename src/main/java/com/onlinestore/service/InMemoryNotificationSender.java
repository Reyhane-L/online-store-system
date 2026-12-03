package com.onlinestore.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Simple sender that keeps messages in memory so that the CLI can display them. */
public class InMemoryNotificationSender implements NotificationSender {

    private final List<Notification> sent = new ArrayList<>();

    @Override
    public void send(Notification notification) {
        sent.add(notification);
    }

    /**
     * Returns the messages sent since the last {@link #clear()}.
     *
     * @return an unmodifiable snapshot
     */
    public List<Notification> getSent() {
        return Collections.unmodifiableList(new ArrayList<>(sent));
    }

    /** Forgets all messages. */
    public void clear() {
        sent.clear();
    }
}
