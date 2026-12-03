package com.onlinestore.service;

/** Messaging system actor of the domain stories. */
public interface NotificationSender {

    /**
     * Sends a message.
     *
     * @param notification message to deliver
     */
    void send(Notification notification);
}
